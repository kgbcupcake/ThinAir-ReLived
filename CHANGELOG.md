# Changelog

All notable changes to this **NeoForge 1.21.1 port** of [Thin Air](https://modrinth.com/mod/thin-air) are documented here.

This fork is maintained separately from [fuzs's original mod](https://github.com/Fuzss/thinair) (last release: Minecraft 1.20.4). For history prior to the port, see the [original Modrinth versions page](https://modrinth.com/mod/thin-air/versions).

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.12] - Unreleased

### Fixed

- Sealed Create Deep Seas compartments with a working oxygen diffuser had orange air instead of green. The diffuser check looked up chunks with world coordinates where the submarine's plot expects local ones, so it never found the diffuser ([#18](https://github.com/kgbcupcake/ThinAir-ReLived/issues/18))

## [1.11] - 2026-11-28

### Fixed

- Severe server lag (TPS dropping to around 10) in areas with frequent block changes, most noticeable with Create Deep Seas installed. Every block change made the Safety Lantern refresh read every block in the chunk; it now only looks inside chunk sections that actually contain a Safety Lantern. The scan for air-provider blocks when a chunk loads skips empty sections the same way
- Lighting a nether portal recorded every portal block at the position of the last one, so its green air bubble was centred on one corner of the portal instead of extending from each block. Each block is now tracked at its own position

### Changed

- Checking the air quality around an entity no longer copies each nearby chunk's list of air providers on every check, reducing the per-tick cost of breathing entities

## [1.10] - 2026-11-24

### Fixed

- The air bubble meter flickering whenever you were in anything other than green air. The client always predicted vanilla breathing (a free refill every tick) for its own player and was then corrected by each server update; it now applies the same air quality rules as the server
- Drowned attacks no longer remove air from targets with Water Breathing or Conduit Power. The lost air could not refill underwater while the effect was active, so repeated hits emptied the meter and caused drowning damage despite the effect
- After respawning, the client could keep using the air quality from before death until the air around the player changed

## [1.0.9] - 2026-11-16

### Fixed

- The orange Safety Lantern's item icon (inventory and in hand) still used the old texture in 1.0.8; only the placed block had been updated. It now uses Hudzy's orange texture as well

### Credits

- Thanks to **Hudzy** for the orange Safety Lantern block and item textures, and for reporting the air-provider bug fixed in 1.0.8 and testing the fix

## [1.0.8] - 2026-11-16

### Changed

- New orange Safety Lantern block texture, made by Hudzy

### Fixed

- Air-provider blocks (including blocks added to the `*_air_providers` tags) having no effect in areas where Safety Lanterns had been placed on 1.0.7 or earlier. Those versions saved every Safety Lantern as an air provider of whatever colour it was showing, so a green lantern in the Overworld projected green air that beat every other provider nearby. Lanterns are no longer providers, but the saved entries were never removed; they are now cleaned up when a chunk loads and whenever the block at that position changes
- Air-bubble chunk scanning and Safety Lantern refreshes were tracked by chunk position only, so chunks at the same coordinates in different dimensions could be mixed up (a scan or lantern refresh queued for one dimension being consumed by another). They are now tracked per dimension

### Removed

- The Curios "back" slot and the ability to wear Create backtanks in it. It let players wear a second, invisible backtank on top of the normal chest-slot one, and backtanks already have their own armor slot. The 1.0.7 release removed the code that registered the slot, but the slot was still added by the mod's Curios data files; those are now removed too ([#15](https://github.com/kgbcupcake/ThinAir-ReLived/issues/15))

## [1.0.7] - 2026-10-29

### Fixed

- Crash that kicked players from the world with `Failed encoding custom payload thinair:chunk_air_quality` (`ConcurrentModificationException`). The chunk air-quality packet sent when a chunk loads held a live reference to the chunk's air-bubble map, which could change while the network thread was still encoding it; the packet now sends a snapshot ([#16](https://github.com/kgbcupcake/ThinAir-ReLived/issues/16))
- The respirator can no longer be enchanted with Respiration. The enchantment had no effect when the respirator was worn in the Curios head slot ([#15](https://github.com/kgbcupcake/ThinAir-ReLived/issues/15))

- Respirator air no longer gets stuck at the level it was when you put the respirator back on: it now actively refills the bubble meter while worn in non-RED air, spending durability in proportion to the bubbles actually restored rather than on a flat timer. Previously the respirator only paused air loss, so bubbles lost underwater (where the respirator doesn't help) could never climb back up while still below the orange/yellow air threshold, producing a discontinuity where air appeared to "reset" on every re-submerge ([#11](https://github.com/kgbcupcake/ThinAir-ReLived/issues/11))
- Create backtanks once again protect without requiring the Diving Helmet to be worn, and work in RED (underwater) air as intended, reverting the `DivingHelmetItem.isWornBy` requirement added for [#3](https://github.com/kgbcupcake/ThinAir-ReLived/issues/3): that requirement didn't stop the backtank on/off toggle exploit (equip for an instant, drain fractions of a second of tank air, remove) since the exploit relies on the equipped-this-tick check itself, not on which item grants it. Going back to the simpler backtank-only check is less convenient to game but no more exploitable, per [#11](https://github.com/kgbcupcake/ThinAir-ReLived/issues/11#issuecomment-6157189059)

## [1.0.6] - 2026-09-27

### Added

- Per-biome air-quality profiles with height thresholds; biome profiles override dimension profiles.
- Optional `affectAllMobs` setting to apply air-quality effects to all non-player living entities.
- Optional Sable compatibility for air-provider blocks on moving sub-levels.
- Optional Create: Deep Seas compatibility: sealed compartments with an active oxygen supply are breathable, while compartments without one use the new orange depleted-air quality.
- Orange air support, including its Safety Lantern appearance, HUD label, and configurable provider radius.

### Changed

- Added Sable, Sable Companion, and Create: Deep Seas as optional compatibility dependencies.

### Known limitations

- Sable and Create: Deep Seas runtime behavior has not yet been verified in a gameplay session.

## [1.0.4] - 2026-07-11

### Added

- Optional **[Create](https://modrinth.com/mod/create)** integration: backtanks provide breathable air in yellow and red air when worn via Create's own chest-armor slot, or via the Curios back slot (`BacktankUtil`)
- `back` Curios slot granted to the player entity so Create backtanks have somewhere to go

### Fixed

- Curios tag datapack paths were incorrectly changed to `curios/tags/items/` (plural), which silently broke the `curios:head`/`curios:belt`/`curios:back` tags and stopped the Respirator, Safety Lantern, and Create backtanks from being recognized as valid curios; item tags in 1.21.1 use the singular `curios/tags/item/` (matching this mod's own `data/thinair/tags/item/`), so the folder has been reverted
- Player entity was never granted the `back` slot, so Create backtanks had no valid Curios slot to equip into even once the tag was fixed
- `green_air_providers`/`red_air_providers` block tags were missing nether/end portals and lava/fire, so they no longer acted as breathable/hazardous air sources like in the original mod; restored to match upstream 1.20.4 (`minecraft:end_portal`, `minecraft:nether_portal`, `minecraft:end_gateway` for green; `minecraft:lava`, `minecraft:fire` for red) ([#2](https://github.com/kgbcupcake/ThinAir-ReLived/issues/2))
- Create backtanks were granting red/yellow air protection just by being carried, with no Diving Helmet required; now requires `DivingHelmetItem.isWornBy(entity)` before consuming backtank air, matching Create's own behavior ([#3](https://github.com/kgbcupcake/ThinAir-ReLived/issues/3))
- Create backtank air could drain twice as fast as intended: this mod's and Create's own `LivingBreatheEvent` listeners both independently drained the same backtank on the same tick when Create's listener happened to run first; ThinAir's listener now runs at `HIGH` priority so it always resolves breathability before Create's listener checks it, guaranteeing a single drain ([#5](https://github.com/kgbcupcake/ThinAir-ReLived/issues/5))

### Changed

- Create listed as an optional dependency in `neoforge.mods.toml`

### Known limitations

- **Create backtanks worn only in the Curios back slot won't render on the player model** — breathable air works correctly either way (`CreateCuriosCompat` feeds the Curios back slot into the same `BacktankUtil` supplier list Create's own Diving Helmet logic reads from), but Create's `BacktankArmorLayer` renderer and `BacktankItem.getWornBy` check the vanilla chest-armor slot specifically, so a Curios-only backtank is functional but invisible; wear it in Create's chest slot instead for the visual

## [1.0.3] - 2026-06-14

### Changed

- Mod display name rebranded to **ThinAir-ReLived**
- Modrinth listing updated to [thinair-relived](https://modrinth.com/mod/thinair-relived)
- Project home moved to [kgbcupcake/ThinAir-ReLived](https://github.com/kgbcupcake/ThinAir-ReLived)
- `.gitignore` replaced with a NeoForge-focused ruleset; Gradle cache, IDE folders, and `build/` output are no longer tracked in git

## [1.0.2] - 2026-06-14

### Added

- `fuzs.thinair` package `SafetyLanternBlock` class for upstream mixin / compatibility paths

### Changed

- Author metadata and Modrinth `displayURL` in mod metadata

## [1.0.1] - 2026-06-08

### Added

- In-game config screen (Cloth Config) for server settings from the Mods menu
- Config load/reload binding so `thinair-server.toml` settings apply correctly on world startup and reload
- **Safety Lantern belt slot** via Curios (optional alternative to carrying in inventory)
- Curios belt lantern renderer on the player model (front-mounted, with armor offset)
- Server-authoritative **player air quality sync** (`ClientboundPlayerAirQualityPacket`) for held/belt lantern display in multiplayer
- Client-side `ClientPlayerAirQualityCache` and `LanternDisplayResolver` so item model properties read cached state instead of sampling air quality every render frame
- Reactive placed-lantern updates in `AirBubbleTracker` (dirty-chunk drain when air bubbles change; no scheduled block ticks)
- `minecraft:tags/block/wall_post_override` entry for signal torch (vanilla-compatible wall placement)
- `minecraft:tags/block/mineable/pickaxe` entry for safety lantern (correct break speed and drops)
- Cutout render layers for signal torch, wall signal torch, and safety lantern blocks
- Curios player entity slot assignment (`head` + `belt`) and explicit head/belt slot type registration via InterModComms
- Modrinth `displayURL` in `neoforge.mods.toml`

### Changed

- Advancement trigger updates for Minecraft 1.21.1 datapack format
- **Respirator advancement** now requires breathing yellow air and equipping the respirator in the Curios head slot (not just receiving the item)
- **Safety Lantern advancement** requires breathing yellow/red air while holding a lantern
- `air_quality_sensitive` entity tag restored to upstream parity (players, villagers, wandering traders, and illagers)
- `yellow_air_providers` block tag emptied to match upstream (torches/campfires/lanterns no longer create yellow air bubbles)
- `heavy_breathing_equipment` item tag emptied to match upstream (respirator protects in yellow air only, not red)
- Air bladder refill logic runs server-side only (fixes hold-to-refill in thin air)
- Reinforced Air Bladder crafting copies durability from the ingredient air bladder
- Chunk air-bubble scanning conditions corrected (removed debug `false ||` / `true ||` overrides)

### Fixed

- Safety Lantern could not be mined with a pickaxe or would not drop as an item when broken
- Curios GUI did not appear when Thin Air was the only mod registering Curios slots
- Held and belt Safety Lantern colors did not update with ambient air quality
- Placed Safety Lantern block colors could stay stale after nearby air-provider blocks changed
- Signal torch wall placement could behave differently from vanilla torches
- Possible transparency/rendering glitches on torches and lanterns without cutout render layers
- Race condition in `AirBubbleTracker` dirty-chunk processing under concurrent access

### Removed

- Accidental `repomix-output.xml` from the source tree

### Known limitations

- Full parity testing in generated structures (loot injections, worldgen-placed air providers) is ongoing
- Multiplayer edge cases (remote players, chunk unload/reload) have not been exhaustively verified
- Report bugs for **this port only** in [this repository's issue tracker](https://github.com/kgbcupcake/ThinAir-ReLived/issues)

## [1.0.0] - 2026-06-08

First release of the NeoForge 1.21.1 port by [Marie (kgbcupcake)](https://github.com/kgbcupcake).

### Added

- **NeoForge 1.21.1 port** of Thin Air, updated from the upstream 1.20.4 codebase and data
- **Air quality system**: green, yellow, red, and blue air by dimension and height, with breathing equipment interactions
- **Safety Lantern**: shows nearby air quality by color; dyeable and color can be scraped off with an axe
- **Signal Torch** and **Wall Signal Torch**: right-click to emit particles (toggleable via config)
- **Respirator**: protects against choking air; uses the Curios head slot when [Curios](https://modrinth.com/mod/curios) is installed
- **Air Bladder** and **Reinforced Air Bladder**: portable air refill items
- **Bottle of Soulfire**: emergency air restore in the Nether
- **Reinforced Air Bladder crafting**: shapeless netherite + air bladder recipe with durability copied from the ingredient bladder
- **Drowned behavior**: drowned can drain player air when attacking (configurable)
- **Chunk air-quality sync**: client receives air quality updates per chunk for air-provider bubbles
- **Air provider bubbles**: configurable radius for green, yellow, red, and blue air sources
- **Advancements**: air bladder, blue air, disco lantern, respirator, safety lantern, signal torch, soulfire bottle, water breathing
- **Recipes**: all core crafting recipes ported to 1.21.1 `recipe/` datapack layout
- **Loot injections**: safety lanterns in dungeon, mineshaft, and stronghold chests; soulfire bottles in buried treasure, shipwreck, and ruin chests
- **Server config**: `thinair-server.toml` under each world's `serverconfig/` folder
- **Localization**: English, Russian, and Chinese lang files
- **Optional Curios integration**: respirator head slot and client rendering when Curios is present

### Changed

- Datapack paths updated for Minecraft 1.21.1 (`recipe/`, `advancement/`, `loot_table/`, and related renames)
- NeoForge-only loader (no dual Forge/NeoForge build)
- Package namespace `dev.maire.thinair` for the port

### Removed

- Bundled compatibility layers for Create and other mods (compatibility remains optional and separate, matching port goals)

[1.11]: https://github.com/kgbcupcake/ThinAir-ReLived/compare/v1.10...v1.11
[1.10]: https://github.com/kgbcupcake/ThinAir-ReLived/compare/v1.0.7...v1.10
[1.0.7]: https://github.com/kgbcupcake/ThinAir-ReLived/compare/v1.0.6...v1.0.7
[1.0.6]: https://github.com/kgbcupcake/ThinAir-ReLived/compare/v1.0.4...v1.0.6
[1.0.4]: https://github.com/kgbcupcake/ThinAir-ReLived/compare/v1.0.3...v1.0.4
[1.0.3]: https://github.com/kgbcupcake/ThinAir-ReLived/compare/v1.0.2...v1.0.3
[1.0.2]: https://github.com/kgbcupcake/ThinAir-ReLived/compare/v1.0.1...v1.0.2
[1.0.1]: https://github.com/kgbcupcake/ThinAir-ReLived/compare/v1.0.0...v1.0.1
[1.0.0]: https://github.com/kgbcupcake/ThinAir-ReLived/releases/tag/v1.0.0
