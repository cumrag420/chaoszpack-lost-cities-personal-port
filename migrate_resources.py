#!/usr/bin/env python3
"""Migrate and clean 1.20.1 assets, datapacks, Lost Cities configs, and .nbt structures for NeoForge 1.21.1."""

import gzip
import json
import re
import shutil
import struct
from pathlib import Path

WORK_DIR = Path("work_decompiled")
RES_DIR = Path("src/main/resources")
ASSETS_OUT = RES_DIR / "assets"
DATA_OUT = RES_DIR / "data"
SETUP_OUT = RES_DIR / "setup"

# 1.21.1 datapack singular folder renames (top-level under data/<namespace>/)
TOP_DIR_RENAMES = {
    "structures": "structure",
    "loot_tables": "loot_table",
    "recipes": "recipe",
    "advancements": "advancement",
}

TAG_DIR_RENAMES = {
    "blocks": "block",
    "items": "item",
}

# Mapping for immersive_weathering:* -> (vanilla_block_id, keep_properties)
def map_iw_block(block_id: str) -> tuple[str, bool]:
    name = block_id.split(":", 1)[1]
    if name in ("ivy", "soot", "weeds") or name.endswith("_leaf_pile"):
        return ("minecraft:air", False)
    if name.endswith("_iron_bars"):
        return ("minecraft:iron_bars", True)
    if name.endswith("_iron_door"):
        return ("minecraft:iron_door", True)
    if name.endswith("_iron_trapdoor"):
        return ("minecraft:iron_trapdoor", True)
    if name.endswith("_slab"):
        if "brick" in name:
            return ("minecraft:stone_brick_slab", True)
        return ("minecraft:cobblestone_slab", True)
    if name.endswith("_stairs"):
        if "brick" in name:
            return ("minecraft:stone_brick_stairs", True)
        return ("minecraft:cobblestone_stairs", True)
    if name.endswith("_wall"):
        if "mossy" in name:
            return ("minecraft:mossy_cobblestone_wall", True)
        if "brick" in name:
            return ("minecraft:stone_brick_wall", True)
        return ("minecraft:cobblestone_wall", True)
    if "cracked" in name:
        return ("minecraft:cracked_stone_bricks", False)
    if "mossy" in name:
        return ("minecraft:mossy_cobblestone", False)
    return ("minecraft:cobblestone", False)


IW_PATTERN = re.compile(r"immersive_weathering:([a-z0-9_]+)(\[[^\]]*\])?")


def scrub_iw_text(text: str) -> tuple[str, int]:
    count = 0

    def repl(match: re.Match) -> str:
        nonlocal count
        count += 1
        full_id = f"immersive_weathering:{match.group(1)}"
        props = match.group(2) or ""
        target, keep_props = map_iw_block(full_id)
        return f"{target}{props}" if keep_props else target

    # Handle \u003d escaped '=' inside JSON strings by temporarily normalizing
    if "\\u003d" in text:
        # Match including \u003d inside brackets
        pat = re.compile(r"immersive_weathering:([a-z0-9_]+)(\[[^\]]*\])?")
        new_text = pat.sub(repl, text)
    else:
        new_text = IW_PATTERN.sub(repl, text)
    return new_text, count


def transform_json_obj(obj):
    """Recursively update 1.20.1 item stack JSONs ('item' -> 'id' in result, 'nbt' -> 'components')."""
    if isinstance(obj, dict):
        new_obj = {}
        for k, v in obj.items():
            if k == "result" and isinstance(v, dict):
                res = transform_json_obj(v)
                if "item" in res and "id" not in res:
                    res["id"] = res.pop("item")
                new_obj[k] = res
            elif k == "nbt":
                new_obj["components"] = transform_json_obj(v)
            else:
                new_obj[k] = transform_json_obj(v)
        return new_obj
    elif isinstance(obj, list):
        return [transform_json_obj(x) for x in obj]
    return obj


# --- Minimal Binary NBT Reader/Writer for .nbt structure palettes ---
TAG_END = 0
TAG_BYTE = 1
TAG_SHORT = 2
TAG_INT = 3
TAG_LONG = 4
TAG_FLOAT = 5
TAG_DOUBLE = 6
TAG_BYTE_ARRAY = 7
TAG_STRING = 8
TAG_LIST = 9
TAG_COMPOUND = 10
TAG_INT_ARRAY = 11
TAG_LONG_ARRAY = 12


class NBTReader:
    def __init__(self, data: bytes):
        self.data = data
        self.pos = 0

    def read(self, n: int) -> bytes:
        chunk = self.data[self.pos : self.pos + n]
        self.pos += n
        return chunk

    def read_u8(self) -> int:
        return struct.unpack(">B", self.read(1))[0]

    def read_i16(self) -> int:
        return struct.unpack(">h", self.read(2))[0]

    def read_u16(self) -> int:
        return struct.unpack(">H", self.read(2))[0]

    def read_i32(self) -> int:
        return struct.unpack(">i", self.read(4))[0]

    def read_str(self) -> str:
        ln = self.read_u16()
        return self.read(ln).decode("utf-8", errors="replace")

    def read_payload(self, tag_type: int):
        if tag_type == TAG_BYTE:
            return ("byte", self.read(1))
        if tag_type == TAG_SHORT:
            return ("short", self.read(2))
        if tag_type == TAG_INT:
            return ("int", self.read(4))
        if tag_type == TAG_LONG:
            return ("long", self.read(8))
        if tag_type == TAG_FLOAT:
            return ("float", self.read(4))
        if tag_type == TAG_DOUBLE:
            return ("double", self.read(8))
        if tag_type == TAG_BYTE_ARRAY:
            n = self.read_i32()
            return ("byte_array", self.read(n))
        if tag_type == TAG_STRING:
            return ("string", self.read_str())
        if tag_type == TAG_LIST:
            elem_type = self.read_u8()
            n = self.read_i32()
            items = [self.read_payload(elem_type) for _ in range(n)]
            return ("list", (elem_type, items))
        if tag_type == TAG_COMPOUND:
            entries = []
            while True:
                t = self.read_u8()
                if t == TAG_END:
                    break
                name = self.read_str()
                val = self.read_payload(t)
                entries.append((t, name, val))
            return ("compound", entries)
        if tag_type == TAG_INT_ARRAY:
            n = self.read_i32()
            return ("int_array", self.read(n * 4))
        if tag_type == TAG_LONG_ARRAY:
            n = self.read_i32()
            return ("long_array", self.read(n * 8))
        raise ValueError(f"Unknown NBT tag type: {tag_type}")

    def parse_root(self):
        t = self.read_u8()
        if t != TAG_COMPOUND:
            raise ValueError(f"Expected root TAG_Compound, got {t}")
        name = self.read_str()
        val = self.read_payload(TAG_COMPOUND)
        return (t, name, val)


def write_nbt_str(s: str) -> bytes:
    b = s.encode("utf-8")
    return struct.pack(">H", len(b)) + b


def write_nbt_payload(tag_type: int, val) -> bytes:
    kind, data = val
    if tag_type in (TAG_BYTE, TAG_SHORT, TAG_INT, TAG_LONG, TAG_FLOAT, TAG_DOUBLE):
        return data
    if tag_type == TAG_BYTE_ARRAY:
        return struct.pack(">i", len(data)) + data
    if tag_type == TAG_STRING:
        return write_nbt_str(data)
    if tag_type == TAG_LIST:
        elem_type, items = data
        out = [struct.pack(">Bi", elem_type, len(items))]
        for item in items:
            out.append(write_nbt_payload(elem_type, item))
        return b"".join(out)
    if tag_type == TAG_COMPOUND:
        out = []
        for t, name, v in data:
            out.append(struct.pack(">B", t))
            out.append(write_nbt_str(name))
            out.append(write_nbt_payload(t, v))
        out.append(b"\x00")
        return b"".join(out)
    if tag_type == TAG_INT_ARRAY:
        return struct.pack(">i", len(data) // 4) + data
    if tag_type == TAG_LONG_ARRAY:
        return struct.pack(">i", len(data) // 8) + data
    raise ValueError(f"Unknown NBT tag type: {tag_type}")


def scrub_nbt_compound(entries: list) -> int:
    replaced = 0
    for i, (t, name, val) in enumerate(entries):
        if t == TAG_COMPOUND:
            replaced += scrub_nbt_compound(val[1])
        elif t == TAG_LIST:
            elem_type, items = val[1]
            if elem_type == TAG_COMPOUND:
                for item in items:
                    replaced += scrub_nbt_compound(item[1])
        elif t == TAG_STRING and name == "Name":
            s = val[1]
            if s.startswith("immersive_weathering:"):
                target, keep_props = map_iw_block(s)
                entries[i] = (TAG_STRING, "Name", ("string", target))
                replaced += 1
                if not keep_props:
                    # Remove Properties compound if present in the same palette entry
                    entries[:] = [e for e in entries if e[1] != "Properties"]
    return replaced


def scrub_nbt_file(src: Path, dst: Path) -> int:
    raw_bytes = src.read_bytes()
    is_gz = raw_bytes[:2] == b"\x1f\x8b"
    data = gzip.decompress(raw_bytes) if is_gz else raw_bytes
    root_t, root_name, root_val = NBTReader(data).parse_root()
    replaced = scrub_nbt_compound(root_val[1])
    out_bytes = struct.pack(">B", root_t) + write_nbt_str(root_name) + write_nbt_payload(root_t, root_val)
    if is_gz:
        out_bytes = gzip.compress(out_bytes)
    dst.parent.mkdir(parents=True, exist_ok=True)
    dst.write_bytes(out_bytes)
    return replaced


def map_data_relpath(rel: Path) -> Path:
    parts = list(rel.parts)
    if len(parts) >= 2:
        # parts[0] is namespace
        if parts[1] in TOP_DIR_RENAMES:
            parts[1] = TOP_DIR_RENAMES[parts[1]]
        elif parts[1] == "tags" and len(parts) >= 3 and parts[2] in TAG_DIR_RENAMES:
            parts[2] = TAG_DIR_RENAMES[parts[2]]
    return Path(*parts)


def main():
    ASSETS_OUT.mkdir(parents=True, exist_ok=True)
    DATA_OUT.mkdir(parents=True, exist_ok=True)
    SETUP_OUT.mkdir(parents=True, exist_ok=True)

    stats = {"assets_copied": 0, "data_copied": 0, "iw_text_scrubbed": 0, "iw_nbt_scrubbed": 0, "json_updated": 0}

    for mod_dir in sorted(WORK_DIR.iterdir()):
        extracted = mod_dir / "extracted"
        if not extracted.is_dir():
            continue

        # Merge assets/
        src_assets = extracted / "assets"
        if src_assets.is_dir():
            for f in src_assets.rglob("*"):
                if f.is_file():
                    rel = f.relative_to(src_assets)
                    dst = ASSETS_OUT / rel
                    dst.parent.mkdir(parents=True, exist_ok=True)
                    shutil.copy2(f, dst)
                    stats["assets_copied"] += 1

        # Merge and migrate data/
        src_data = extracted / "data"
        if src_data.is_dir():
            for f in src_data.rglob("*"):
                if not f.is_file():
                    continue
                rel = f.relative_to(src_data)
                mapped_rel = map_data_relpath(rel)
                dst = DATA_OUT / mapped_rel
                dst.parent.mkdir(parents=True, exist_ok=True)

                if f.suffix == ".nbt":
                    stats["iw_nbt_scrubbed"] += scrub_nbt_file(f, dst)
                elif f.suffix == ".json":
                    txt = f.read_text(encoding="utf-8", errors="replace")
                    txt, c = scrub_iw_text(txt)
                    stats["iw_text_scrubbed"] += c
                    try:
                        parsed = json.loads(txt)
                        updated = transform_json_obj(parsed)
                        if updated != parsed:
                            stats["json_updated"] += 1
                        dst.write_text(json.dumps(updated, indent=2) + "\n", encoding="utf-8")
                    except json.JSONDecodeError:
                        dst.write_text(txt, encoding="utf-8")
                else:
                    shutil.copy2(f, dst)
                stats["data_copied"] += 1

    # Also scrub any setup files in src/main/resources/setup/
    for f in SETUP_OUT.rglob("*"):
        if f.is_file() and f.suffix in (".json", ".toml"):
            txt = f.read_text(encoding="utf-8", errors="replace")
            txt, c = scrub_iw_text(txt)
            if c:
                stats["iw_text_scrubbed"] += c
                f.write_text(txt, encoding="utf-8")

    # Copy Lost Cities profile from setup into data/lostcities/lostcities/profiles/ for native datapack loading
    profile_src = SETUP_OUT / "config" / "lostcities" / "profiles" / "aaaaaaaaz15Flat.json"
    if profile_src.is_file():
        profile_dst = DATA_OUT / "lostcities" / "lostcities" / "profiles" / "aaaaaaaaz15Flat.json"
        profile_dst.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(profile_src, profile_dst)

    print("Migration complete:", json.dumps(stats, indent=2))


if __name__ == "__main__":
    main()
