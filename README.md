# ValkyriaCrates

Crate, key and reward engine for the Mira Paper server suite.

MiraCrates provides deployable physical crates, configurable reward pools, Random and Choice opening modes, player previews, command/item rewards, multi-win openings, opening history, optional holograms and resource-pack-aware crate keys.

## Downloads and compatibility

| Server target | Java | Final JAR name | Download |
| --- | --- | --- | --- |
| **Paper 1.18.2** | 17 | `MiraCrates_1.18.2.jar` | [Download 1.18.2 JAR](https://github.com/FiveSOCE/Valkyria-Crates/releases/download/dev-1.18.2/MiraCrates_1.18.2.jar) |
| **Paper 1.21.11–26.3** | Java 21 baseline; Paper 26.3 requires Java 25 | `ValkyriaCrates_1.21.11-26.3.jar` | [Download modern ValkyriaCrates JAR](https://github.com/FiveSOCE/Valkyria-Crates/releases/download/valkyria-modern-1.21.11-26.3/ValkyriaCrates_1.21.11-26.3.jar) |


**Build status:** ValkyriaCrates passed the configured modern compilation jobs and its correctly named release JAR was downloaded and verified in CI. In-game testing remains outstanding.

**Installation:** Back up the plugin's data directory, remove older copies of this plugin and install only the JAR matching your server version. Never install both builds together.

[Legacy source](https://github.com/FiveSOCE/Valkyria-Crates/tree/compat/1.18.2) · [Modern source](https://github.com/FiveSOCE/Valkyria-Crates) · [All releases](https://github.com/FiveSOCE/Valkyria-Crates/releases)

## Required and optional dependencies

- **Required:** Paper matching the selected build, a compatible Java runtime, and the matching **MiraCore** version.
- **Optional:** MiraSpawners for native spawner rewards, DecentHolograms for floating crate labels, PlaceholderAPI, MiraNPC and MiraCosmetics.
- **Hologram integration:** Modern MiraCrates uses the DecentHolograms 2.10.2 API to create temporary per-crate floating-name holograms and remove them on crate removal, reload and shutdown. DecentHolograms remains optional: crates work without it, but floating labels require it enabled. Previous vanilla TextDisplay labels are cleaned up automatically. This functionality still requires in-game verification.
- **Standalone status:** The project still declares a hard MiraCore dependency. A separately packaged JAR is not automatically dependency-free; removing MiraCore is a separate task.
- When installing on 1.18.2, use `MiraCore_1.18.2.jar`. For native spawner rewards, use `MiraSpawners_1.18.2.jar`.

## Commands and permissions

| Command | Permission | Purpose |
| --- | --- | --- |
| `/miracrates` (aliases `/mcrates`, `/mcrate`) | `miracrates.admin` | Manage crates, create, convert, change, remove, diagnostics |
| `/mcrateskey <player> <key> [amount]` | `miracrates.admin` | Give a player crate keys |
| `/mkeygive`, `/mcratekey` | `miracrates.admin` | Key command aliases |

| Permission | Default | Effect |
| --- | --- | --- |
| `miracrates.admin` | OP | Admin crate and key tools |
| `miracrates.use` | Everyone | Open crates with valid keys |
| `miracrates.preview` | Everyone | Preview crates with left-click |

## DecentHolograms integration (modern build)

- Set `holograms.enabled: true` to display a crate's configured display name above placed crates.
- Adjust `holograms.height` to change the label's vertical offset (default `1.65`).
- Holograms are temporary and recreated from saved crate locations on server start or `/mcrates reload`; no permanent DecentHolograms files are needed.
- Crate placement, rename/update, removal, plugin shutdown and configuration reload synchronize the associated label.
- The old warning about the missing `Holograms` plugin is replaced with a DecentHolograms availability check.
- Running without DecentHolograms does not prevent crates from functioning.

## Core Features

- physical protected shulker-based crates
- physical and virtual key support
- crate-specific companion keys
- item rewards preserving full ItemStack metadata
- console command rewards with player-facing names
- Common, Rare, Legendary and Mythic rarity presentation
- CS2-style horizontal opening reel
- 1-5 sequential wins per opening
- Random and Choice opening modes
- unlimited practical reward-pool size through pagination
- player reward preview GUI
- optional holograms
- opening history and persisted player data
- admin create/manage/key GUI

## Reward Pools

Random crates use explicit reward chances. Item and command rewards can coexist in the same pool. The editor requires Random-mode chances to total exactly 100.00% before the crate can be saved.

Reward pools are no longer capped at 18 entries. The admin editor paginates 18 rewards at a time, while preview/opening logic continues to use the entire configured pool.

Choice crates ignore percentage chances and let the player select unique eligible rewards. `Wins Per Open` controls how many choices may be made, from 1 through 5.

## Opening Modes

### Random

- consumes a valid key
- pre-rolls the winning reward
- animates a CS2-style horizontal reel
- supports 1-5 sequential reward rolls
- each roll is delivered independently
- reward rarity controls presentation, not probability

### Choice

- configured per crate
- presents eligible rewards directly to the player
- supports 1-5 unique selections
- selections persist across reward pages
- key is consumed only when the player confirms the choices
- reward percentages are hidden/ignored

## Large Reward Pools — v0.3.19

The old 18-reward admin limit has been removed.

- crate editing uses paginated 18-reward pages
- Choice mode supports paginated 45-reward selection pages
- Random, multi-win and preview flows use the full pool
- existing crate definitions remain compatible

## Crate Definition Management — v0.3.20

The Manage GUI now supports safe crate-definition deletion.

- press the configured drop/Q action on a crate in Manage to enter the delete confirmation flow
- deployed copies must be removed first so saved physical crate locations are not orphaned
- unused auto-generated companion-key data is removed with the crate definition

Renaming an existing crate now also refreshes the name/lore of its auto-generated companion key. Custom/shared keys are not renamed accidentally.

## Key Distribution

Recent key tooling includes:

```text
/mcrates keyall <key>
/mcrateskey <player> <key> [amount]
```

Aliases for the direct grant command include `/mkeygive` and `/mcratekey`.

Physical crate keys can use the permanent resource-pack model key:

```text
mira:crate_key
```

## Commands

The administration surface requires `miracrates.admin` unless otherwise noted.

| Command | Purpose |
| --- | --- |
| `/mcrates` | Opens the admin GUI. |
| `/mcrates create` | Starts/opens crate creation. |
| `/mcrates givecrate <crate>` | Gives a deployable crate item. |
| `/mcrates keyall <key>` | Gives one key to every online player. |
| `/mcrateskey <player> <key> [amount]` | Console-safe targeted key grant. |
| `/mcrate change <crate>` | Converts the deployed crate being targeted to another definition. |
| `/mcrates remove` | Removes the targeted deployed crate. |
| `/mcrates info` | Shows runtime/configuration information. |
| `/mcrates test` | Runs diagnostics/self-tests. |
| `/mcrates reload` | Reloads configuration and reconciles supported runtime state. |

Player interaction is GUI/block driven:

- left-click deployed crate: preview rewards (`miracrates.preview`)
- right-click with valid key: open crate (`miracrates.use`)
- crouch + right-click: quick-open path where applicable

## Project Valkyria migration

The modern plugin identity is **ValkyriaCrates**, with `provides: [MiraCrates]` for dependent plugins not yet migrated. Its new Java entrypoint lives under `com.valkyria` while original `com.mira` API classes remain available as a compatibility bridge.

- Missing files are copied from `plugins/MiraCrates/` to `plugins/ValkyriaCrates/` on first startup; existing destination files are never overwritten and the legacy folder is kept for rollback.
- Old permission and command aliases remain available during migration. Server item metadata and external plugin integrations require staging verification before production deployment.
- Modern release JAR: `ValkyriaCrates_1.21.11-26.3.jar`. The CI workflow replaces this README's modern download row with a direct asset link only after independently downloading and verifying the published JAR.
- The original Paper 1.18.2 JAR is a separate legacy build, **not** an internally rebranded Valkyria plugin. Do not run both versions together.

## Permissions

| Permission | Default | Purpose |
| --- | --- | --- |
| `miracrates.admin` | OP | Administration, editing, grants and diagnostics. |
| `miracrates.use` | Everyone | Opens deployed crates with valid keys. |
| `miracrates.preview` | Everyone | Previews deployed crate rewards. |

## Persistence

MiraCrates stores crate definitions, keys, deployed locations, player state and opening history under:

```text
plugins/MiraCrates/
```

Hologram reconciliation removes stale MiraCrates-owned labels and rebuilds them only for valid saved crate blocks.
