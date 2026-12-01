#!/usr/bin/env python3
"""Generate realistic 100%-roster tiered TaCZ 1.2.0 chest loot tables and wire structure loot references."""

import gzip
import json
import re
import struct
import zipfile
from pathlib import Path
from migrate_resources import NBTReader, TAG_STRING, write_nbt_payload, write_nbt_str

TACZ_JAR = Path("libs_1.21.1/tacz-neoforge-1.21.1-1.2.0-hotfix.jar")
LC_LOOT_DIR = Path("src/main/resources/data/chaoszpack_lc_loot/loot_table/chests")
KEERDM_LOOT_DIR = Path("src/main/resources/data/keerdm_zombie_essentials/loot_table/chests")
SI_LOOT_DIR = Path("src/main/resources/data/survival_instinct/loot_table/chests")
LC_COND_DIR = Path("src/main/resources/data/lostcities/lostcities/conditions")
LC_PARTS_DIR = Path("src/main/resources/data/lostcities/lostcities/parts")
WATCHTOWER_NBT = Path("src/main/resources/data/chaoszpack_structures/structure/watch_tower_1.nbt")


def loads_lenient(raw: bytes) -> dict:
    s = raw.decode("utf-8", errors="replace")
    s = re.sub(r"/\*.*?\*/", "", s, flags=re.DOTALL)
    s = re.sub(r"//.*", "", s)
    s = re.sub(r",(\s*[}\]])", r"\1", s)
    return json.loads(s)


def extract_tacz_roster():
    guns = {}
    ammos = {}
    attachments = {"scope": [], "muzzle": [], "grip": [], "stock": [], "extended_mag": [], "laser": []}
    with zipfile.ZipFile(TACZ_JAR) as zf:
        names = set(zf.namelist())
        for n in sorted(names):
            if "index/guns/" in n and n.endswith(".json"):
                slug = Path(n).stem
                gid = f"tacz:{slug}"
                idx = loads_lenient(zf.read(n))
                data_ref = idx.get("data", f"tacz:{slug}_data").split(":")[-1]
                dp = f"assets/tacz/custom/tacz_default_gun/data/tacz/data/guns/{data_ref}.json"
                gd = loads_lenient(zf.read(dp)) if dp in names else {}
                fmodes = gd.get("fire_mode", ["semi"])
                guns[gid] = {
                    "id": gid,
                    "type": idx.get("type", "rifle"),
                    "ammo": gd.get("ammo", "tacz:9mm"),
                    "fire_mode": fmodes[0].upper() if fmodes else "SEMI",
                }
            elif "index/ammo/" in n and n.endswith(".json"):
                slug = Path(n).stem
                aid = f"tacz:{slug}"
                ad = loads_lenient(zf.read(n))
                ammos[aid] = {"id": aid, "stack_size": int(ad.get("stack_size", 60))}
            elif "index/attachments/" in n and n.endswith(".json"):
                slug = Path(n).stem
                aid = f"tacz:{slug}"
                ad = loads_lenient(zf.read(n))
                atype = ad.get("type", "scope")
                attachments.setdefault(atype, []).append(aid)
    return guns, ammos, attachments


# Tier A: Basic revolvers & basic civilian shotguns (+ rare M870)
TIER_A_WEIGHTS = {
    "tacz:taurus943": 14,
    "tacz:rhino357": 12,
    "tacz:lonetrail": 8,
    "tacz:taurus500": 6,
    "tacz:db_short": 14,
    "tacz:db_long": 12,
    "tacz:m1897": 10,
    "tacz:m870": 2,
}

# Tier B: Bolt-action, lever-action, trapdoor, and semi-auto marksman rifles ONLY
TIER_B_WATCHTOWER = [
    "tacz:springfield1873",
    "tacz:m1866",
    "tacz:kar98",
    "tacz:m700",
    "tacz:sks_tactical",
    "tacz:svd",
    "tacz:scar_mk20",
    "tacz:spr15hb",
]

# Tier C: Service & machine pistols, SMGs/PDWs, and tactical shotguns
TIER_C_POLICE = [
    "tacz:glock_17",
    "tacz:m9a4",
    "tacz:m1911",
    "tacz:p320",
    "tacz:cz75",
    "tacz:b93r",
    "tacz:hk_mk23",
    "tacz:tec_9",
    "tacz:hk_mp5a5",
    "tacz:ump45",
    "tacz:uzi",
    "tacz:vector45",
    "tacz:p90",
    "tacz:hk_mp7a1",
    "tacz:m870",
    "tacz:m1014",
    "tacz:spas_12",
    "tacz:aa12",
]

# Tier D: Assault & battle rifles, LMGs & Minigun, heavy snipers & hand cannons, launchers
TIER_D_MILITARY = [
    "tacz:m16a1",
    "tacz:m16a4",
    "tacz:m4a1",
    "tacz:urgi",
    "tacz:mk18",
    "tacz:mcx_spear_lt",
    "tacz:ak47",
    "tacz:ak74m",
    "tacz:ak12",
    "tacz:qbz_95",
    "tacz:type_81",
    "tacz:qbz_191",
    "tacz:aug",
    "tacz:hk416d",
    "tacz:g36k",
    "tacz:scar_l",
    "tacz:hk_g3",
    "tacz:fn_fal",
    "tacz:scar_h",
    "tacz:mk14",
    "tacz:hcar",
    "tacz:qr_24",
    "tacz:m249",
    "tacz:rpk",
    "tacz:pkm",
    "tacz:fn_evolys",
    "tacz:minigun",
    "tacz:ai_awp",
    "tacz:mrad",
    "tacz:m95",
    "tacz:m107",
    "tacz:hm50b",
    "tacz:deagle",
    "tacz:deagle_golden",
    "tacz:timeless50",
    "tacz:rpg7",
    "tacz:m320",
]


def gun_entry(gun: dict, weight: int) -> dict:
    return {
        "type": "minecraft:item",
        "name": "tacz:modern_kinetic_gun",
        "weight": weight,
        "functions": [
            {
                "function": "minecraft:set_custom_data",
                "tag": f'{{GunFireMode:"{gun["fire_mode"]}",GunId:"{gun["id"]}",HasBulletInBarrel:1b}}',
            },
            {
                "function": "minecraft:set_count",
                "count": {"min": 1, "max": 1},
            },
        ],
    }


def ammo_entry(ammo_id: str, stack_size: int, weight: int) -> dict:
    cmin = 1 if stack_size <= 6 else max(2, stack_size // 8)
    cmax = min(stack_size, max(cmin + 1, stack_size // 3))
    return {
        "type": "minecraft:item",
        "name": "tacz:ammo",
        "weight": weight,
        "functions": [
            {
                "function": "minecraft:set_custom_data",
                "tag": f'{{AmmoId:"{ammo_id}"}}',
            },
            {
                "function": "minecraft:set_count",
                "count": {"min": cmin, "max": cmax},
            },
        ],
    }


def attachment_entry(att_id: str, weight: int) -> dict:
    return {
        "type": "minecraft:item",
        "name": "tacz:attachment",
        "weight": weight,
        "functions": [
            {
                "function": "minecraft:set_custom_data",
                "tag": f'{{AttachmentId:"{att_id}"}}',
            },
            {
                "function": "minecraft:set_count",
                "count": {"min": 1, "max": 1},
            },
        ],
    }


def preserve_non_tacz_pools(path: Path) -> list:
    if not path.is_file():
        return []
    data = json.loads(path.read_text(encoding="utf-8"))
    kept_pools = []
    for pool in data.get("pools", []):
        non_tacz = [e for e in pool.get("entries", []) if not e.get("name", "").startswith("tacz:")]
        if non_tacz:
            new_pool = dict(pool)
            new_pool["entries"] = non_tacz
            kept_pools.append(new_pool)
    return kept_pools


def write_loot_table(path: Path, pools: list):
    path.parent.mkdir(parents=True, exist_ok=True)
    doc = {"type": "minecraft:chest", "pools": pools}
    path.write_text(json.dumps(doc, indent=2) + "\n", encoding="utf-8")


def add_loot_table_pool(path: Path, ref_table: str):
    doc = json.loads(path.read_text(encoding="utf-8"))
    pools = doc.get("pools", [])
    already = any(
        any(e.get("value") == ref_table for e in p.get("entries", []))
        for p in pools
    )
    if not already:
        pools.append({
            "rolls": {"min": 0, "max": 1},
            "entries": [
                {
                    "type": "minecraft:loot_table",
                    "value": ref_table,
                    "weight": 1,
                }
            ],
        })
        doc["pools"] = pools
        path.write_text(json.dumps(doc, indent=2) + "\n", encoding="utf-8")


def wire_watchtower_nbt():
    raw = gzip.decompress(WATCHTOWER_NBT.read_bytes())
    root_t, root_name, root_val = NBTReader(raw).parse_root()
    updated = 0
    for t, name, val in root_val[1]:
        if name == "blocks":
            for blk in val[1][1]:
                for bt, bn, bv in blk[1]:
                    if bn == "nbt":
                        entries = bv[1]
                        if not any(en == "LootTable" for _, en, _ in entries):
                            entries.append((TAG_STRING, "LootTable", ("string", "chaoszpack_lc_loot:chests/watchtower")))
                            updated += 1
    out = struct.pack(">B", root_t) + write_nbt_str(root_name) + write_nbt_payload(root_t, root_val)
    WATCHTOWER_NBT.write_bytes(gzip.compress(out))
    print(f"Wired watch_tower_1.nbt drawer LootTable ({updated} block entities)")


def main():
    guns, ammos, attachments = extract_tacz_roster()

    tier_a_ids = list(TIER_A_WEIGHTS.keys())
    assigned = set(tier_a_ids + TIER_B_WATCHTOWER + TIER_C_POLICE + TIER_D_MILITARY)
    missing = sorted(set(guns.keys()) - assigned)
    extra = sorted(assigned - set(guns.keys()))
    assert not extra, f"Unknown guns in tier lists: {extra}"
    if missing:
        print("Assigning uncategorized guns to Tier D:", missing)
        TIER_D_MILITARY.extend(missing)

    all_assigned = set(tier_a_ids + TIER_B_WATCHTOWER + TIER_C_POLICE + TIER_D_MILITARY)
    assert all_assigned == set(guns.keys()), "Gun coverage mismatch!"
    print(f"Verified 100% gun coverage: {len(all_assigned)} / {len(guns)} guns")

    def make_gun_pool(gun_weight_map, min_rolls, max_rolls, empty_weight=0):
        entries = [gun_entry(guns[gid], w) for gid, w in gun_weight_map.items()]
        if empty_weight > 0:
            entries.append({"type": "minecraft:empty", "weight": empty_weight})
        return {"rolls": {"min": min_rolls, "max": max_rolls}, "entries": entries}

    def make_ammo_pool(ammo_ids, min_rolls, max_rolls):
        entries = [ammo_entry(aid, ammos[aid]["stack_size"], 20) for aid in sorted(ammo_ids) if aid in ammos]
        return {"rolls": {"min": min_rolls, "max": max_rolls}, "entries": entries}

    def tier_ammos(gun_ids):
        return {guns[gid]["ammo"] for gid in gun_ids if guns[gid]["ammo"] in ammos}

    # Tier A: Suburban, SuburbanAmmo, Shop, Walmart, and generic fallback tacz_gunchest
    tier_a_ammo = tier_ammos(tier_a_ids)
    for fname in ("suburban.json", "shop.json", "walmart.json"):
        p = LC_LOOT_DIR / fname
        pools = [make_gun_pool(TIER_A_WEIGHTS, 0, 1, empty_weight=75), make_ammo_pool(tier_a_ammo, 1, 2)]
        pools.extend(preserve_non_tacz_pools(p))
        write_loot_table(p, pools)

    p_subammo = LC_LOOT_DIR / "suburbanammo.json"
    pools_subammo = [make_ammo_pool(tier_a_ammo, 1, 3)]
    pools_subammo.extend(preserve_non_tacz_pools(p_subammo))
    write_loot_table(p_subammo, pools_subammo)

    # Generic fallback keerdm tacz_gunchest -> Tier A civilian guns + ammo only
    write_loot_table(
        KEERDM_LOOT_DIR / "tacz_gunchest.json",
        [make_gun_pool(TIER_A_WEIGHTS, 0, 1, empty_weight=60), make_ammo_pool(tier_a_ammo, 1, 2)],
    )
    # Generic abandoned cars: basic -> Tier A, emergency -> Tier C, advanced -> Tier B/D
    write_loot_table(
        KEERDM_LOOT_DIR / "abandoned_car_basic_tacz.json",
        [make_gun_pool(TIER_A_WEIGHTS, 0, 1, empty_weight=75), make_ammo_pool(tier_a_ammo, 1, 2)],
    )
    write_loot_table(
        KEERDM_LOOT_DIR / "abandoned_car_emergency_tacz.json",
        [make_gun_pool({g: 10 for g in TIER_C_POLICE}, 0, 1, empty_weight=55), make_ammo_pool(tier_ammos(TIER_C_POLICE), 1, 3)],
    )

    # Tier B: Watchtower (bolt, lever, trapdoor, semi-auto marksman rifles ONLY)
    tier_b_ammo = tier_ammos(TIER_B_WATCHTOWER)
    optics = attachments.get("scope", [])
    wt_pools = [
        make_gun_pool({g: 10 for g in TIER_B_WATCHTOWER}, 1, 2),
        make_ammo_pool(tier_b_ammo, 2, 4),
    ]
    if optics:
        wt_pools.append({
            "rolls": {"min": 0, "max": 2},
            "entries": [attachment_entry(a, 10) for a in optics],
        })
    write_loot_table(LC_LOOT_DIR / "watchtower.json", wt_pools)

    # Tier C: Police Stations (service/machine pistols, SMGs/PDWs, tactical shotguns)
    tier_c_ammo = tier_ammos(TIER_C_POLICE)
    tactical_atts = (
        attachments.get("scope", [])
        + attachments.get("muzzle", [])
        + attachments.get("grip", [])
        + attachments.get("laser", [])
    )
    pol_pools = [
        make_gun_pool({g: 10 for g in TIER_C_POLICE}, 1, 2),
        make_ammo_pool(tier_c_ammo, 2, 4),
    ]
    if tactical_atts:
        pol_pools.append({
            "rolls": {"min": 1, "max": 2},
            "entries": [attachment_entry(a, 10) for a in tactical_atts],
        })
    write_loot_table(LC_LOOT_DIR / "police.json", pol_pools)

    # Tier D: Military Bases, Bunkers, Hospitals/Firestations & Aircraft Carrier
    tier_d_ammo = tier_ammos(TIER_D_MILITARY) | {"tacz:68x51fury", "tacz:762x25"}
    all_atts = [a for lst in attachments.values() for a in lst]
    mil_pools = [
        make_gun_pool({g: 10 for g in TIER_D_MILITARY}, 1, 3),
        make_ammo_pool(tier_d_ammo, 2, 5),
    ]
    if all_atts:
        mil_pools.append({
            "rolls": {"min": 1, "max": 3},
            "entries": [attachment_entry(a, 10) for a in all_atts],
        })
    write_loot_table(LC_LOOT_DIR / "military.json", mil_pools)

    for fname in ("bigbuildings.json", "firestation.json", "hospital.json", "observatory.json"):
        p = LC_LOOT_DIR / fname
        pools = [
            make_gun_pool({g: 10 for g in TIER_D_MILITARY}, 0, 2, empty_weight=40),
            make_ammo_pool(tier_d_ammo, 1, 3),
        ]
        pools.extend(preserve_non_tacz_pools(p))
        write_loot_table(p, pools)

    # Global ammo.json: ALL 25 TaCZ ammo types
    write_loot_table(LC_LOOT_DIR / "ammo.json", [make_ammo_pool(ammos.keys(), 2, 4)])

    # Update generic Lost Cities chestloot.json fallback so regular chests use suburban instead of bigbuildings
    chestloot_path = LC_COND_DIR / "chestloot.json"
    if chestloot_path.is_file():
        cl = json.loads(chestloot_path.read_text(encoding="utf-8"))
        for v in cl.get("values", []):
            if v.get("value") == "chaoszpack_lc_loot:chests/bigbuildings":
                v["value"] = "chaoszpack_lc_loot:chests/suburban"
        chestloot_path.write_text(json.dumps(cl, indent=2) + "\n", encoding="utf-8")

    # Wire watch_tower_1.nbt
    wire_watchtower_nbt()

    # Wire Lost Cities Police Stations & Aircraft Carrier conditions/parts
    (LC_COND_DIR / "policeloot.json").write_text(json.dumps({
        "values": [
            {"factor": 35, "value": "chaoszpack_lc_loot:chests/police"},
            {"factor": 10, "value": "chaoszpack_lc_loot:chests/ammo"},
        ]
    }, indent=2) + "\n", encoding="utf-8")

    (LC_COND_DIR / "aircraftcarrier.json").write_text(json.dumps({
        "values": [
            {"factor": 35, "value": "chaoszpack_lc_loot:chests/military"},
            {"factor": 10, "value": "chaoszpack_lc_loot:chests/ammo"},
        ]
    }, indent=2) + "\n", encoding="utf-8")

    for f in LC_PARTS_DIR.glob("policestation*.json"):
        txt = f.read_text()
        if '"bigbuildingsloot"' in txt:
            f.write_text(txt.replace('"bigbuildingsloot"', '"policeloot"'))
    for f in LC_PARTS_DIR.glob("aircraftcarrier*.json"):
        txt = f.read_text()
        if '"bigbuildingsloot"' in txt:
            f.write_text(txt.replace('"bigbuildingsloot"', '"aircraftcarrier"'))

    # Wire survival_instinct chests
    add_loot_table_pool(SI_LOOT_DIR / "military_loot.json", "chaoszpack_lc_loot:chests/military")
    add_loot_table_pool(SI_LOOT_DIR / "facility_loot.json", "chaoszpack_lc_loot:chests/military")
    add_loot_table_pool(SI_LOOT_DIR / "facility_office.json", "chaoszpack_lc_loot:chests/military")
    add_loot_table_pool(SI_LOOT_DIR / "fire_station.json", "chaoszpack_lc_loot:chests/firestation")
    add_loot_table_pool(SI_LOOT_DIR / "suburban_house_loot.json", "chaoszpack_lc_loot:chests/suburban")


if __name__ == "__main__":
    main()
