# Graph Report - Kalisto  (2026-12-07)

## Corpus Check
- 26 files · ~5,243 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 30 file(s) not represented in the graph (top: .xml 22, (none) 2, .properties 2)
- WARNING: 30 of 56 files seen (54%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 217 nodes · 295 edges · 18 communities (8 shown, 10 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 6 edges (avg confidence: 0.9)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f5a87e57`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AppVersion
- android.yml
- env
- Theme.kt
- PlaceholderScreen
- ReduceMotion.kt
- TopLevelDestination
- Kalisto — consignes pour Claude
- Kalisto
- Changelog
- .claude/CLAUDE.md

## God Nodes (most connected - your core abstractions)
1. `AppVersion` - 17 edges
2. `PlaceholderScreen()` - 12 edges
3. `env` - 9 edges
4. `KalistoRoot()` - 9 edges
5. `TopLevelDestination` - 9 edges
6. `steps` - 8 edges
7. `with` - 7 edges
8. `SettingsScreen()` - 7 edges
9. `Kalisto — consignes pour Claude` - 7 edges
10. `AppContainer` - 6 edges

## Surprising Connections (you probably didn't know these)
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `AppContainer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/AppContainer.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `KalistoApp`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/KalistoApp.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `AppVersion`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/update/AppVersion.kt
- `KalistoTheme()` --calls--> `rememberReduceMotion()`  [INFERRED]
  app/src/main/java/com/karelisio/kalisto/ui/theme/Theme.kt → app/src/main/java/com/karelisio/kalisto/ui/theme/ReduceMotion.kt
- `KalistoRoot()` --references--> `AppVersion`  [EXTRACTED]
  app/src/main/java/com/karelisio/kalisto/ui/KalistoRoot.kt → app/src/main/java/com/karelisio/kalisto/update/AppVersion.kt

## Import Cycles
- None detected.

## Communities (18 total, 10 thin omitted)

### Community 1 - "AppVersion"
Cohesion: 0.14
Nodes (5): AppContainer, KalistoApp, AppVersion, AppVersionTest, Architecture (`app/src/main/java/com/karelisio/kalisto/`)

### Community 3 - "android.yml"
Cohesion: 0.10
Nodes (17): name, runs-on, timeout-minutes, concurrency, cancel-in-progress, group, jobs, build (+9 more)

### Community 4 - "env"
Cohesion: 0.09
Nodes (22): steps, APK, GH_TOKEN, KEY_ALIAS, KEY_PASSWORD, KEYSTORE_BASE64, KEYSTORE_PASSWORD, TAG (+14 more)

### Community 6 - "PlaceholderScreen"
Cohesion: 0.17
Nodes (6): PlaceholderScreen(), KalistoRoot(), SessionsScreen(), SettingsScreen(), StatsScreen(), TrackingScreen()

### Community 7 - "ReduceMotion.kt"
Cohesion: 0.16
Nodes (3): ReduceMotion, rememberReduceMotion(), ContentObserver

### Community 8 - "TopLevelDestination"
Cohesion: 0.27
Nodes (5): TopLevelDestination, Sessions, Settings, Stats, Tracking

### Community 9 - "Kalisto — consignes pour Claude"
Cohesion: 0.29
Nodes (6): Commandes, Format d'échange avec la PWA, graphify, Kalisto — consignes pour Claude, Standards, Versions et release

### Community 10 - "Kalisto"
Cohesion: 0.40
Nodes (4): Choix d'implémentation, Installation (proches), Kalisto, Étapes manuelles

## Knowledge Gaps
- **4 isolated node(s):** `Sessions`, `Tracking`, `Stats`, `Settings`
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 121 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **10 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppVersion` connect `AppVersion` to `PlaceholderScreen.kt`, `KalistoRoot.kt`, `PlaceholderScreen`?**
  _High betweenness centrality (0.169) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `AppVersion` (e.g. with `.`accepte le prefixe v, un suffixe et des espaces`()` and `.`lit une version simple et la formate`()`) actually correct?**
  _`AppVersion` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Sessions`, `Tracking`, `Stats` to the rest of the system?**
  _4 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `PlaceholderScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07586206896551724 - nodes in this community are weakly interconnected._
- **Why does `KalistoRoot()` connect `PlaceholderScreen` to `AppVersion`, `KalistoRoot.kt`, `Theme.kt`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Should `AppVersion` be split into smaller, more focused modules?**
  _Cohesion score 0.14130434782608695 - nodes in this community are weakly interconnected._
- **Why does `KalistoTheme()` connect `Theme.kt` to `ReduceMotion.kt`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._