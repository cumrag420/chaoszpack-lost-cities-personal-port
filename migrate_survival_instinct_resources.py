#!/usr/bin/env python3
"""Merge and migrate survival_instinct assets and data into src/main/resources/ for NeoForge 1.21.1."""

import json
import shutil
from pathlib import Path

SRC_ROOT = Path("work_decompiled/survival_instinct/extracted")
ASSETS_OUT = Path("src/main/resources/assets")
DATA_OUT = Path("src/main/resources/data")

TOP_RENAMES = {
    "structures": "structure",
    "loot_tables": "loot_table",
    "recipes": "recipe",
    "advancements": "advancement",
    "forge": "neoforge",
}

TAG_RENAMES = {
    "blocks": "block",
    "items": "item",
}


def map_relpath(rel: Path) -> Path:
    parts = list(rel.parts)
    if len(parts) >= 2:
        ns = parts[0]
        if ns == "survival_instinct" and parts[1] in TOP_RENAMES:
            parts[1] = TOP_RENAMES[parts[1]]
        elif parts[1] in ("structures", "loot_tables", "recipes", "advancements"):
            parts[1] = TOP_RENAMES[parts[1]]
        if parts[1] == "tags" and len(parts) >= 3 and parts[2] in TAG_RENAMES:
            parts[2] = TAG_RENAMES[parts[2]]
    return Path(*parts)


def migrate_json(src: Path, dst: Path, is_recipe: bool, is_biome_mod: bool, is_tag: bool):
    data = json.loads(src.read_text(encoding="utf-8"))

    if is_biome_mod:
        if data.get("type") == "forge:add_features":
            data["type"] = "neoforge:add_features"
        if isinstance(data.get("biomes"), dict) and data["biomes"].get("type") == "forge:any":
            data["biomes"]["type"] = "neoforge:any"

    if is_recipe and "result" in data:
        res = data["result"]
        if isinstance(res, str):
            data["result"] = {"id": res}
        elif isinstance(res, dict) and "item" in res and "id" not in res:
            res["id"] = res.pop("item")

    if is_tag and dst.exists():
        existing = json.loads(dst.read_text(encoding="utf-8"))
        vals = list(existing.get("values", []))
        for v in data.get("values", []):
            if v not in vals:
                vals.append(v)
        existing["values"] = vals
        data = existing

    dst.parent.mkdir(parents=True, exist_ok=True)
    dst.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


def main():
    assets_count = 0
    src_assets = SRC_ROOT / "assets"
    if src_assets.is_dir():
        for f in src_assets.rglob("*"):
            if f.is_file():
                dst = ASSETS_OUT / f.relative_to(src_assets)
                dst.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(f, dst)
                assets_count += 1

    data_count = 0
    src_data = SRC_ROOT / "data"
    if src_data.is_dir():
        for f in src_data.rglob("*"):
            if not f.is_file():
                continue
            rel = f.relative_to(src_data)
            mapped = map_relpath(rel)
            dst = DATA_OUT / mapped
            dst.parent.mkdir(parents=True, exist_ok=True)
            if f.suffix == ".json":
                parts = mapped.parts
                is_recipe = len(parts) >= 2 and parts[1] == "recipe"
                is_biome_mod = len(parts) >= 3 and parts[1] == "neoforge" and parts[2] == "biome_modifier"
                is_tag = len(parts) >= 2 and parts[1] == "tags"
                migrate_json(f, dst, is_recipe, is_biome_mod, is_tag)
            else:
                shutil.copy2(f, dst)
            data_count += 1

    print(f"Merged survival_instinct: {assets_count} asset files, {data_count} data files")


if __name__ == "__main__":
    main()
