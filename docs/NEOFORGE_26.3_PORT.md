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

## Phases

1. [ ] Fix the 7 runtime errors, then the 13 datagen errors; `./gradlew build`.
2. [ ] Run `runData` and compare against the committed `src/generated/resources`.
3. [ ] Fix issue #4 (table inventory not saved on chunk unload).
4. [ ] In game in Copperline: client and dedicated server start; table, compressor and every
       module work; armor charges from Energized Power, Powah and RFTools Power (FE).
5. [ ] Into Copperline: `build-mrpack.ps1` only downloads from Modrinth, so it needs a way to add
       this jar and PDL 1.1.18 (shared with Item Alchemy's step 5). Pin this submodule.

## Building

Gradle 9.4 fails on JDK 27. Use JDK 25:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Microsoft\jdk-25.0.5.21-hotspot'
Set-Location C:\Users\Fredrik\PycharmProjects\copperline\mods-src\power-armor
.\gradlew.bat compileJava
```
