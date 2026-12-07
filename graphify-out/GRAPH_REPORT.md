# Graph Report - Kalisto  (2026-12-07)

## Corpus Check
- 167 files · ~100,196 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 51 file(s) not represented in the graph (top: .xml 43, (none) 2, .properties 2)
- WARNING: 51 of 220 files seen (23%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2092 nodes · 6547 edges · 89 communities (63 shown, 26 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 208 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `201bfd07`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PlayerEvent
- AppVersion
- KalistoRoot.kt
- env
- ExoType
- PlayerFeedback
- PlayerViewModel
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
- PreferencesStore
- PlayerService.kt
- AppData
- PreferencesStore
- SessionsScreen.kt
- SessionEditorScreen.kt
- LogHistory.kt
- SessionsViewModel.kt
- ExercisesScreen.kt
- EquipmentScreen.kt
- PlayerScreen.kt
- UpdateInstaller.kt
- Session
- InMemoryStorage
- Catalog
- EditRepositoryTest
- KalistoRepository.kt
- HealthConnectManager
- AppContainer
- EquipmentViewModel.kt
- PlayerViewModel.kt
- SessionEditorContent
- ExerciseRecordMapperTest.kt
- AppPermission.kt
- PlayerNotifications.kt
- PlayerEngineTest
- launch
- KalistoApp
- AppSmokeTest.kt
- Kalisto — consignes pour Claude
- PermissionUi.kt
- RemindersScreen.kt
- NumberField
- ReminderNotifications
- pwa_source.mjs
- PlayerState
- SessionPlayer
- gen_player_golden.mjs
- LogRepositoryTest
- gen_pwa_fixture.mjs
- Body
- ReleaseInfo.kt
- OnboardingScreen
- .parse
- SettingsScreen
- e2e_transfer.mjs
- HealthConnectManager.kt
- ExerciseTipsSheet.kt
- .parse
- Text
- SettingsViewModel.kt
- ImportViewModel
- Replay
- PermissionsScreen
- OnboardingPage
- ImportException
- ReduceMotion.kt
- ExerciseLibrary.kt
- MainActivity.kt
- ImportSource
- Architecture (`app/src/main/java/com/karelisio/kalisto/`)
- ExerciseLibraryTest

## God Nodes (most connected - your core abstractions)
1. `Session` - 82 edges
2. `KalistoRepository` - 75 edges
3. `AppData` - 68 edges
4. `Log` - 67 edges
5. `ExoType` - 50 edges
6. `SessionExo` - 48 edges
7. `Text` - 45 edges
8. `Exercise` - 44 edges
9. `AppContainer` - 41 edges
10. `Equipment` - 40 edges

## Surprising Connections (you probably didn't know these)
- `Choix d'implémentation` --references--> `SessionPlayer`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/kalisto/player/SessionPlayer.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `AppContainer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/AppContainer.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `KalistoRepository`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/data/KalistoRepository.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `LogDates`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/domain/LogDates.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `ExerciseRecordMapper`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/health/ExerciseRecordMapper.kt

## Import Cycles
- None detected.

## Communities (89 total, 26 thin omitted)

### Community 0 - "PlayerEvent"
Cohesion: 0.22
Nodes (7): PlayerEngine, PlayerEvent, CountdownEnded, ExerciseStarted, LastSet, SessionFinished, SetCompleted

### Community 1 - "AppVersion"
Cohesion: 0.18
Nodes (4): AppVersion, UpdatePolicy, AppVersionTest, UpdatePolicyTest

### Community 2 - "KalistoRoot.kt"
Cohesion: 0.05
Nodes (9): defersUpdateSheet(), isTopLevel(), KalistoRoot(), popFrom(), Provide(), ReminderNav, OpenSessions, StartSession (+1 more)

### Community 3 - "env"
Cohesion: 0.05
Nodes (39): name, runs-on, steps, timeout-minutes, concurrency, cancel-in-progress, group, APK (+31 more)

### Community 4 - "ExoType"
Cohesion: 0.08
Nodes (4): ExoType, REPS, TIME, TestSupport

### Community 7 - "PlayerViewModel"
Cohesion: 0.05
Nodes (29): ReviewAnswer, SessionReview, Controls(), MissingContent(), NextLabel(), PlayerScreen(), RequestNotificationPermissionOnce(), RunningContent() (+21 more)

### Community 8 - "TopLevelDestination"
Cohesion: 0.19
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

### Community 13 - "Changelog"
Cohesion: 0.40
Nodes (4): 0.1.0, 0.2.0, 0.3.0, Changelog

### Community 18 - "gen_golden.mjs"
Cohesion: 0.11
Nodes (17): cases, cleanCases, code, ex(), GOLDEN_DIR, iconInputs, intInputs, logExo() (+9 more)

### Community 19 - "Clean"
Cohesion: 0.06
Nodes (7): Clean, Js, JsonText, CleanRulesTest, GoldenCleanTest, NativeExportRoundTripTest, PwaFixtureTest

### Community 20 - "Equipment"
Cohesion: 0.11
Nodes (4): Equipment, ExchangeFormat, ImportPreview, ExchangeMapper

### Community 21 - "CustomExoEditorContent"
Cohesion: 0.20
Nodes (7): AddField(), CustomExoEditorContent(), CustomExoEditorPreview(), CustomExoEditorScreen(), CustomExoEditorViewModel, CustomExoForm, CustomExoUiState

### Community 22 - "PreferencesStore"
Cohesion: 0.05
Nodes (6): PreferencesStore, Reminders, ReminderSchedule, ReminderSettings, ReminderScheduler, ReminderScheduleTest

### Community 25 - "AppData"
Cohesion: 0.08
Nodes (8): BackupStore, DataStorage, KalistoRepository, Removed, RoomDataStorage, AppData, CustomExo, Log

### Community 26 - "PreferencesStore"
Cohesion: 0.13
Nodes (12): ReleaseInfo, UpdateCheckResult, FAILED, UP_TO_DATE, UpdateManager, UpdateState, Available, Downloading (+4 more)

### Community 28 - "SessionsScreen.kt"
Cohesion: 0.08
Nodes (9): CascadeItem(), CascadeTracker, rememberCascadeTracker(), SessionCard(), SessionsContent(), SessionsPreview(), SessionsScreen(), SwipeableSessionCard() (+1 more)

### Community 29 - "SessionEditorScreen.kt"
Cohesion: 0.08
Nodes (13): BackButton(), DiscardChangesDialog(), EmptyState(), NumberEntryDialog(), Pill(), ResIcon(), Stepper(), ExoEditorCard() (+5 more)

### Community 30 - "LogHistory.kt"
Cohesion: 0.10
Nodes (13): LogDates, Progression, ProgressionSuggestion, LogEntryUi, LogHistory, LogMonthGroup, LogCard(), LogExoRow() (+5 more)

### Community 31 - "SessionsViewModel.kt"
Cohesion: 0.17
Nodes (7): SessionMath, exerciseIndex(), SessionCardUi, SessionsUiState, SessionsViewModel, SessionMathTest, Expected

### Community 32 - "ExercisesScreen.kt"
Cohesion: 0.12
Nodes (8): CategoryChips(), checkIcon(), ExerciseBadges(), SearchField(), CategoryHeader(), ExerciseRow(), ExercisesContent(), ExercisesPreview()

### Community 33 - "EquipmentScreen.kt"
Cohesion: 0.17
Nodes (8): EquipmentKeys, HealthPermissionsRationaleActivity, groupPosition(), EquipmentContent(), equipmentEmoji(), EquipmentPreview(), EquipmentScreen(), KalistoTheme()

### Community 36 - "Session"
Cohesion: 0.09
Nodes (8): LogExo, Session, SessionExo, PlayerStep, PlayerSteps, TrackingPreview(), NativeDataset, SessionPlayerTest

### Community 37 - "InMemoryStorage"
Cohesion: 0.28
Nodes (4): Settings, InMemoryBackup, InMemoryStorage, ImportRepositoryTest

### Community 38 - "Catalog"
Cohesion: 0.19
Nodes (5): Catalog, Group, ExercisePickerSheet(), PickerRow(), CatalogTest

### Community 40 - "KalistoRepository.kt"
Cohesion: 0.29
Nodes (4): ImportMerge, ImportMode, MERGE, REPLACE

### Community 41 - "HealthConnectManager"
Cohesion: 0.24
Nodes (3): HealthConnectManager, rememberPermissionRequester(), HealthConnectRow()

### Community 42 - "AppContainer"
Cohesion: 0.13
Nodes (5): AppContainer, FileBackupStore, StatsViewModel, TrackingScreen(), TrackingViewModel

### Community 43 - "EquipmentViewModel.kt"
Cohesion: 0.33
Nodes (5): allows(), owns(), EquipmentItemUi, EquipmentUiState, EquipmentViewModel

### Community 44 - "PlayerViewModel.kt"
Cohesion: 0.12
Nodes (6): ExercisesScreen(), ExerciseFilters, ExercisesUiState, ExercisesViewModel, LibraryUi, libraryUi()

### Community 45 - "SessionEditorContent"
Cohesion: 0.13
Nodes (8): ExoBounds, DraftExo, EditorUiState, ExoField, REST, SETS, VALUE, SessionEditorViewModel

### Community 46 - "ExerciseRecordMapperTest.kt"
Cohesion: 0.26
Nodes (3): ExerciseRecordMapper, PhoneInfo, ExerciseRecordMapperTest

### Community 47 - "AppPermission.kt"
Cohesion: 0.27
Nodes (6): AppPermission, AppPermissions, PermissionRequest, HealthConnect, Runtime, SystemSettings

### Community 49 - "PlayerEngineTest"
Cohesion: 0.26
Nodes (3): CountdownBeep, RestStarted, PlayerEngineTest

### Community 53 - "Kalisto — consignes pour Claude"
Cohesion: 0.29
Nodes (6): Commandes, Format d'échange avec la PWA, graphify, Kalisto — consignes pour Claude, Standards, Versions et release

### Community 54 - "PermissionUi.kt"
Cohesion: 0.31
Nodes (3): openSettings(), read(), rememberPermissionStatus()

### Community 55 - "RemindersScreen.kt"
Cohesion: 0.09
Nodes (15): SectionTitle(), GroupPosition, First, Last, Middle, Single, SettingsGroup(), SettingsRow() (+7 more)

### Community 56 - "NumberField"
Cohesion: 0.50
Nodes (4): NumberField, REST, SETS, VALUE

### Community 58 - "pwa_source.mjs"
Cohesion: 0.17
Nodes (12): block, ids, lib, out, target, DATA_START, evalInVm(), pwaDir() (+4 more)

### Community 59 - "PlayerState"
Cohesion: 0.18
Nodes (6): Countdown, PlayerPhase, FINISHED, REST, WORK, PlayerState

### Community 60 - "SessionPlayer"
Cohesion: 0.15
Nodes (3): PlayerEffects, SessionPlayer, Recorder

### Community 61 - "gen_player_golden.mjs"
Cohesion: 0.18
Nodes (10): advanceRecording(), autoRun(), html, makeRecorder(), OUT, pwa, result, REVIEW_ANSWERS (+2 more)

### Community 63 - "gen_pwa_fixture.mjs"
Cohesion: 0.18
Nodes (7): { chromium }, FIXTURES, root, server, T0, TYPES, REPO_ROOT

### Community 64 - "Body"
Cohesion: 0.52
Nodes (6): Body(), Buttons(), ChangelogText(), Header(), UpdateSheet(), UpdateSheetActions

### Community 66 - "ReleaseInfo.kt"
Cohesion: 0.22
Nodes (3): ReleaseAsset, ReleaseParser, ReleaseParserTest

### Community 68 - ".parse"
Cohesion: 0.18
Nodes (5): ImportIntents, IncomingIntent, ImportIntentsTest, PwaTransferE2ETest, ChromeIntent

### Community 69 - "SettingsScreen"
Cohesion: 0.18
Nodes (3): DataExport, Uri, SettingsScreen()

### Community 70 - "e2e_transfer.mjs"
Cohesion: 0.07
Nodes (14): { chromium }, EXPORT_KEYS, fixture, FIXTURES, LINK_RE, LS_KEYS, mainDir, MOBILE (+6 more)

### Community 72 - "HealthConnectManager.kt"
Cohesion: 0.14
Nodes (5): HealthAvailability, AVAILABLE, UNAVAILABLE, UPDATE_REQUIRED, WebApp

### Community 73 - "ExerciseTipsSheet.kt"
Cohesion: 0.15
Nodes (13): BadgeTone, Neutral, Primary, Secondary, Tertiary, EmojiBadge(), stableIndex(), toneColors() (+5 more)

### Community 74 - ".parse"
Cohesion: 0.26
Nodes (6): Changelog, ChangelogLine, Bullet, Heading, Paragraph, ChangelogTest

### Community 75 - "Text"
Cohesion: 0.07
Nodes (34): Heatmap, HeatmapDay, Heatmaps, MonthLabel, WeekCount, ExerciseResolver, MuscleVolume, MuscleVolumes (+26 more)

### Community 77 - "SettingsViewModel.kt"
Cohesion: 0.13
Nodes (4): SettingsUiState, SettingsViewModel, ImportUndoActions, ImportUndoMessages()

### Community 78 - "ImportViewModel"
Cohesion: 0.16
Nodes (7): ImportStep, Done, Preview, Sources, Working, ImportUiState, ImportViewModel

### Community 83 - "PermissionsScreen"
Cohesion: 0.47
Nodes (3): GrantedStatus(), PermissionCard(), PermissionsScreen()

### Community 84 - "OnboardingPage"
Cohesion: 0.40
Nodes (5): OnboardingPage, Permission, Ready, WebApp, Welcome

### Community 85 - "ImportException"
Cohesion: 0.18
Nodes (3): ImportException, ImportReader, ImportReaderTest

### Community 86 - "ReduceMotion.kt"
Cohesion: 0.13
Nodes (5): with(), sharedSessionBounds(), ReduceMotion, rememberReduceMotion(), ContentObserver

### Community 88 - "ExerciseLibrary.kt"
Cohesion: 0.23
Nodes (5): Exercise, toExercise(), ExerciseLibrary, LibraryExo, LibraryFile

### Community 91 - "ImportSource"
Cohesion: 0.36
Nodes (3): ImportInbox, ImportSource, Payload

### Community 94 - "Architecture (`app/src/main/java/com/karelisio/kalisto/`)"
Cohesion: 0.23
Nodes (4): KalistoApp, ReminderBootReceiver, ReminderReceiver, Architecture (`app/src/main/java/com/karelisio/kalisto/`)

## Knowledge Gaps
- **47 isolated node(s):** `AVAILABLE`, `UPDATE_REQUIRED`, `UNAVAILABLE`, `HealthConnect`, `WORK` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 404 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **26 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `KalistoRepository` connect `AppData` to `ExoType`, `PlayerViewModel`, `Clean`, `Equipment`, `CustomExoEditorContent`, `PreferencesStore`, `SessionsViewModel.kt`, `Session`, `InMemoryStorage`, `EditRepositoryTest`, `KalistoRepository.kt`, `AppContainer`, `EquipmentViewModel.kt`, `PlayerViewModel.kt`, `SessionEditorContent`, `LogRepositoryTest`, `SettingsViewModel.kt`, `ImportViewModel`, `ExerciseLibrary.kt`, `Architecture (`app/src/main/java/com/karelisio/kalisto/`)`?**
  _High betweenness centrality (0.087) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `Session` (e.g. with `.`formule - repos du dernier exercice retire, arrondi JS demi vers le haut`()` and `.`muscles - union ordonnee, exercices perso inclus, libId inconnu ignore`()`) actually correct?**
  _`Session` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `AVAILABLE`, `UPDATE_REQUIRED`, `UNAVAILABLE` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `KalistoRoot.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05272895467160037 - nodes in this community are weakly interconnected._
- **Why does `Session` connect `Session` to `ExoType`, `PlayerViewModel`, `KalistoDao`, `Equipment`, `PreferencesStore`, `AppData`, `SessionsScreen.kt`, `LogHistory.kt`, `SessionsViewModel.kt`, `InMemoryStorage`, `EditRepositoryTest`, `KalistoRepository.kt`, `PlayerViewModel.kt`, `SessionEditorContent`, `PlayerEngineTest`, `ReminderNotifications`, `PlayerState`, `SessionPlayer`, `Text`, `PlayerNotifications.kt`, `ExerciseLibrary.kt`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `KalistoRepository` (e.g. with `.repo()` and `.repo()`) actually correct?**
  _`KalistoRepository` has 3 INFERRED edges - model-reasoned connections that need verification._
- **Should `env` be split into smaller, more focused modules?**
  _Cohesion score 0.04756871035940803 - nodes in this community are weakly interconnected._