# Graph Report - Kalisto  (2026-12-07)

## Corpus Check
- 93 files · ~46,527 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 44 file(s) not represented in the graph (top: .xml 36, (none) 2, .properties 2)
- WARNING: 44 of 138 files seen (32%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1088 nodes · 3085 edges · 57 communities (33 shown, 24 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 66 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `70108231`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AppVersion
- env
- .parse
- Theme.kt
- PlaceholderScreen
- Equipment
- TopLevelDestination
- KalistoDao
- Kalisto
- Changelog
- .claude/CLAUDE.md
- gen_golden.mjs
- Clean
- ExchangeMapper
- CustomExoEditorContent
- SettingsContent
- AppData
- SessionsScreen.kt
- Session
- SessionsViewModel.kt
- EmojiBadge
- GroupedList.kt
- Common.kt
- ExercisePickerSheet.kt
- ExercisesScreen.kt
- InMemoryStorage
- Catalog
- EditRepositoryTest
- KalistoRepository.kt
- ExercisesViewModel.kt
- AppContainer
- EquipmentViewModel.kt
- SessionEditorViewModel.kt
- SessionEditorViewModel
- SharedTransitions.kt
- Exercise
- SessionEditorContent
- SettingsViewModel.kt
- KalistoRoot
- Architecture (`app/src/main/java/com/karelisio/kalisto/`)
- MainActivity.kt
- Kalisto — consignes pour Claude
- BackupStore
- ExoField
- NumberField

## God Nodes (most connected - your core abstractions)
1. `AppData` - 57 edges
2. `KalistoRepository` - 56 edges
3. `Session` - 50 edges
4. `Equipment` - 40 edges
5. `CustomExo` - 38 edges
6. `Exercise` - 35 edges
7. `CustomExoEditorContent()` - 33 edges
8. `ExoType` - 33 edges
9. `Clean` - 29 edges
10. `Settings` - 27 edges

## Surprising Connections (you probably didn't know these)
- `Format d'échange avec la PWA` --references--> `GoldenCleanTest`  [INFERRED]
  CLAUDE.md → app/src/test/java/com/karelisio/kalisto/exchange/GoldenCleanTest.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `AppContainer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/AppContainer.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `KalistoRepository`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/data/KalistoRepository.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `Catalog`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/domain/Catalog.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `ExoBounds`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/domain/ExoBounds.kt

## Import Cycles
- None detected.

## Communities (57 total, 24 thin omitted)

### Community 3 - "env"
Cohesion: 0.05
Nodes (39): name, runs-on, steps, timeout-minutes, concurrency, cancel-in-progress, group, APK (+31 more)

### Community 4 - ".parse"
Cohesion: 0.05
Nodes (9): ExerciseLibrary, LibraryExo, LibraryFile, CleanRulesTest, GoldenCleanTest, NativeExportRoundTripTest, PwaFixtureTest, TestSupport (+1 more)

### Community 5 - "Theme.kt"
Cohesion: 0.10
Nodes (3): ReduceMotion, rememberReduceMotion(), ContentObserver

### Community 6 - "PlaceholderScreen"
Cohesion: 0.33
Nodes (3): PlaceholderScreen(), StatsScreen(), TrackingScreen()

### Community 7 - "Equipment"
Cohesion: 0.09
Nodes (5): DataStorage, PreferencesStore, RoomDataStorage, Equipment, Settings

### Community 8 - "TopLevelDestination"
Cohesion: 0.21
Nodes (9): CustomExoEditorRoute, PlayerRoute, SessionEditorRoute, TopLevelDestination, Exercises, Sessions, Settings, Stats (+1 more)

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
Cohesion: 0.08
Nodes (6): Clean, ExchangeFormat, ImportPreview, Js, ImportException, JsonText

### Community 21 - "CustomExoEditorContent"
Cohesion: 0.12
Nodes (8): ExoBounds, AddField(), CustomExoEditorContent(), CustomExoEditorPreview(), CustomExoEditorScreen(), CustomExoEditorViewModel, CustomExoForm, CustomExoUiState

### Community 22 - "SettingsContent"
Cohesion: 0.47
Nodes (3): SettingsContent(), SettingsPreview(), SettingsScreen()

### Community 25 - "AppData"
Cohesion: 0.16
Nodes (4): KalistoRepository, Removed, AppData, CustomExo

### Community 28 - "SessionsScreen.kt"
Cohesion: 0.11
Nodes (10): CascadeItem(), CascadeTracker, rememberCascadeTracker(), sessionSharedKey(), SessionCard(), SessionsContent(), SessionsPreview(), SessionsScreen() (+2 more)

### Community 30 - "Session"
Cohesion: 0.16
Nodes (8): ExoType, REPS, TIME, Log, LogExo, Session, SessionExo, NativeDataset

### Community 31 - "SessionsViewModel.kt"
Cohesion: 0.15
Nodes (7): SessionMath, exerciseIndex(), SessionCardUi, SessionsUiState, SessionsViewModel, SessionMathTest, Expected

### Community 32 - "EmojiBadge"
Cohesion: 0.11
Nodes (9): BadgeTone, Neutral, Primary, Secondary, Tertiary, EmojiBadge(), stableIndex(), toneColors() (+1 more)

### Community 33 - "GroupedList.kt"
Cohesion: 0.11
Nodes (9): GroupPosition, groupPosition(), First, Last, Middle, Single, SettingsGroup(), SettingsRow() (+1 more)

### Community 34 - "Common.kt"
Cohesion: 0.14
Nodes (9): BackButton(), DiscardChangesDialog(), EmptyState(), NumberEntryDialog(), Pill(), ResIcon(), SectionTitle(), Stepper() (+1 more)

### Community 36 - "ExercisesScreen.kt"
Cohesion: 0.14
Nodes (7): CategoryChips(), checkIcon(), ExerciseBadges(), SearchField(), CategoryHeader(), ExerciseRow(), ExercisesContent()

### Community 37 - "InMemoryStorage"
Cohesion: 0.28
Nodes (3): InMemoryBackup, InMemoryStorage, ImportRepositoryTest

### Community 38 - "Catalog"
Cohesion: 0.18
Nodes (4): Catalog, Group, ExercisesPreview(), CatalogTest

### Community 40 - "KalistoRepository.kt"
Cohesion: 0.19
Nodes (4): ImportMerge, ImportMode, MERGE, REPLACE

### Community 41 - "ExercisesViewModel.kt"
Cohesion: 0.20
Nodes (5): ExercisesScreen(), ExerciseFilters, ExercisesUiState, ExercisesViewModel, libraryUi()

### Community 43 - "EquipmentViewModel.kt"
Cohesion: 0.24
Nodes (7): EquipmentContent(), equipmentEmoji(), EquipmentPreview(), EquipmentScreen(), EquipmentItemUi, EquipmentUiState, EquipmentViewModel

### Community 45 - "SessionEditorViewModel"
Cohesion: 0.26
Nodes (3): DraftExo, EditorUiState, SessionEditorViewModel

### Community 46 - "SharedTransitions.kt"
Cohesion: 0.23
Nodes (4): allows(), owns(), with(), sharedSessionBounds()

### Community 47 - "Exercise"
Cohesion: 0.29
Nodes (7): Exercise, toExercise(), ExerciseTipsSheet(), TipList(), TipsContent(), TipsContentPreview(), TipsContext

### Community 48 - "SessionEditorContent"
Cohesion: 0.31
Nodes (6): ExercisePickerSheet(), PickerRow(), SessionEditorContent(), SessionEditorPreview(), SessionEditorScreen(), LibraryUi

### Community 50 - "KalistoRoot"
Cohesion: 0.25
Nodes (5): isTopLevel(), KalistoRoot(), popFrom(), Provide(), slides()

### Community 53 - "Kalisto — consignes pour Claude"
Cohesion: 0.29
Nodes (6): Commandes, Format d'échange avec la PWA, graphify, Kalisto — consignes pour Claude, Standards, Versions et release

### Community 55 - "ExoField"
Cohesion: 0.40
Nodes (5): NumberEdit, ExoField, REST, SETS, VALUE

### Community 56 - "NumberField"
Cohesion: 0.50
Nodes (4): NumberField, REST, SETS, VALUE

## Knowledge Gaps
- **23 isolated node(s):** `Primary`, `Secondary`, `Tertiary`, `Neutral`, `Single` (+18 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 263 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **24 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `KalistoRepository` connect `AppData` to `.parse`, `InMemoryStorage`, `Equipment`, `KalistoRepository.kt`, `ExercisesViewModel.kt`, `AppContainer`, `EquipmentViewModel.kt`, `SessionEditorViewModel.kt`, `SessionEditorViewModel`, `EditRepositoryTest`, `SettingsViewModel.kt`, `Clean`, `Architecture (`app/src/main/java/com/karelisio/kalisto/`)`, `CustomExoEditorContent`, `BackupStore`, `Session`, `SessionsViewModel.kt`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `KalistoRepository` (e.g. with `.repo()` and `Architecture (`app/src/main/java/com/karelisio/kalisto/`)`) actually correct?**
  _`KalistoRepository` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Primary`, `Secondary`, `Tertiary` to the rest of the system?**
  _23 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `KalistoRoot.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05555555555555555 - nodes in this community are weakly interconnected._
- **Why does `Session` connect `Session` to `.parse`, `InMemoryStorage`, `Equipment`, `KalistoRepository.kt`, `KalistoDao`, `EditRepositoryTest`, `SessionEditorViewModel.kt`, `SessionEditorViewModel`, `Clean`, `ExchangeMapper`, `AppData`, `SessionsScreen.kt`, `SessionsViewModel.kt`?**
  _High betweenness centrality (0.091) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `Session` (e.g. with `.`formule - repos du dernier exercice retire, arrondi JS demi vers le haut`()` and `.`muscles - union ordonnee, exercices perso inclus, libId inconnu ignore`()`) actually correct?**
  _`Session` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Should `env` be split into smaller, more focused modules?**
  _Cohesion score 0.04756871035940803 - nodes in this community are weakly interconnected._