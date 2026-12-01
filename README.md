# ChaosZPack — NeoForge 1.21.1 All-In-One

A unified **Minecraft 1.21.1 (NeoForge)** port and gameplay overhaul of **ChaosZPack**, packaging ported 1.20.1 mods, Lost Cities apocalypse worldgen, tiered TaCZ firearm progression, IRL-timed loot regeneration, and zero-config startup optimization into a single self-bootstrapping mod JAR (`ChaosZPack-1.21.1-AllInOne-1.0.0.jar`).

> **⚠️ WARNING / DISCLAIMER (READ BEFORE DROPPING THIS INTO `mods/`)**
>
> **I am not responsible for corrupted saves, lost Hardcore worlds, spontaneous JVM OutOfMemory explosions, getting ambushed at night with an empty mag, your base getting overrun while sorting chests, or you staying up until 4 AM looting watchtowers on a work night.** You chose to drop this JAR into your `mods/` folder—back up your worlds first, and if you point the finger at me for ruining your sleep schedule, I will laugh at you.
>
> Also, full transparency: **I am an idiot who doesn't know how to code and ported/built this entire project using AI.** If the bytecode catches fire or a zombie figures out how to open your doors, blame the robot, not me.

---

## Key Gameplay Features

- **Loot-Only TaCZ Firearms**: All TaCZ firearms are non-destructively filtered out of crafting (`TaczGunRecipeFilter`), keeping ammo, attachments, and workstations craftable while preserving unmodified `tacz_default_gun` packs.
- **Location-Tiered Weapon Progression** (100% of TaCZ `1.2.0-hotfix` guns lootable):
  - **Schools (`chaoszpack_lc_loot:chests/school`)**: Exclusive home of all AR-15 / M4 / M16 / SPR-15 platform rifles (`tacz:m4a1`, `tacz:m16a1`, `tacz:m16a4`, `tacz:spr15hb`, `tacz:mk18`, `tacz:urgi`) + `5.56x45` ammo. 😉
  - **Suburban Houses**: Basic revolvers and civilian shotguns.
  - **Watchtowers**: Bolt-action, lever-action, and semi-auto rifles.
  - **Police Stations**: Service handguns, SMGs, and tactical shotguns.
  - **Military Bases**: Assault rifles, battle rifles, LMGs, heavy anti-materiel snipers, hand cannons, and launchers.
- **Hospital & Gas-Station-Exclusive Medical Supplies**: All 12 **Survival Instinct** medical items (syringes, adrenaline/morphine injectors, blood syringes, medkits, bandages, painkillers, antibiotics, alcohol wipes) are restricted exclusively to **Hospitals** and **Gas Stations**.
- **Per-Building Firearm Cap (`GunCapLootModifier`)**: Caps generated firearms per 2×2-chunk building sector (1–2 guns for houses, schools, watchtowers, and police stations; up to 4 for large military/hospital complexes) to prevent chest-spam gun flooding.
- **Consolidated Ammo & Organized Loot (`ContainerLootOrganizer`)**: Automatically merges identical item stacks (combining scattered 1-round TaCZ ammo fragments by item + data components) and compacts loot toward the top slots on container generation/open.
- **IRL-Timed Loot Regeneration (`LootRegenEvents` & `LootRegenSavedData`)**:
  - **Watchtowers**: Regenerate every **24 real-world hours**.
  - **Police / Military / Hospital / Fire Station / Observatory / Big Buildings**: Regenerate every **4 real-world hours**.
  - **Residential Houses & Regular Shops**: Permanently non-regenerating.
- **Zero-Config Early Bootstrap (`EarlyBootstrapService` & `SetupProfileInstaller`)**:
  - Runs during ModLauncher bootstrap *before* NeoForge reads configs or constructs mods.
  - Pre-extracts `tacz_default_gun` via standard `ZipInputStream` I/O (preventing Linux/Java 21 Jar-in-Jar `Bad file descriptor` failures).
  - Enforces `maxThreads = 1` in `config/fml.toml` to prevent Create parallel `RegisterEvent` races.
  - Installs the `aaaaaaaaz15Flat` Lost Cities profile and tuned gameplay configs (`lostcities-server.toml`, `tacz-server.toml`, `minetraps-server.toml`, etc.).
  - Generates low-RAM defaults (`config/QuantifiedAPI/quantified_config.json` with GPU probing disabled, and `config/modernfix-mixins.properties` with `mixin.perf.dynamic_resources=true`).

---

## Recommended Companion Mods

For the best performance and visual experience alongside either edition, install these separately in your `mods/` folder:
- **ModernFix `5.28.0`** (automatically picks up the generated `mixin.perf.dynamic_resources=true` setting)
- **FerriteCore `7.0.3`**
- **Sodium `0.6.13`** & **Iris `1.8.8`**

---

## Editions & Installation

- **Thin Edition (`ChaosZPack-1.21.1-Thin-1.0.0.jar`)** *(available on GitHub Releases)*: Contains only ChaosZPack's ported code, loot tables, configs, and Lost Cities data with zero third-party binaries bundled. Requires **Minecraft `1.21.1`**, **NeoForge `21.1.90`+**, and the **Required** base mods below in your `mods/` folder.
- **All-In-One Edition (`ChaosZPack-1.21.1-AllInOne-1.0.0.jar`)**: Single drop-and-go JAR with all Required base mods pre-bundled (not published on GitHub Releases for obvious licensing/redistribution reasons).

### Tested Mod Versions

| Mod Name | Exact Tested Version | Status |
| --- | --- | --- |
| **NeoForge** | `21.1.90` | Required (Loader) |
| **LostCities** | `1.21-8.4.8` | Required (Thin Edition) |
| **McJtyLib** | `1.21-9.0.23` | Required (Thin Edition) |
| **LC2H [Lost Cities: Multithreaded]** | `4.3.1-LTS` | Required (Thin Edition) |
| **Quantified API** | `2.2.4` | Required (Thin Edition) |
| **Timeless & Classics Guns: Zero (TaCZ)** | `1.2.0-hotfix` | Required (Thin Edition) |
| **Create** | `6.0.9` | Required (Thin Edition) |
| **Create Deco** | `2.1.3` | Required (Thin Edition) |
| **Doomsday Decoration RE** | `1.2.2` | Required (Thin Edition) |
| **Doomsday Translations** | `1.0.7` | Required (Thin Edition) |
| **Berezka API** | `1.2.9.7-beta.1` | Required (Thin Edition) |
| **MrCrayfish's Furniture Mod: Refurbished** | `1.0.22` | Required (Thin Edition) |
| **Framework** | `0.13.11` | Required (Thin Edition) |
| **GeckoLib 4** | `4.9.5` | Required (Thin Edition) |
| **Horror Element Mod** | `1.6.2` | Required (Thin Edition) |
| **MineTraps** | `3.0.2` | Required (Thin Edition) |
| **ModernFix** | `5.28.0` | Optional (Performance) |
| **FerriteCore** | `7.0.3` | Optional (Performance) |
| **Sodium** | `0.6.13` | Optional (Performance) |
| **Iris** | `1.8.8` | Optional (Shaders) |

---

## Building from Source

### Prerequisites
- **Java 21 (JDK 21)** (required by Gradle 8.10.2 & NeoForge `21.1.90`)
- All required dependency JARs placed in `libs_1.21.1/` (not tracked in Git due to size)

### Build Command
```bash
JAVA_HOME="/path/to/jdk-21" ./gradlew build --no-daemon
```
Running `./gradlew build` outputs **both** artifacts:
- `build/libs/ChaosZPack-1.21.1-Thin-1.0.0.jar` (standalone Thin Edition without third-party binaries)
- `build/libs/ChaosZPack-1.21.1-AllInOne-1.0.0.jar` (unified All-In-One Edition; requires placing the required base mod JARs into `libs_1.21.1/` first)

To build **only** the Thin Edition, run:
```bash
JAVA_HOME="/path/to/jdk-21" ./gradlew thinJar --no-daemon
```

---

## Credits & Attribution

| Mod / Pack | Mod ID | Version | Author(s) |
| --- | --- | --- | --- |
| **Timeless & Classics Guns: Zero (TaCZ)** | `tacz` | `1.2.0-hotfix` | TaCZ Team (TartaricAcid & contributors) |
| **LostCities** | `lostcities` | `8.4.8` | McJty |
| **McJtyLib** | `mcjtylib` | `9.0.23` | McJty |
| **LC2H [Lost Cities: Multithreaded]** | `lc2h` | `4.3.1-LTS` | Admany |
| **Quantified API** | `quantified` | `2.2.4` | Admany |
| **Create** | `create` | `6.0.9` | simibubi |
| **Create Deco** | `createdeco` | `2.1.3` | Kayla, Talrey, Ordana, Cassian |
| **Doomsday Decoration RE** | `doomsday_decoration` | `1.2.2` | Raiiiden, Huzai |
| **Doomsday Translations** | `doomsday_translations` | `1.0.7` | Berezka |
| **Berezka API** | `berezka_api` | `1.2.9.7-beta.1` | Berezka |
| **MrCrayfish's Furniture Mod: Refurbished** | `refurbished_furniture` | `1.0.22` | MrCrayfish |
| **Framework** | `framework` | `0.13.11` | MrCrayfish |
| **GeckoLib 4** | `geckolib` | `4.9.5` | Gecko, Eliot, AzureDoom, DerToaster, Tslat, Witixin |
| **Horror Element Mod** | `horror_element_mod` | `1.6.2` | Predator97427fr |
| **MineTraps** | `minetraps` | `3.0.2` | XxRexRaptorxX (RexRaptor) |
| **ChaosZPack / Structures / Bandits / Device Mod / Security Essentials** | `chaoszpack`, `chaoszpack_structures`, `chaoszprojectbandits`, `chaoscrafts_device_mod`, `chaoscrafts_security_essentials` | `1.4.1` / `1.0.2` / `1.0.0` / `1.9.0-beta` / `0.5.2-beta` | ChaosCraft |
| **Survival Instinct** | `survival_instinct` | `1.0.2` | tohir, MCreator |
| **Keerdm's Zombie Apocalypse Essentials** | `keerdm_zombie_essentials` | `1.4` | keerdm |

---

## License

- Original NeoForge 1.21.1 port code, bootstrap utilities, loot modifiers, and configs are licensed under the **MIT License** — see [LICENSE](LICENSE).
- All bundled and ported third-party mods remain the intellectual property of their respective authors under their original licenses. See [CREDITS.md](CREDITS.md) for license details.
