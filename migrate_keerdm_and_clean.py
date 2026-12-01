#!/usr/bin/env python3
"""Merge Keerdm Zombie Essentials data, remap immersive_weathering, and strip weathering= properties."""

import json
import re
import shutil
from pathlib import Path

KEERDM_DATA = Path("work_decompiled/keerdm_zombie_essentials/extracted/data")
DATA_OUT = Path("src/main/resources/data")

IW_PATTERN = re.compile(r"immersive_weathering:([a-z0-9_]+)(\[[^\]]*\])?")
WEATHERING_PATTERNS = [
    re.compile(r",weathering(?:=|\\u003d)(?:false|true)"),
    re.compile(r"weathering(?:=|\\u003d)(?:false|true),"),
    re.compile(r"\[weathering(?:=|\\u003d)(?:false|true)\]"),
]


def map_iw_id(block_id: str) -> tuple[str, bool]:
    name = block_id.split(":", 1)[1]
    if name in ("ivy", "soot", "weeds") or name.endswith("_leaf_pile"):
        return ("minecraft:air", False)
    if name == "moss_clump":
        return ("minecraft:moss_block", False)
    if name == "charred_planks":
        return ("minecraft:dark_oak_planks", False)
    if name == "charred_slab":
        return ("minecraft:dark_oak_slab", True)
    if name == "charred_stairs":
        return ("minecraft:dark_oak_stairs", True)
    if name.endswith("_iron_bars"):
        return ("minecraft:iron_bars", True)
    if name.endswith("_iron_door"):
        return ("minecraft:iron_door", True)
    if name.endswith("_iron_trapdoor"):
        return ("minecraft:iron_trapdoor", True)
    if name.endswith("_slab"):
        return ("minecraft:stone_brick_slab" if "brick" in name else "minecraft:cobblestone_slab", True)
    if name.endswith("_stairs"):
        return ("minecraft:stone_brick_stairs" if "brick" in name else "minecraft:cobblestone_stairs", True)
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


def scrub_text(txt: str) -> tuple[str, int, int]:
    iw_count = 0

    def iw_repl(m: re.Match) -> str:
        nonlocal iw_count
        iw_count += 1
        target, keep_props = map_iw_id(f"immersive_weathering:{m.group(1)}")
        props = m.group(2) or ""
        return f"{target}{props}" if keep_props else target

    txt = IW_PATTERN.sub(iw_repl, txt)

    w_count = 0
    for pat in WEATHERING_PATTERNS:
        txt, n = pat.subn("", txt)
        w_count += n

    return txt, iw_count, w_count


def update_loot_functions(obj):
    if isinstance(obj, dict):
        out = {}
        for k, v in obj.items():
            if k == "function" and v in ("set_nbt", "minecraft:set_nbt"):
                out[k] = "minecraft:set_custom_data"
            else:
                out[k] = update_loot_functions(v)
        return out
    if isinstance(obj, list):
        return [update_loot_functions(x) for x in obj]
    return obj


def main():
    merged = 0
    iw_total = 0
    w_total = 0

    # 1. Merge Keerdm data/ into src/main/resources/data/
    for f in sorted(KEERDM_DATA.rglob("*")):
        if not f.is_file():
            continue
        rel = f.relative_to(KEERDM_DATA)
        parts = list(rel.parts)
        if len(parts) >= 2 and parts[1] == "loot_tables":
            parts[1] = "loot_table"
        dst = DATA_OUT / Path(*parts)
        dst.parent.mkdir(parents=True, exist_ok=True)

        if f.suffix == ".json":
            txt = f.read_text(encoding="utf-8", errors="replace")
            txt, iw_c, w_c = scrub_text(txt)
            iw_total += iw_c
            w_total += w_c
            parsed = json.loads(txt)
            if len(parts) >= 2 and parts[1] == "loot_table":
                parsed = update_loot_functions(parsed)

            # Merge overlapping chestloot.json
            if rel.as_posix() == "lostcities/lostcities/conditions/chestloot.json" and dst.exists():
                existing = json.loads(dst.read_text(encoding="utf-8"))
                vals = list(existing.get("values", []))
                seen = {json.dumps(v, sort_keys=True) for v in vals}
                for v in parsed.get("values", []):
                    key = json.dumps(v, sort_keys=True)
                    if key not in seen:
                        vals.append(v)
                        seen.add(key)
                existing["values"] = vals
                parsed = existing

            dst.write_text(json.dumps(parsed, indent=2) + "\n", encoding="utf-8")
        else:
            shutil.copy2(f, dst)
        merged += 1

    # 2. Strip leftover weathering= and immersive_weathering across ALL JSONs in src/main/resources/data/
    cleaned_files = 0
    for f in DATA_OUT.rglob("*.json"):
        txt = f.read_text(encoding="utf-8", errors="replace")
        new_txt, iw_c, w_c = scrub_text(txt)
        if new_txt != txt:
            f.write_text(new_txt, encoding="utf-8")
            cleaned_files += 1
            iw_total += iw_c
            w_total += w_c

    print(f"Merged {merged} Keerdm data files; cleaned {cleaned_files} existing JSON files (iw_remapped={iw_total}, weathering_stripped={w_total})")


if __name__ == "__main__":
    main()
