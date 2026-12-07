# Graph Report - Kalisto  (2026-12-07)

## Corpus Check
- 114 files · ~75,672 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 49 file(s) not represented in the graph (top: .xml 41, (none) 2, .properties 2)
- WARNING: 49 of 164 files seen (30%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1496 nodes · 4450 edges · 70 communities (36 shown, 34 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 117 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `528a215a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PlayerEvent
- AppVersion
- env
- Session
- PlayerFeedback
- PlaceholderScreen
- ReviewAnswer
- TopLevelDestination
- KalistoDao
- Kalisto
- PlayerVisuals.kt
- Changelog
- .claude/CLAUDE.md
- gen_golden.mjs
- Clean
- Equipment
- CustomExoEditorContent
- PlayerViewModel
- PlayerService.kt
- AppData
- SessionsScreen.kt
- LogHistory.kt
- SessionsViewModel.kt
- ExercisePickerSheet.kt
- TrackingScreen.kt
- PlayerScreen.kt
- JsonArray
- ExercisesScreen.kt
- InMemoryStorage
- Catalog
- EditRepositoryTest
- KalistoRepository.kt
- ExercisesViewModel.kt
- AppContainer
- EquipmentViewModel.kt
- SessionEditorViewModel
- .assertJsonEquals
- ExerciseLibrary.kt
- PlayerNotifications.kt
- SettingsViewModel.kt
- KalistoRoot
- Architecture (`app/src/main/java/com/karelisio/kalisto/`)
- AppSmokeTest.kt
- Kalisto — consignes pour Claude
- .parse
- ExoBounds
- NumberField
- CleanRulesTest
- pwa_source.mjs
- PlayerState
- SessionPlayer
- gen_player_golden.mjs
- LogRepositoryTest
- gen_pwa_fixture.mjs
- .cleanInt
- TrackingViewModel.kt
- NativeExportRoundTripTest
- PlayerActionReceiver.kt
- ExerciseLibraryTest.kt

## God Nodes (most connected - your core abstractions)
1. `AppData` - 68 edges
2. `Session` - 67 edges
3. `KalistoRepository` - 66 edges
4. `Log` - 43 edges
5. `ExoType` - 41 edges
6. `Equipment` - 40 edges
7. `SessionExo` - 39 edges
8. `CustomExo` - 38 edges
9. `Exercise` - 37 edges
10. `PlayerEvent` - 35 edges

## Surprising Connections (you probably didn't know these)
- `Choix d'implémentation` --references--> `SessionPlayer`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/kalisto/player/SessionPlayer.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `AppContainer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/AppContainer.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `KalistoApp`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/KalistoApp.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `KalistoRepository`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/data/KalistoRepository.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `PlayerFeedback`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/player/PlayerFeedback.kt

## Import Cycles
- None detected.

## Communities (70 total, 34 thin omitted)

### Community 0 - "PlayerEvent"
Cohesion: 0.09
Nodes (16): Countdown, PlayerEngine, PlayerEvent, CountdownBeep, CountdownEnded, ExerciseStarted, LastSet, RestStarted (+8 more)

### Community 1 - "AppVersion"
Cohesion: 0.25
Nodes (3): SettingsScreen(), AppVersion, AppVersionTest

### Community 3 - "env"
Cohesion: 0.05
Nodes (39): name, runs-on, steps, timeout-minutes, concurrency, cancel-in-progress, group, APK (+31 more)

### Community 4 - "Session"
Cohesion: 0.08
Nodes (11): ExoType, REPS, TIME, Log, LogExo, Session, SessionExo, PlayerStep (+3 more)

### Community 5 - "PlayerFeedback"
Cohesion: 0.06
Nodes (6): PlayerFeedback, UtteranceProgressListener, sharedSessionBounds(), ReduceMotion, rememberReduceMotion(), ContentObserver

### Community 7 - "ReviewAnswer"
Cohesion: 0.13
Nodes (15): ReviewAnswer, SessionReview, PlayerUi, Loading, Missing, Review, Running, CelebrationSlot() (+7 more)

### Community 8 - "TopLevelDestination"
Cohesion: 0.20
Nodes (10): openTab(), CustomExoEditorRoute, PlayerRoute, SessionEditorRoute, TopLevelDestination, Exercises, Sessions, Settings (+2 more)

### Community 9 - "KalistoDao"
Cohesion: 0.05
Nodes (13): CustomExoEntity, LogEntity, LogExoEntity, LogWithExos, SessionEntity, SessionExoEntity, SessionWithExos, EntityMapper (+5 more)

### Community 10 - "Kalisto"
Cohesion: 0.40
Nodes (4): Choix d'implémentation, Installation (proches), Kalisto, Étapes manuelles

### Community 12 - "PlayerVisuals.kt"
Cohesion: 0.07
Nodes (3): CascadeItem(), CascadeTracker, rememberCascadeTracker()

### Community 18 - "gen_golden.mjs"
Cohesion: 0.11
Nodes (17): cases, cleanCases, code, ex(), GOLDEN_DIR, iconInputs, intInputs, logExo() (+9 more)

### Community 20 - "Equipment"
Cohesion: 0.11
Nodes (3): Equipment, Settings, ExchangeMapper

### Community 21 - "CustomExoEditorContent"
Cohesion: 0.20
Nodes (7): AddField(), CustomExoEditorContent(), CustomExoEditorPreview(), CustomExoEditorScreen(), CustomExoEditorViewModel, CustomExoForm, CustomExoUiState

### Community 22 - "PlayerViewModel"
Cohesion: 0.14
Nodes (8): Controls(), MissingContent(), NextLabel(), PlayerScreen(), RequestNotificationPermissionOnce(), RunningContent(), semanticsLabel(), PlayerViewModel

### Community 25 - "AppData"
Cohesion: 0.11
Nodes (5): DataStorage, KalistoRepository, Removed, AppData, CustomExo

### Community 28 - "SessionsScreen.kt"
Cohesion: 0.17
Nodes (6): sessionSharedKey(), SessionCard(), SessionsContent(), SessionsPreview(), SessionsScreen(), SwipeableSessionCard()

### Community 30 - "LogHistory.kt"
Cohesion: 0.10
Nodes (10): LogEntryUi, LogHistory, LogMonthGroup, LogCard(), LogExoRow(), setsByValue(), TrackingContent(), TrackingPreview() (+2 more)

### Community 31 - "SessionsViewModel.kt"
Cohesion: 0.11
Nodes (7): SessionMath, exerciseIndex(), SessionCardUi, SessionsUiState, SessionsViewModel, SessionMathTest, Expected

### Community 32 - "ExercisePickerSheet.kt"
Cohesion: 0.08
Nodes (14): EquipmentKeys, BadgeTone, Neutral, Primary, Secondary, Tertiary, EmojiBadge(), stableIndex() (+6 more)

### Community 33 - "TrackingScreen.kt"
Cohesion: 0.07
Nodes (17): SectionTitle(), GroupPosition, groupPosition(), First, Last, Middle, Single, SettingsGroup() (+9 more)

### Community 36 - "ExercisesScreen.kt"
Cohesion: 0.11
Nodes (23): Group, Exercise, BackButton(), DiscardChangesDialog(), EmptyState(), NumberEntryDialog(), ResIcon(), Stepper() (+15 more)

### Community 37 - "InMemoryStorage"
Cohesion: 0.19
Nodes (4): BackupStore, InMemoryBackup, InMemoryStorage, ImportRepositoryTest

### Community 40 - "KalistoRepository.kt"
Cohesion: 0.14
Nodes (6): ExchangeFormat, ImportPreview, ImportMerge, ImportMode, MERGE, REPLACE

### Community 41 - "ExercisesViewModel.kt"
Cohesion: 0.20
Nodes (5): ExercisesScreen(), ExerciseFilters, ExercisesUiState, ExercisesViewModel, libraryUi()

### Community 43 - "EquipmentViewModel.kt"
Cohesion: 0.31
Nodes (6): allows(), owns(), with(), EquipmentItemUi, EquipmentUiState, EquipmentViewModel

### Community 45 - "SessionEditorViewModel"
Cohesion: 0.29
Nodes (3): DraftExo, EditorUiState, SessionEditorViewModel

### Community 46 - ".assertJsonEquals"
Cohesion: 0.20
Nodes (3): GoldenCleanTest, PwaFixtureTest, TestSupport

### Community 47 - "ExerciseLibrary.kt"
Cohesion: 0.25
Nodes (4): toExercise(), ExerciseLibrary, LibraryExo, LibraryFile

### Community 50 - "KalistoRoot"
Cohesion: 0.25
Nodes (5): isTopLevel(), KalistoRoot(), popFrom(), Provide(), slides()

### Community 53 - "Kalisto — consignes pour Claude"
Cohesion: 0.25
Nodes (7): Architecture (`app/src/main/java/com/karelisio/kalisto/`), Commandes, Format d'échange avec la PWA, graphify, Kalisto — consignes pour Claude, Standards, Versions et release

### Community 55 - "ExoBounds"
Cohesion: 0.19
Nodes (6): ExoBounds, NumberEdit, ExoField, REST, SETS, VALUE

### Community 56 - "NumberField"
Cohesion: 0.50
Nodes (4): NumberField, REST, SETS, VALUE

### Community 58 - "pwa_source.mjs"
Cohesion: 0.17
Nodes (11): block, ids, lib, out, target, DATA_START, evalInVm(), pwaDir() (+3 more)

### Community 59 - "PlayerState"
Cohesion: 0.19
Nodes (7): PlayerPhase, FINISHED, REST, WORK, PlayerState, PlayerEffects, Recorder

### Community 61 - "gen_player_golden.mjs"
Cohesion: 0.18
Nodes (11): advanceRecording(), autoRun(), html, makeRecorder(), OUT, pwa, result, REVIEW_ANSWERS (+3 more)

### Community 63 - "gen_pwa_fixture.mjs"
Cohesion: 0.17
Nodes (7): { chromium }, FIXTURES, root, server, T0, TYPES, REPO_ROOT

## Knowledge Gaps
- **32 isolated node(s):** `WORK`, `REST`, `FINISHED`, `LastSet`, `CountdownEnded` (+27 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 319 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **34 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Session` connect `Session` to `PlayerEvent`, `JsonArray`, `InMemoryStorage`, `ReviewAnswer`, `KalistoRepository.kt`, `KalistoDao`, `EditRepositoryTest`, `SessionEditorViewModel.kt`, `SessionEditorViewModel`, `SessionsScreen.kt`, `ExerciseLibrary.kt`, `Equipment`, `AppData`, `PlayerState`, `SessionPlayer`, `SessionsViewModel.kt`?**
  _High betweenness centrality (0.124) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `Session` (e.g. with `.`formule - repos du dernier exercice retire, arrondi JS demi vers le haut`()` and `.`muscles - union ordonnee, exercices perso inclus, libId inconnu ignore`()`) actually correct?**
  _`Session` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `WORK`, `REST`, `FINISHED` to the rest of the system?**
  _32 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `PlayerEvent` be split into smaller, more focused modules?**
  _Cohesion score 0.08525149190110827 - nodes in this community are weakly interconnected._
- **Why does `KalistoRepository` connect `AppData` to `Session`, `Clean`, `Equipment`, `CustomExoEditorContent`, `PlayerViewModel`, `SessionsViewModel.kt`, `InMemoryStorage`, `EditRepositoryTest`, `KalistoRepository.kt`, `ExercisesViewModel.kt`, `AppContainer`, `EquipmentViewModel.kt`, `SessionEditorViewModel.kt`, `SessionEditorViewModel`, `ExerciseLibrary.kt`, `SettingsViewModel.kt`, `Kalisto — consignes pour Claude`, `LogRepositoryTest`, `TrackingViewModel.kt`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `KalistoRepository` (e.g. with `.repo()` and `.repo()`) actually correct?**
  _`KalistoRepository` has 3 INFERRED edges - model-reasoned connections that need verification._
- **Should `KalistoRoot.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.058823529411764705 - nodes in this community are weakly interconnected._