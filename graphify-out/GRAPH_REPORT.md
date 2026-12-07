# Graph Report - Kalisto  (2026-12-07)

## Corpus Check
- 145 files · ~89,800 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 50 file(s) not represented in the graph (top: .xml 42, (none) 2, .properties 2)
- WARNING: 50 of 197 files seen (25%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1851 nodes · 5633 edges · 97 communities (55 shown, 42 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 167 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f30e4f47`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PlayerEvent
- AppVersion
- KalistoRoot.kt
- env
- assertequals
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
- PreferencesStore
- SessionsScreen.kt
- SessionEditorScreen.kt
- LogHistory.kt
- SessionsViewModel.kt
- ExercisePickerSheet.kt
- ExercisesScreen.kt
- PlayerScreen.kt
- Session
- InMemoryStorage
- Catalog
- EditRepositoryTest
- KalistoRepository.kt
- ExercisesViewModel.kt
- AppContainer.kt
- EquipmentViewModel.kt
- PlayerViewModel.kt
- SessionEditorContent
- .assertJsonEquals
- AppPermission.kt
- PlayerNotifications.kt
- PlayerEngineTest
- KalistoRoot
- KalistoApp
- AppSmokeTest.kt
- Kalisto — consignes pour Claude
- .parse
- GroupedList.kt
- NumberField
- CleanRulesTest
- pwa_source.mjs
- PlayerState
- SessionPlayer
- gen_player_golden.mjs
- LogRepositoryTest
- gen_pwa_fixture.mjs
- .cleanInt
- ReleaseInfo.kt
- NativeExportRoundTripTest
- .parse
- SettingsScreen
- e2e_transfer.mjs
- ExchangeFormat.kt
- OnboardingScreen
- Exercise
- .parse
- Text
- UpdateInstaller.kt
- ImportUndoActions.kt
- ImportViewModel
- TimerRing
- TransferFlowTest.kt
- Replay
- PermissionsScreen
- OnboardingPage
- ImportException
- ReduceMotion.kt
- RoomDataStorage
- ExerciseLibrary.kt
- MainActivity.kt
- SharedTransitions.kt
- ImportSource
- SettingsScreen
- KalistoApp
- GitHubReleases
- ExerciseLibraryTest

## God Nodes (most connected - your core abstractions)
1. `KalistoRepository` - 72 edges
2. `AppData` - 68 edges
3. `Session` - 67 edges
4. `Log` - 44 edges
5. `ExoType` - 41 edges
6. `Equipment` - 40 edges
7. `SessionExo` - 39 edges
8. `CustomExo` - 38 edges
9. `Exercise` - 37 edges
10. `ResIcon()` - 37 edges

## Surprising Connections (you probably didn't know these)
- `Choix d'implémentation` --references--> `SessionPlayer`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/kalisto/player/SessionPlayer.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `Clean`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/exchange/Clean.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `PlayerService`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/player/PlayerService.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `KalistoRepository`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/data/KalistoRepository.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `UpdateManager`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/update/UpdateManager.kt

## Import Cycles
- None detected.

## Communities (97 total, 42 thin omitted)

### Community 0 - "PlayerEvent"
Cohesion: 0.16
Nodes (8): Countdown, PlayerEngine, PlayerEvent, CountdownEnded, ExerciseStarted, LastSet, SessionFinished, SetCompleted

### Community 1 - "AppVersion"
Cohesion: 0.22
Nodes (3): AppVersion, AppVersionTest, UpdatePolicyTest

### Community 3 - "env"
Cohesion: 0.05
Nodes (39): name, runs-on, steps, timeout-minutes, concurrency, cancel-in-progress, group, APK (+31 more)

### Community 7 - "ReviewAnswer"
Cohesion: 0.13
Nodes (15): ReviewAnswer, SessionReview, PlayerUi, Loading, Missing, Review, Running, CelebrationSlot() (+7 more)

### Community 8 - "TopLevelDestination"
Cohesion: 0.20
Nodes (10): openTab(), CustomExoEditorRoute, PlayerRoute, SessionEditorRoute, TopLevelDestination, Exercises, Sessions, Settings (+2 more)

### Community 9 - "KalistoDao"
Cohesion: 0.08
Nodes (11): CustomExoEntity, LogEntity, LogExoEntity, LogWithExos, SessionEntity, SessionExoEntity, SessionWithExos, EntityMapper (+3 more)

### Community 10 - "Kalisto"
Cohesion: 0.40
Nodes (4): Choix d'implémentation, Installation (proches), Kalisto, Étapes manuelles

### Community 12 - "PlayerVisuals.kt"
Cohesion: 0.06
Nodes (4): AnimatedCheck(), MorphingEmoji(), MorphShape, PageIndicator()

### Community 18 - "gen_golden.mjs"
Cohesion: 0.11
Nodes (17): cases, cleanCases, code, ex(), GOLDEN_DIR, iconInputs, intInputs, logExo() (+9 more)

### Community 21 - "CustomExoEditorContent"
Cohesion: 0.13
Nodes (8): ExoBounds, AddField(), CustomExoEditorContent(), CustomExoEditorPreview(), CustomExoEditorScreen(), CustomExoEditorViewModel, CustomExoForm, CustomExoUiState

### Community 22 - "PlayerViewModel"
Cohesion: 0.14
Nodes (3): Controls(), semanticsLabel(), PlayerViewModel

### Community 25 - "AppData"
Cohesion: 0.14
Nodes (3): KalistoRepository, Removed, AppData

### Community 26 - "PreferencesStore"
Cohesion: 0.06
Nodes (13): PreferencesStore, ReleaseInfo, UpdateCheckResult, FAILED, UP_TO_DATE, UpdateManager, UpdateState, Available (+5 more)

### Community 28 - "SessionsScreen.kt"
Cohesion: 0.14
Nodes (10): CascadeItem(), CascadeTracker, rememberCascadeTracker(), sessionSharedKey(), SessionCard(), SessionsContent(), SessionsPreview(), SessionsScreen() (+2 more)

### Community 29 - "SessionEditorScreen.kt"
Cohesion: 0.08
Nodes (8): DiscardChangesDialog(), EmptyState(), NumberEntryDialog(), Pill(), ResIcon(), SectionTitle(), Stepper(), ExoEditorCard()

### Community 30 - "LogHistory.kt"
Cohesion: 0.10
Nodes (10): LogEntryUi, LogHistory, LogMonthGroup, LogCard(), LogExoRow(), setsByValue(), TrackingContent(), TrackingPreview() (+2 more)

### Community 31 - "SessionsViewModel.kt"
Cohesion: 0.17
Nodes (7): SessionMath, exerciseIndex(), SessionCardUi, SessionsUiState, SessionsViewModel, SessionMathTest, Expected

### Community 32 - "ExercisePickerSheet.kt"
Cohesion: 0.08
Nodes (13): EquipmentKeys, BadgeTone, Neutral, Primary, Secondary, Tertiary, EmojiBadge(), stableIndex() (+5 more)

### Community 33 - "ExercisesScreen.kt"
Cohesion: 0.13
Nodes (7): BackButton(), groupPosition(), EquipmentContent(), equipmentEmoji(), EquipmentPreview(), EquipmentScreen(), KalistoTheme()

### Community 36 - "Session"
Cohesion: 0.16
Nodes (14): DataStorage, CustomExo, Equipment, ExoType, REPS, TIME, Log, LogExo (+6 more)

### Community 37 - "InMemoryStorage"
Cohesion: 0.18
Nodes (4): BackupStore, InMemoryBackup, InMemoryStorage, ImportRepositoryTest

### Community 38 - "Catalog"
Cohesion: 0.17
Nodes (6): Catalog, Group, ExercisePickerSheet(), PickerRow(), ExercisesPreview(), CatalogTest

### Community 40 - "KalistoRepository.kt"
Cohesion: 0.16
Nodes (4): ImportMerge, ImportMode, MERGE, REPLACE

### Community 41 - "ExercisesViewModel.kt"
Cohesion: 0.15
Nodes (7): CategoryHeader(), ExerciseRow(), ExercisesContent(), ExercisesScreen(), ExerciseFilters, ExercisesUiState, ExercisesViewModel

### Community 42 - "AppContainer.kt"
Cohesion: 0.14
Nodes (4): AppContainer, FileBackupStore, SettingsUiState, SettingsViewModel

### Community 43 - "EquipmentViewModel.kt"
Cohesion: 0.31
Nodes (6): allows(), owns(), with(), EquipmentItemUi, EquipmentUiState, EquipmentViewModel

### Community 44 - "PlayerViewModel.kt"
Cohesion: 0.18
Nodes (3): libraryUi(), TrackingUiState, TrackingViewModel

### Community 45 - "SessionEditorContent"
Cohesion: 0.15
Nodes (8): NumberEdit, DraftExo, EditorUiState, ExoField, REST, SETS, VALUE, SessionEditorViewModel

### Community 47 - "AppPermission.kt"
Cohesion: 0.17
Nodes (7): AppPermission, AppPermissions, PermissionRequest, Runtime, SystemSettings, openSettings(), rememberPermissionRequester()

### Community 49 - "PlayerEngineTest"
Cohesion: 0.26
Nodes (3): CountdownBeep, RestStarted, PlayerEngineTest

### Community 50 - "KalistoRoot"
Cohesion: 0.22
Nodes (5): defersUpdateSheet(), isTopLevel(), KalistoRoot(), Provide(), slides()

### Community 53 - "Kalisto — consignes pour Claude"
Cohesion: 0.18
Nodes (8): UpdatePolicy, Architecture (`app/src/main/java/com/karelisio/kalisto/`), Commandes, Format d'échange avec la PWA, graphify, Kalisto — consignes pour Claude, Standards, Versions et release

### Community 55 - "GroupedList.kt"
Cohesion: 0.13
Nodes (8): GroupPosition, First, Last, Middle, Single, SettingsGroup(), SettingsRow(), SwitchRow()

### Community 56 - "NumberField"
Cohesion: 0.50
Nodes (4): NumberField, REST, SETS, VALUE

### Community 58 - "pwa_source.mjs"
Cohesion: 0.17
Nodes (12): block, ids, lib, out, target, DATA_START, evalInVm(), pwaDir() (+4 more)

### Community 59 - "PlayerState"
Cohesion: 0.28
Nodes (5): PlayerPhase, FINISHED, REST, WORK, PlayerState

### Community 60 - "SessionPlayer"
Cohesion: 0.16
Nodes (4): PlayerEffects, SessionPlayer, SessionPlayerTest, Recorder

### Community 61 - "gen_player_golden.mjs"
Cohesion: 0.18
Nodes (10): advanceRecording(), autoRun(), html, makeRecorder(), OUT, pwa, result, REVIEW_ANSWERS (+2 more)

### Community 63 - "gen_pwa_fixture.mjs"
Cohesion: 0.18
Nodes (7): { chromium }, FIXTURES, root, server, T0, TYPES, REPO_ROOT

### Community 66 - "ReleaseInfo.kt"
Cohesion: 0.22
Nodes (3): ReleaseAsset, ReleaseParser, ReleaseParserTest

### Community 68 - ".parse"
Cohesion: 0.19
Nodes (5): ImportIntents, IncomingIntent, ImportIntentsTest, PwaTransferE2ETest, ChromeIntent

### Community 70 - "e2e_transfer.mjs"
Cohesion: 0.07
Nodes (14): { chromium }, EXPORT_KEYS, fixture, FIXTURES, LINK_RE, LS_KEYS, mainDir, MOBILE (+6 more)

### Community 72 - "OnboardingScreen"
Cohesion: 0.28
Nodes (3): WebApp, OnboardingScreen(), PageLayout()

### Community 73 - "Exercise"
Cohesion: 0.18
Nodes (11): Exercise, toExercise(), SessionEditorContent(), SessionEditorPreview(), SessionEditorScreen(), ExerciseTipsSheet(), TipList(), TipsContent() (+3 more)

### Community 74 - ".parse"
Cohesion: 0.26
Nodes (6): Changelog, ChangelogLine, Bullet, Heading, Paragraph, ChangelogTest

### Community 75 - "Text"
Cohesion: 0.32
Nodes (12): Text, Caption(), DoneContent(), ImportScreen(), PreviewContent(), SourcesContent(), Body(), Buttons() (+4 more)

### Community 78 - "ImportViewModel"
Cohesion: 0.14
Nodes (7): ImportStep, Done, Preview, Sources, Working, ImportUiState, ImportViewModel

### Community 80 - "TimerRing"
Cohesion: 0.21
Nodes (11): MissingContent(), NextLabel(), PlayerScreen(), RequestNotificationPermissionOnce(), RunningContent(), StepHeader(), BigDigits(), MorphBadge() (+3 more)

### Community 83 - "PermissionsScreen"
Cohesion: 0.24
Nodes (5): GrantedStatus(), PermissionCard(), PermissionsScreen(), read(), rememberPermissionStatus()

### Community 84 - "OnboardingPage"
Cohesion: 0.40
Nodes (5): OnboardingPage, Permission, Ready, WebApp, Welcome

### Community 85 - "ImportException"
Cohesion: 0.24
Nodes (3): ImportException, ImportReader, ImportReaderTest

### Community 86 - "ReduceMotion.kt"
Cohesion: 0.23
Nodes (3): ReduceMotion, rememberReduceMotion(), ContentObserver

### Community 88 - "ExerciseLibrary.kt"
Cohesion: 0.32
Nodes (3): ExerciseLibrary, LibraryExo, LibraryFile

### Community 91 - "ImportSource"
Cohesion: 0.36
Nodes (3): ImportInbox, ImportSource, Payload

### Community 92 - "SettingsScreen"
Cohesion: 0.43
Nodes (5): NavRow(), SettingsActions, SettingsContent(), SettingsPreview(), SettingsScreen()

## Knowledge Gaps
- **41 isolated node(s):** `CountdownEnded`, `LastSet`, `SessionFinished`, `SetCompleted`, `Idle` (+36 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 376 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **42 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `KalistoRepository` connect `AppData` to `Clean`, `Equipment`, `CustomExoEditorContent`, `PlayerViewModel`, `SessionsViewModel.kt`, `Session`, `InMemoryStorage`, `EditRepositoryTest`, `KalistoRepository.kt`, `ExercisesViewModel.kt`, `AppContainer.kt`, `EquipmentViewModel.kt`, `PlayerViewModel.kt`, `SessionEditorContent`, `Kalisto — consignes pour Claude`, `LogRepositoryTest`, `ExchangeFormat.kt`, `Exercise`, `ImportUndoActions.kt`, `ImportViewModel`, `ExerciseLibrary.kt`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `KalistoRepository` (e.g. with `.repo()` and `.repo()`) actually correct?**
  _`KalistoRepository` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `CountdownEnded`, `LastSet`, `SessionFinished` to the rest of the system?**
  _41 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `KalistoRoot.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05714285714285714 - nodes in this community are weakly interconnected._
- **Why does `Session` connect `Session` to `PlayerEvent`, `assertequals`, `ReviewAnswer`, `KalistoDao`, `Equipment`, `AppData`, `SessionsScreen.kt`, `SessionsViewModel.kt`, `InMemoryStorage`, `EditRepositoryTest`, `KalistoRepository.kt`, `PlayerViewModel.kt`, `SessionEditorContent`, `PlayerEngineTest`, `PlayerState`, `SessionPlayer`, `RoomDataStorage`, `ExerciseLibrary.kt`, `PlayerEngineTest.kt`?**
  _High betweenness centrality (0.079) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `Session` (e.g. with `.`formule - repos du dernier exercice retire, arrondi JS demi vers le haut`()` and `.`muscles - union ordonnee, exercices perso inclus, libId inconnu ignore`()`) actually correct?**
  _`Session` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Should `env` be split into smaller, more focused modules?**
  _Cohesion score 0.04756871035940803 - nodes in this community are weakly interconnected._