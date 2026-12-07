# Graph Report - Kalisto  (2026-12-07)

## Corpus Check
- 64 files · ~31,738 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 30 file(s) not represented in the graph (top: .xml 22, (none) 2, .properties 2)
- WARNING: 30 of 95 files seen (32%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 647 nodes · 1495 edges · 28 communities (12 shown, 16 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 38 edges (avg confidence: 0.83)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `4188e9f4`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AppVersion
- env
- .parse
- Theme.kt
- PlaceholderScreen
- AppData
- TopLevelDestination
- KalistoDao
- Kalisto
- Changelog
- .claude/CLAUDE.md
- gen_golden.mjs
- Clean
- ExchangeMapper
- ExchangeFormat.kt
- SettingsScreen.kt

## God Nodes (most connected - your core abstractions)
1. `AppData` - 41 edges
2. `Clean` - 29 edges
3. `KalistoRepository` - 27 edges
4. `Session` - 25 edges
5. `Settings` - 25 edges
6. `ExchangeMapper` - 24 edges
7. `Equipment` - 23 edges
8. `Log` - 23 edges
9. `CustomExo` - 22 edges
10. `KalistoDao` - 22 edges

## Surprising Connections (you probably didn't know these)
- `Format d'échange avec la PWA` --references--> `GoldenCleanTest`  [INFERRED]
  CLAUDE.md → app/src/test/java/com/karelisio/kalisto/exchange/GoldenCleanTest.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `Clean`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/exchange/Clean.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `ExchangeFormat`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/exchange/ExchangeFormat.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `KalistoRepository`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/data/KalistoRepository.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `ImportMerge`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/exchange/ImportMerge.kt

## Import Cycles
- None detected.

## Communities (28 total, 16 thin omitted)

### Community 1 - "AppVersion"
Cohesion: 0.06
Nodes (13): AppContainer, BackupStore, FileBackupStore, KalistoApp, AppVersion, AppVersionTest, Architecture (`app/src/main/java/com/karelisio/kalisto/`), Commandes (+5 more)

### Community 3 - "env"
Cohesion: 0.05
Nodes (39): name, runs-on, steps, timeout-minutes, concurrency, cancel-in-progress, group, APK (+31 more)

### Community 4 - ".parse"
Cohesion: 0.06
Nodes (9): ExerciseLibrary, LibraryExo, LibraryFile, CleanRulesTest, GoldenCleanTest, NativeExportRoundTripTest, PwaFixtureTest, TestSupport (+1 more)

### Community 5 - "Theme.kt"
Cohesion: 0.07
Nodes (5): MainActivity, ReduceMotion, rememberReduceMotion(), ContentObserver, KalistoTheme()

### Community 6 - "PlaceholderScreen"
Cohesion: 0.21
Nodes (5): PlaceholderScreen(), KalistoRoot(), SessionsScreen(), StatsScreen(), TrackingScreen()

### Community 7 - "AppData"
Cohesion: 0.05
Nodes (23): DataStorage, KalistoRepository, PreferencesStore, RoomDataStorage, AppData, CustomExo, Equipment, ExoType (+15 more)

### Community 8 - "TopLevelDestination"
Cohesion: 0.31
Nodes (5): TopLevelDestination, Sessions, Settings, Stats, Tracking

### Community 9 - "KalistoDao"
Cohesion: 0.08
Nodes (11): CustomExoEntity, LogEntity, LogExoEntity, LogWithExos, SessionEntity, SessionExoEntity, SessionWithExos, EntityMapper (+3 more)

### Community 10 - "Kalisto"
Cohesion: 0.40
Nodes (4): Choix d'implémentation, Installation (proches), Kalisto, Étapes manuelles

### Community 18 - "gen_golden.mjs"
Cohesion: 0.06
Nodes (36): block, ids, lib, out, target, cases, cleanCases, code (+28 more)

### Community 19 - "Clean"
Cohesion: 0.16
Nodes (3): Clean, Js, JsonText

### Community 21 - "ExchangeFormat.kt"
Cohesion: 0.14
Nodes (3): ExchangeFormat, ImportPreview, ImportException

## Knowledge Gaps
- **8 isolated node(s):** `REPS`, `TIME`, `MERGE`, `REPLACE`, `Sessions` (+3 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 198 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **16 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppVersion` connect `AppVersion` to `KalistoRoot.kt`, `PlaceholderScreen`, `SettingsScreen.kt`?**
  _High betweenness centrality (0.173) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `Clean` (e.g. with `.`uid au format de la PWA`()` and `.clean()`) actually correct?**
  _`Clean` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `REPS`, `TIME`, `MERGE` to the rest of the system?**
  _8 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `PlaceholderScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08695652173913043 - nodes in this community are weakly interconnected._
- **Why does `AppContainer` connect `AppVersion` to `KalistoDao`, `.parse`, `AppData`?**
  _High betweenness centrality (0.126) - this node is a cross-community bridge._
- **Should `AppVersion` be split into smaller, more focused modules?**
  _Cohesion score 0.06105457909343201 - nodes in this community are weakly interconnected._
- **Why does `KalistoRepository` connect `AppData` to `AppVersion`, `Clean`, `.parse`, `ExchangeFormat.kt`?**
  _High betweenness centrality (0.115) - this node is a cross-community bridge._