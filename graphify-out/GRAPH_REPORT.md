# Graph Report - Kalisto  (2026-12-07)

## Corpus Check
- 173 files · ~102,955 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 56 file(s) not represented in the graph (top: .xml 48, (none) 2, .properties 2)
- WARNING: 56 of 231 files seen (24%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2167 nodes · 6777 edges · 92 communities (56 shown, 36 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 225 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `c45589cb`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PlayerEvent
- AppVersion
- KalistoRoot.kt
- env
- ExoType
- PlayerFeedback
- .parse
- PlayerViewModel
- TopLevelDestination
- KalistoDao
- KalistoWidget.kt
- StatsScreen.kt
- Changelog
- .claude/CLAUDE.md
- gen_golden.mjs
- Clean
- ExchangeMapper
- CustomExoEditorContent
- PreferencesStore
- PlayerService.kt
- AppData
- PreferencesStore
- SessionsScreen.kt
- SessionEditorScreen.kt
- .group
- SessionsViewModel.kt
- Confetti
- .onCreate
- PlayerScreen.kt
- CleanRulesTest
- PlayerEffects
- InMemoryStorage
- Exercise
- EditRepositoryTest
- KalistoRepository.kt
- HealthConnectManager
- SettingsViewModel.kt
- EquipmentViewModel.kt
- PlayerScreen
- SessionEditorContent
- ExerciseRecordMapperTest.kt
- AppPermission.kt
- PlayerNotifications.kt
- PlayerEngineTest
- RemindersScreen
- KalistoApp
- AppSmokeTest.kt
- Kalisto — consignes pour Claude
- ReminderSettings
- GroupedList.kt
- NumberField
- ReminderNotifications
- pwa_source.mjs
- PlayerState
- SessionPlayer
- gen_player_golden.mjs
- LogRepositoryTest
- gen_pwa_fixture.mjs
- ReleaseInfo
- ReleaseInfo.kt
- ReviewAnswer
- .parse
- ReminderScheduler.kt
- e2e_transfer.mjs
- .assertJsonEquals
- HealthConnectManager.kt
- ExerciseTipsSheet.kt
- .parse
- Text
- PlayerNotifications.kt
- SettingsViewModel
- ImportViewModel.kt
- AppContainer.kt
- ExchangeFormat.kt
- ImportUndoActions.kt
- Replay
- OnboardingScreen
- OnboardingPage
- ReduceMotion.kt
- Js
- ReminderNav
- MainActivity.kt
- Architecture (`app/src/main/java/com/karelisio/kalisto/`)
- ExerciseLibraryTest

## God Nodes (most connected - your core abstractions)
1. `Session` - 87 edges
2. `KalistoRepository` - 75 edges
3. `Log` - 74 edges
4. `AppData` - 68 edges
5. `Text` - 52 edges
6. `ExoType` - 51 edges
7. `SessionExo` - 50 edges
8. `Exercise` - 44 edges
9. `AppContainer` - 42 edges
10. `Equipment` - 40 edges

## Surprising Connections (you probably didn't know these)
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `AppContainer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/AppContainer.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `KalistoWidget`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/widget/KalistoWidget.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `WidgetData`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/widget/WidgetData.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `KalistoRepository`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/data/KalistoRepository.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `LogDates`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/domain/LogDates.kt

## Import Cycles
- None detected.

## Communities (92 total, 36 thin omitted)

### Community 0 - "PlayerEvent"
Cohesion: 0.16
Nodes (8): Countdown, PlayerEngine, PlayerEvent, CountdownEnded, ExerciseStarted, LastSet, SessionFinished, SetCompleted

### Community 1 - "AppVersion"
Cohesion: 0.18
Nodes (4): AppVersion, UpdatePolicy, AppVersionTest, UpdatePolicyTest

### Community 3 - "env"
Cohesion: 0.05
Nodes (39): name, runs-on, steps, timeout-minutes, concurrency, cancel-in-progress, group, APK (+31 more)

### Community 4 - "ExoType"
Cohesion: 0.07
Nodes (11): LogDates, ExoType, REPS, TIME, Log, LogExo, Session, SessionExo (+3 more)

### Community 7 - "PlayerViewModel"
Cohesion: 0.16
Nodes (6): PlayerUi, Loading, Missing, Review, Running, PlayerViewModel

### Community 8 - "TopLevelDestination"
Cohesion: 0.11
Nodes (18): defersUpdateSheet(), isTopLevel(), KalistoRoot(), openTab(), slides(), CustomExoEditorRoute, PlayerRoute, SessionEditorRoute (+10 more)

### Community 9 - "KalistoDao"
Cohesion: 0.08
Nodes (11): CustomExoEntity, LogEntity, LogExoEntity, LogWithExos, SessionEntity, SessionExoEntity, SessionWithExos, EntityMapper (+3 more)

### Community 10 - "KalistoWidget.kt"
Cohesion: 0.07
Nodes (18): KalistoWidget, KalistoWidgetReceiver, SessionCard(), startAction(), StreakBlock(), WidgetContent(), WidgetData, WidgetLayout (+10 more)

### Community 12 - "StatsScreen.kt"
Cohesion: 0.04
Nodes (8): CascadeItem(), CascadeTracker, rememberCascadeTracker(), AnimatedCheck(), MorphingEmoji(), MorphShape, PageIndicator(), TrackingContent()

### Community 13 - "Changelog"
Cohesion: 0.40
Nodes (4): 0.1.0, 0.2.0, 0.3.0, Changelog

### Community 18 - "gen_golden.mjs"
Cohesion: 0.11
Nodes (17): cases, cleanCases, code, ex(), GOLDEN_DIR, iconInputs, intInputs, logExo() (+9 more)

### Community 21 - "CustomExoEditorContent"
Cohesion: 0.08
Nodes (11): ExoBounds, Progression, ProgressionSuggestion, AddField(), CustomExoEditorContent(), CustomExoEditorPreview(), CustomExoEditorScreen(), CustomExoEditorViewModel (+3 more)

### Community 25 - "AppData"
Cohesion: 0.08
Nodes (6): KalistoRepository, Removed, RoomDataStorage, AppData, CustomExo, TrackingScreen()

### Community 26 - "PreferencesStore"
Cohesion: 0.18
Nodes (4): UpdateCheckResult, FAILED, UP_TO_DATE, UpdateManager

### Community 28 - "SessionsScreen.kt"
Cohesion: 0.10
Nodes (14): groupPosition(), EquipmentContent(), equipmentEmoji(), EquipmentPreview(), EquipmentScreen(), sessionSharedKey(), SessionCard(), SessionsContent() (+6 more)

### Community 29 - "SessionEditorScreen.kt"
Cohesion: 0.08
Nodes (17): BackButton(), DiscardChangesDialog(), EmptyState(), NumberEntryDialog(), Pill(), ResIcon(), SectionTitle(), Stepper() (+9 more)

### Community 30 - ".group"
Cohesion: 0.27
Nodes (4): LogEntryUi, LogHistory, LogMonthGroup, LogHistoryTest

### Community 31 - "SessionsViewModel.kt"
Cohesion: 0.17
Nodes (7): SessionMath, exerciseIndex(), SessionCardUi, SessionsUiState, SessionsViewModel, SessionMathTest, Expected

### Community 32 - "Confetti"
Cohesion: 0.16
Nodes (3): Celebration(), Confetti, ConfettiTest

### Community 34 - "PlayerScreen.kt"
Cohesion: 0.06
Nodes (3): EquipmentKeys, pageTransition(), ImportUndoBanner()

### Community 36 - "PlayerEffects"
Cohesion: 0.21
Nodes (3): PlayerEffects, SessionPlayerTest, Recorder

### Community 37 - "InMemoryStorage"
Cohesion: 0.14
Nodes (8): BackupStore, DataStorage, FileBackupStore, Equipment, Settings, InMemoryBackup, InMemoryStorage, ImportRepositoryTest

### Community 38 - "Exercise"
Cohesion: 0.06
Nodes (25): Catalog, Group, Exercise, toExercise(), ExerciseLibrary, LibraryExo, LibraryFile, ExercisePickerSheet() (+17 more)

### Community 40 - "KalistoRepository.kt"
Cohesion: 0.23
Nodes (4): ImportMerge, ImportMode, MERGE, REPLACE

### Community 41 - "HealthConnectManager"
Cohesion: 0.18
Nodes (3): HealthConnectManager, rememberPermissionRequester(), HealthConnectRow()

### Community 42 - "SettingsViewModel.kt"
Cohesion: 0.18
Nodes (3): StatsViewModel, TrackingUiState, TrackingViewModel

### Community 43 - "EquipmentViewModel.kt"
Cohesion: 0.31
Nodes (6): allows(), owns(), with(), EquipmentItemUi, EquipmentUiState, EquipmentViewModel

### Community 44 - "PlayerScreen"
Cohesion: 0.20
Nodes (11): MissingContent(), NextLabel(), PlayerScreen(), RequestNotificationPermissionOnce(), RunningContent(), StepHeader(), BigDigits(), MorphBadge() (+3 more)

### Community 45 - "SessionEditorContent"
Cohesion: 0.18
Nodes (7): DraftExo, EditorUiState, ExoField, REST, SETS, VALUE, SessionEditorViewModel

### Community 46 - "ExerciseRecordMapperTest.kt"
Cohesion: 0.26
Nodes (3): ExerciseRecordMapper, PhoneInfo, ExerciseRecordMapperTest

### Community 47 - "AppPermission.kt"
Cohesion: 0.22
Nodes (7): AppPermission, AppPermissions, PermissionRequest, HealthConnect, Runtime, SystemSettings, openSettings()

### Community 49 - "PlayerEngineTest"
Cohesion: 0.26
Nodes (3): CountdownBeep, RestStarted, PlayerEngineTest

### Community 50 - "RemindersScreen"
Cohesion: 0.12
Nodes (6): Reminders, ReminderSchedule, PermissionHint(), RemindersScreen(), RemindersUi, RemindersViewModel

### Community 53 - "Kalisto — consignes pour Claude"
Cohesion: 0.29
Nodes (6): Commandes, Format d'échange avec la PWA, graphify, Kalisto — consignes pour Claude, Standards, Versions et release

### Community 55 - "GroupedList.kt"
Cohesion: 0.18
Nodes (10): GroupPosition, First, Last, Middle, Single, SettingsGroup(), SettingsRow(), SwitchRow() (+2 more)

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
Cohesion: 0.13
Nodes (4): PlayerSteps, SessionPlayer, Controls(), semanticsLabel()

### Community 61 - "gen_player_golden.mjs"
Cohesion: 0.18
Nodes (10): advanceRecording(), autoRun(), html, makeRecorder(), OUT, pwa, result, REVIEW_ANSWERS (+2 more)

### Community 63 - "gen_pwa_fixture.mjs"
Cohesion: 0.18
Nodes (7): { chromium }, FIXTURES, root, server, T0, TYPES, REPO_ROOT

### Community 64 - "ReleaseInfo"
Cohesion: 0.18
Nodes (14): Body(), Buttons(), ChangelogText(), Header(), UpdateSheet(), UpdateSheetActions, ReleaseInfo, UpdateState (+6 more)

### Community 66 - "ReleaseInfo.kt"
Cohesion: 0.22
Nodes (3): ReleaseAsset, ReleaseParser, ReleaseParserTest

### Community 67 - "ReviewAnswer"
Cohesion: 0.29
Nodes (3): ReviewAnswer, SessionReview, SessionReviewTest

### Community 68 - ".parse"
Cohesion: 0.18
Nodes (5): ImportIntents, IncomingIntent, ImportIntentsTest, PwaTransferE2ETest, ChromeIntent

### Community 70 - "e2e_transfer.mjs"
Cohesion: 0.07
Nodes (14): { chromium }, EXPORT_KEYS, fixture, FIXTURES, LINK_RE, LS_KEYS, mainDir, MOBILE (+6 more)

### Community 72 - "HealthConnectManager.kt"
Cohesion: 0.13
Nodes (5): HealthAvailability, AVAILABLE, UNAVAILABLE, UPDATE_REQUIRED, WebApp

### Community 73 - "ExerciseTipsSheet.kt"
Cohesion: 0.21
Nodes (8): BadgeTone, Neutral, Primary, Secondary, Tertiary, EmojiBadge(), stableIndex(), toneColors()

### Community 74 - ".parse"
Cohesion: 0.26
Nodes (6): Changelog, ChangelogLine, Bullet, Heading, Paragraph, ChangelogTest

### Community 75 - "Text"
Cohesion: 0.06
Nodes (38): Heatmap, HeatmapDay, Heatmaps, MonthLabel, WeekCount, ExerciseResolver, MuscleVolume, MuscleVolumes (+30 more)

### Community 78 - "ImportViewModel.kt"
Cohesion: 0.05
Nodes (16): DataExport, ImportInbox, ImportSource, Payload, Uri, Caption(), DoneContent(), ImportScreen() (+8 more)

### Community 83 - "OnboardingScreen"
Cohesion: 0.16
Nodes (7): OnboardingScreen(), PageLayout(), GrantedStatus(), PermissionCard(), PermissionsScreen(), read(), rememberPermissionStatus()

### Community 84 - "OnboardingPage"
Cohesion: 0.40
Nodes (5): OnboardingPage, Permission, Ready, WebApp, Welcome

### Community 86 - "ReduceMotion.kt"
Cohesion: 0.08
Nodes (7): ImportException, ImportReader, sharedSessionBounds(), ReduceMotion, rememberReduceMotion(), ContentObserver, ImportReaderTest

### Community 88 - "ReminderNav"
Cohesion: 0.67
Nodes (3): ReminderNav, OpenSessions, StartSession

### Community 94 - "Architecture (`app/src/main/java/com/karelisio/kalisto/`)"
Cohesion: 0.25
Nodes (4): KalistoApp, ReminderBootReceiver, ReminderReceiver, Architecture (`app/src/main/java/com/karelisio/kalisto/`)

## Knowledge Gaps
- **50 isolated node(s):** `SMALL`, `MEDIUM`, `LARGE`, `OpenSessions`, `StartSession` (+45 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 426 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **36 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Session` connect `ExoType` to `PlayerEvent`, `.parse`, `KalistoDao`, `KalistoWidget.kt`, `ExchangeMapper`, `CustomExoEditorContent`, `AppData`, `SessionsScreen.kt`, `SessionsViewModel.kt`, `PlayerEffects`, `InMemoryStorage`, `Exercise`, `EditRepositoryTest`, `KalistoRepository.kt`, `SessionEditorContent`, `PlayerEngineTest`, `RemindersScreen`, `ReminderSettings`, `ReminderNotifications`, `PlayerState`, `SessionPlayer`, `ReviewAnswer`, `Text`, `PlayerNotifications.kt`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `Session` (e.g. with `.`formule - repos du dernier exercice retire, arrondi JS demi vers le haut`()` and `.`muscles - union ordonnee, exercices perso inclus, libId inconnu ignore`()`) actually correct?**
  _`Session` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `SMALL`, `MEDIUM`, `LARGE` to the rest of the system?**
  _50 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `KalistoRoot.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05689900426742532 - nodes in this community are weakly interconnected._
- **Why does `KalistoRepository` connect `AppData` to `ExoType`, `PlayerViewModel`, `Clean`, `CustomExoEditorContent`, `SessionsViewModel.kt`, `InMemoryStorage`, `Exercise`, `EditRepositoryTest`, `KalistoRepository.kt`, `SettingsViewModel.kt`, `EquipmentViewModel.kt`, `SessionEditorContent`, `RemindersScreen`, `LogRepositoryTest`, `SettingsViewModel`, `ImportViewModel.kt`, `AppContainer.kt`, `ExchangeFormat.kt`, `ImportUndoActions.kt`, `Architecture (`app/src/main/java/com/karelisio/kalisto/`)`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `KalistoRepository` (e.g. with `.repo()` and `.repo()`) actually correct?**
  _`KalistoRepository` has 3 INFERRED edges - model-reasoned connections that need verification._
- **Should `env` be split into smaller, more focused modules?**
  _Cohesion score 0.04756871035940803 - nodes in this community are weakly interconnected._