#!/usr/bin/env python3
"""Download 1.21.1 NeoForge mod JARs from Modrinth into libs_1.21.1/."""

import json
import os
import sys
from pathlib import Path
import requests

MODRINTH_API = "https://api.modrinth.com/v2"
HEADERS = {"User-Agent": "chaoszpack-port-setup/1.0.0"}
OUT_DIR = Path("libs_1.21.1")

EXCLUDED_SLUGS = {
    "lcprofilefetch",
    "immersive-weathering",
    "moonlight",
    "moonlight-lib",
    "embeddium",
    "oculus",
    "ocuwheel",
    "quantified",
    "quantified-api",
}

# Target mods: (display_name, list of candidate Modrinth slugs or search queries)
MODS = [
    ("Create", ["create"], "Create"),
    ("Create Deco", ["create-deco"], "Create Deco"),
    ("Refurbished Furniture", ["refurbished-furniture"], "Refurbished Furniture"),
    ("Framework", ["framework"], "Framework"),
    ("The Lost Cities", ["the-lost-cities", "lostcities"], "The Lost Cities"),
    ("McJtyLib", ["mcjtylib"], "McJtyLib"),
    ("LC2H | Lost Cities: Multithreaded", ["lc2h-omni", "lc2h"], "lc2h-omni"),
    ("TaCZ", ["tacz", "timeless-and-classics-zero"], "Timeless and Classics Zero"),
    ("GeckoLib", ["geckolib"], "GeckoLib"),
    ("Doomsday Decoration", ["doomsday-decoration"], "Doomsday Decoration"),
    ("Doomsday Translations", ["doomsday-translations"], "Doomsday Translations"),
    ("MineTraps", ["minetraps"], "MineTraps"),
    ("Horror Element Mod", ["horror-element-mod"], "Horror Element Mod"),
    ("Berezka API", ["berezka-api", "berezkas-library", "berezka"], "Berezka"),
    ("Survival Instinct", ["survival-instinct"], "Survival Instinct"),
]


def is_excluded(slug: str, filename: str = "") -> bool:
    s = slug.lower()
    f = filename.lower()
    for ex in EXCLUDED_SLUGS:
        if ex in s or ex in f:
            return True
    return False


def get_1211_neoforge_version(project_id_or_slug: str):
    url = f"{MODRINTH_API}/project/{project_id_or_slug}/version"
    params = {
        "loaders": json.dumps(["neoforge"]),
        "game_versions": json.dumps(["1.21.1"]),
    }
    r = requests.get(url, params=params, headers=HEADERS, timeout=20)
    if r.status_code == 404:
        return None
    r.raise_for_status()
    versions = r.json()
    if not versions:
        return None
    # Prefer release, then beta, then alpha; newest first (API returns newest first)
    for vtype in ("release", "beta", "alpha"):
        for v in versions:
            if v.get("version_type") == vtype:
                return v
    return versions[0]


def search_modrinth(query: str):
    url = f"{MODRINTH_API}/search"
    facets = json.dumps([["categories:neoforge"], ["versions:1.21.1"], ["project_type:mod"]])
    params = {"query": query, "facets": facets, "limit": 5}
    r = requests.get(url, params=params, headers=HEADERS, timeout=20)
    r.raise_for_status()
    return r.json().get("hits", [])


def download_file(url: str, dest: Path):
    with requests.get(url, headers=HEADERS, stream=True, timeout=60) as r:
        r.raise_for_status()
        with open(dest, "wb") as f:
            for chunk in r.iter_content(chunk_size=65536):
                if chunk:
                    f.write(chunk)


def main():
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    downloaded = []
    missing = []

    for display_name, slugs, search_q in MODS:
        found_version = None
        matched_slug = None

        for slug in slugs:
            if is_excluded(slug):
                continue
            v = get_1211_neoforge_version(slug)
            if v:
                found_version = v
                matched_slug = slug
                break

        if not found_version:
            hits = search_modrinth(search_q)
            for hit in hits:
                h_slug = hit.get("slug", "")
                h_title = hit.get("title", "")
                if is_excluded(h_slug):
                    continue
                # Check if title/slug is a plausible match
                if any(tok in h_title.lower() or tok in h_slug.lower() for tok in search_q.lower().split() if len(tok) > 2):
                    v = get_1211_neoforge_version(h_slug)
                    if v:
                        # Avoid downloading unrelated mods on vague search
                        print(f"[SEARCH] '{display_name}' -> candidate '{h_title}' ({h_slug})")
                        if display_name.lower() in h_title.lower() or h_slug in slugs or search_q.lower() in h_title.lower():
                            found_version = v
                            matched_slug = h_slug
                            break

        if not found_version:
            print(f"[MISSING] {display_name} (not found for 1.21.1 NeoForge on Modrinth)")
            missing.append(display_name)
            continue

        files = found_version.get("files", [])
        primary = next((f for f in files if f.get("primary")), files[0] if files else None)
        if not primary:
            print(f"[MISSING] {display_name} (version found but no files)")
            missing.append(display_name)
            continue

        filename = primary["filename"]
        if is_excluded(matched_slug, filename):
            print(f"[EXCLUDED] {display_name}: {filename}")
            continue

        dest = OUT_DIR / filename
        if dest.exists():
            print(f"[EXISTS] {display_name}: {filename}")
            downloaded.append((display_name, filename, matched_slug))
            continue

        print(f"[DOWNLOADING] {display_name} ({matched_slug}) -> {filename}")
        download_file(primary["url"], dest)
        downloaded.append((display_name, filename, matched_slug))

    print("\n=== SUMMARY ===")
    print(f"Downloaded ({len(downloaded)}):")
    for name, fn, slug in downloaded:
        print(f"  - {name}: {fn} (slug: {slug})")
    print(f"Missing ({len(missing)}):")
    for name in missing:
        print(f"  - {name}")


if __name__ == "__main__":
    main()
