# Power Armor on NeoForge 26.3: port plan

Goal: build Power Armor: Renostalgized for **NeoForge 26.3** for the Copperline modpack, as the
pack's powered armor (the role IC2's nano and quantum suits played in Tekkit Classic).

Upstream: [Thepigcat76/Power-Armor](https://github.com/Thepigcat76/Power-Armor), MIT,
last commit 2026-04-06 (26.1.1, version 1.0.7).

| Branch | Base | Contents |
|---|---|---|
| `master` | upstream `master` (`c820cbe`) | Unchanged |
| `neoforge-26.3` | `master` | This port |

## Checks done (2026-12-16)

- **License.** The mod is MIT. Its required library, Porting Dead Libs (PDL), uses the
  "Common Sense License": redistributing a copy of PDL changed by less than about 50% is not
  allowed while PDL is in development, and credit is always required. We use PDL unchanged from
  JitPack, so this does not bind us. If PDL needs a 26.3 fix, it goes upstream as a PR, not into
  a published fork.
- **Other forks.** None. No outside fixes to collect.
- **Branches.** `1.21.1` has no commits that `master` lacks.
- **Upstream issues.**
  - #4 (closed): items in the Armor Modification Table vanish when its chunk unloads. The author
    says it is "fixed in dev", but no fix is pushed. **We must fix this ourselves.**
  - #2 (open): jetpack request, hover instead of slow fall. Feature request.
  - #5 (open): Solar module should charge every armor piece, not only the helmet. Feature request.
  - #1 (closed): dedicated server crash on 1.21.1, fixed upstream. Recheck on 26.3.
- **PDL on 26.3.** PDL 1.1.18 (2026-10-19) targets 26.2 with range `[26.2,)`, and is on JitPack.
  Modrinth's newest PDL is 1.1.16 for 26.1, so the pack build must take PDL from elsewhere too.
- **Size.** 84 Java files, about 4,850 lines. 28 files use PDL.

## Trial compile against 26.3

Versions: Minecraft 26.3, NeoForge 26.3.0.119 (what Copperline runs), ModDevGradle 2.0.150,
JEI 31.25.0.136, PDL 1.1.18, Java 25.

`./gradlew compileJava`: **20 errors in 8 files.** javac can stop before later phases, so more
may surface once these are fixed.

| Errors | Where | Cause | Blocks the jar? |
|---|---|---|---|
| 13 | `datagen/` (`EMTagsProvider`, `PARecipeProvider`, `EMBlockLootTableProvider`, `EMDataGatherer`) | Vanilla datagen API changes: `TagAppender` takes one type argument, `RecipeProvider` constructor and `Runner`, loot sub-provider context, `getLookupProvider` | No: generated data is committed in `src/generated/resources`. Fix so data can be regenerated. |
| 5 | `client/PAKeybinds` | `org.lwjgl.glfw` no longer on the compile classpath; `InputConstants.Type` changed | Yes |
| 1 | `events/ClientEvents:91` | `Player.swingingArm` renamed or removed | Yes |
| 1 | `PowerArmor:57` | `PDLConfigHelper.registerConfig` / `ModConfig.Type` changed between PDL 1.1.14 and 1.1.18 or in NeoForge | Yes |

Estimate: half a day to compile, then in-game testing.

## Status (2026-12-16)

The trial compile section above is the starting point. Since then:

- [x] All 20 errors fixed. 26.3 moved recipe and loot generation to
      `GatherDataRegistryEntriesEvent`, so `PARecipeProvider` and the loot provider register there.
- [x] `runData` works. **Correction:** upstream never committed the generated data (only four
      cache files are tracked), so `runData` is required. Its output is committed here in its own
      commit; drop that commit if upstream does not want it.
- [x] Issue #4 fixed: the Armor Modification Table now saves its item and marks itself changed.
      Checked on a dev server: an item set in the table survives a restart.
- [x] A dedicated dev server starts with this mod and our Porting Dead Libs build, with no errors.
- [ ] In game with a client, in Copperline: screens, keys, rendering, every module, compressor,
      charging from Energized Power, Powah and RFTools Power.
- [ ] Into Copperline: `build-mrpack.ps1` only downloads from Modrinth, so it needs a way to add
      this jar and the local Porting Dead Libs jar. Pin the submodules.

Behavior changes to know about:

- Laser Attack now defaults to the left mouse button. Upstream registered it as a keyboard key with
  a mouse button number, which did not bind to the mouse.
- The config type `COMMON` no longer exists; the config is now `LOCAL` (`power_armor-local.toml`).

## Building

Gradle 9.4 fails on JDK 27. Use JDK 25:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Microsoft\jdk-25.0.5.21-hotspot'
Set-Location C:\Users\Fredrik\PycharmProjects\copperline\mods-src\power-armor
.\gradlew.bat build -I ..\..\tools\local-pdl.init.gradle
```

The init script (in the Copperline repo) swaps JitPack's Porting Dead Libs for our 26.3 build.
Publish that first, from `mods-src/porting-dead-libs`:

```powershell
.\gradlew.bat publishToMavenLocal -Pmod_version=1.1.18-26.3-local
```
