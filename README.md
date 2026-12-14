# TierPlus (Extended by Pma)

**Enhanced and maintained by Pma10.** Adds SubTiers and KRTiers integration, updates MCTiers to v2, and retains PvPTiers support.

Based on the original [Tiers](https://github.com/PvPTiers/Tiers) mod by Flavio6561 (GPL-3.0).

**Fork maintained at:** https://github.com/Pma10/TiersPlus

## Display behavior

- Region tags (`AS`, `EU`, etc.) are **off by default** on new installations.
- **KRTiers regions are always hidden** in tab, nametags, chat, and player search because its API has no region field.
- Other providers' missing/unknown regions are hidden instead of displaying `Unknown`.
- Existing `config/TiersPlus.json` preferences are preserved. To turn off regions for all providers on an existing installation, disable Regions in Mod Menu or set `"toggleRegion": false`.

## Tier provider integrations

| Provider | Player endpoint | Lookup |
|---|---|---|
| MCTiers | `https://mctiers.net/api/v2/profile/{UUID}` | UUID |
| PvPTiers | `https://pvptiers.com/api/profile/{UUID}` | UUID |
| SubTiers | `https://subtiers.net/api/players/{USERNAME}?view=all-time` | Minecraft name, all-time data |
| KRTiers | `https://krtier.xyz/api/players/{UUID}` | UUID |

KRTiers uses a **flat** JSON response (`sword_tier`, `peak_sword_tier`, `retired_sword_tier` etc.). Its eight supported kits are Sword, Axe, Pot, Netherite Pot (`npot`), UHC, SMP, Crystal (`cpvp`), and Mace. `global_rank` is an overall leaderboard rank, while each `{mode}_rank` is a separate leaderboard position, not a tier high/low flag. Missing/null tiers remain unranked.

- MCTiers' nine kits are supported, including the Spear (spear-mace) kit added in December 2026; PvPTiers, SubTiers and KRTiers have no Spear kit, so that inventory shows as Mace for them. Spear icons are generated at build time from the vanilla netherite spear sprite (`gradle/icon-generator/SpearIconGenerator.java`).
- Existing nametags, tab list, chat, search and mode switching are retained.
- The search screen now has four provider panels and independent refresh buttons.
- Config screen offers left/right/off options for KRTiers with exclusive display slots.
- Provider parsing tolerates both numeric and HT/LT tier values, rank records, optional dates and common JSON wrappers.
- Old `config/Tiers.json` settings are imported into `config/TiersPlus.json` on first load.
- KRTiers icons use the existing mode icon font pending official KRTiers icon assets.

**API compatibility note:** These third-party endpoints may evolve. Live payloads were unavailable during development, so the adapters support known common ranking shapes, and require in-game verification against actual players. A malformed payload is reported as an API issue, not silently treated as an unranked player.

## Build

Requires Java 25 and Gradle (the source archive does not include `gradle-wrapper.jar`).

```shell
# Minecraft 26.3 (default)
gradle clean build

# Minecraft 26.2
gradle -PtargetMinecraft=26.2 clean build
```

The same source builds separate Fabric client mod JARs for Minecraft **26.2** and **26.3**. Install only the JAR matching your game version. The build selects version-specific dependencies:

| Minecraft | Fabric API | Mod Menu |
|---|---|---|
| 26.2 | `0.161.0+26.2` | `20.0.3` |
| 26.3 | `0.165.2+26.3` | `21.0.0` |

The output is in `build/libs/tiersplus-0.9.1-pma.4+<minecraft version>.jar`. GitHub Actions builds both versions in separate jobs and uploads installable JARs as `TiersPlus-Fabric-26.2` and `TiersPlus-Fabric-26.3` artifacts.

This is a **client mod**, not a Paper plugin. GitHub Actions builds use `gradle` from the runner because the source archive does not include the Gradle wrapper JAR.

## Upstream

TiersPlus retains original classes/resources and credits the original Tiers mod by Flavio6561 / PvPTiers. See [LICENSE](LICENSE) (GPL-3.0) for redistribution and attribution obligations.

---

## Tiers,

Official tier display mod for [PvPTiers](https://pvptiers.com)

### Mod showcase:

>![NameTags](https://raw.githubusercontent.com/Flavio6561/Gallery/refs/heads/main/Tiers/NameTags.png)  
> `Switchable PvPTiers, classic and legacy icons and colors`  
> `Auto detect kit: press 'Y' to autodetect the current gamemode`

>![SearchResultScreen](https://raw.githubusercontent.com/Flavio6561/Gallery/refs/heads/main/Tiers/SearchResultScreen.gif)  
> `The profile search result screen with PvPTiers icons on different GUI scales`

> Tiers is still in beta. [Report an issue](https://github.com/Flavio6561/Tiers/issues)

### Mod features:

- **`Auto detect kit:`** press **Y** (editable) to auto-detect the gamemode you are playing to easily switch and see opponent tiers in that gamemode
- **`See nearest player stats:`** press **H** (editable) to open the closest player search result screen
- **`Search screen:`** see all tiers, peaks, regions, points, global rankings and skin with **/tiers name**
- **`Change gamemodes and their position:`** choose a gamemode for each ranking site and decide whether to display it on the left or right
- **`Cycle keybinds:`** press **U** and **I** (editable) to easily cycle between the right and left displayed gamemodes
- **`Change preset styles:`** you can change icons and colors presets in the config screen
- **`Display gamemodes:`** whether to display selected mode, adaptive highest or absolute highest

### Screen config (ModMenu or /tiers -config):

- **`Toggle Tiers`** toggles Tiers
- **`Toggle Icons`** toggles the icons next to the tiers
- **`Toggle Tab`** toggles Tiers on the tablist
- **`Toggle Chat`** toggles Tiers in chat
- **`Toggle Dynamic Separator`** decides if the separator | is the same color as the tier or gray
- **`Displayed Tier`** decides whether to display selected mode, adaptive highest or absolute highest
- **`Preview Switcher`** decides whether to preview the default profile (ItzRealMe) or your character
- **`Left and Right gamemode switcher`** switches between gamemodes of the selected provider
- **`Position Settings`** decides if the specific provider gamemodes are displayer on the right, left or neither
- **`Icon and color presets:`** you can switch between classic, PvPTiers and MCTiers styled icons

>![ConfigScreen](https://raw.githubusercontent.com/Flavio6561/Gallery/refs/heads/main/Tiers/ConfigScreen.png)  
> `The config screen on 3 GUI scale`


### Other:

> You can customize gamemodes icons and text colors, as well as choosing where and what gamemode to display; want to manually modify the icons or tiers colors? Edit and add in your pack folder the [default texture pack](https://github.com/PvPTiers/Tiers/tree/master/src/main/resources/resourcepacks)

> Settings will be saved in your config folder and updated at runtime

> The mod is client side (works on multiplayer)

### Links:
> - [GitHub page](https://github.com/Flavio6561/Tiers)
> - [Modrinth page](https://modrinth.com/mod/tiers)
> - [Changelogs](https://github.com/Flavio6561/Tiers/wiki/Version-changelogs)
> - [Report an issue](https://github.com/Flavio6561/Tiers/issues)