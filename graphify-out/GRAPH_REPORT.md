# Graph Report - Kalisto  (2026-12-07)

## Corpus Check
- 181 files · ~123,768 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 56 file(s) not represented in the graph (top: .xml 48, (none) 2, .properties 2)
- WARNING: 56 of 239 files seen (23%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2308 nodes · 7286 edges · 106 communities (66 shown, 40 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 236 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `be637dc3`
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
- UpdateManager
- SessionsScreen.kt
- SessionEditorScreen.kt
- TrackingViewModel
- SessionsViewModel.kt
- Confetti
- LogExo
- PlayerScreen.kt
- CleanRulesTest
- KalistoMigrationTest
- InMemoryStorage
- ExercisePickerSheet
- EditRepositoryTest
- KalistoRepository.kt
- Exercise
- PlayerViewModel.kt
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
- SettingsScreen.kt
- NumberField
- StatsScreen
- pwa_source.mjs
- PlayerState
- SessionPlayer
- gen_player_golden.mjs
- LogRepositoryTest
- gen_pwa_fixture.mjs
- Body
- ReleaseInfo.kt
- gen_md_fixture.mjs
- .parse
- ReminderScheduler.kt
- e2e_transfer.mjs
- .assertJsonEquals
- HealthConnectManager.kt
- ExerciseTipsSheet.kt
- .parse
- .compute
- AppPermission.kt
- SettingsViewModel
- ImportViewModel.kt
- AppContainer.kt
- ExchangeFormat.kt
- ImportUndoActions.kt
- Replay
- StatsScreen.kt
- gen_md_golden.mjs
- ReduceMotion.kt
- DataExport.kt
- KalistoRoot
- MainActivity.kt
- ImportException
- StatsSnapshot
- ExercisesViewModel
- Heatmap.kt
- Architecture (`app/src/main/java/com/karelisio/kalisto/`)
- Text
- ExerciseLibraryTest
- GitHubReleases.kt
- BackupStore
- ImportSource
- UpdateInstaller.kt
- activitynotfoundexception
- .flatten

## God Nodes (most connected - your core abstractions)
1. `Session` - 91 edges
2. `Log` - 80 edges
3. `KalistoRepository` - 77 edges
4. `AppData` - 70 edges
5. `ExoType` - 59 edges
6. `SessionExo` - 54 edges
7. `Text` - 53 edges
8. `Exercise` - 46 edges
9. `LogExo` - 43 edges
10. `CustomExo` - 42 edges

## Surprising Connections (you probably didn't know these)
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `KalistoRepository`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/data/KalistoRepository.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `Clean`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/exchange/Clean.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `KalistoMigrationTest`  [INFERRED]
  CLAUDE.md → app/src/test/java/com/karelisio/kalisto/data/db/KalistoMigrationTest.kt
- `Choix d'implémentation` --references--> `KalistoMigrationTest`  [INFERRED]
  README.md → app/src/test/java/com/karelisio/kalisto/data/db/KalistoMigrationTest.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `LogDates`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/domain/LogDates.kt

## Import Cycles
- None detected.

## Communities (106 total, 40 thin omitted)

### Community 0 - "PlayerEvent"
Cohesion: 0.22
Nodes (7): PlayerEngine, PlayerEvent, CountdownEnded, ExerciseStarted, LastSet, SessionFinished, SetCompleted

### Community 1 - "AppVersion"
Cohesion: 0.18
Nodes (4): AppVersion, UpdatePolicy, AppVersionTest, UpdatePolicyTest

### Community 3 - "env"
Cohesion: 0.05
Nodes (39): name, runs-on, steps, timeout-minutes, concurrency, cancel-in-progress, group, APK (+31 more)

### Community 4 - "ExoType"
Cohesion: 0.09
Nodes (5): ExoType, REPS, TIME, SessionExo, TestSupport

### Community 6 - ".parse"
Cohesion: 0.16
Nodes (3): GoldenCleanTest, MdCompatTest, NativeExportRoundTripTest

### Community 7 - "PlayerViewModel"
Cohesion: 0.06
Nodes (15): LogDates, Progression, ProgressionSuggestion, ReviewAnswer, SessionReview, Controls(), semanticsLabel(), PlayerUi (+7 more)

### Community 8 - "TopLevelDestination"
Cohesion: 0.19
Nodes (10): openTab(), CustomExoEditorRoute, PlayerRoute, SessionEditorRoute, TopLevelDestination, Exercises, Sessions, Settings (+2 more)

### Community 9 - "KalistoDao"
Cohesion: 0.10
Nodes (9): CustomExoEntity, LogEntity, LogExoEntity, LogWithExos, SessionEntity, SessionExoEntity, SessionWithExos, KalistoDao (+1 more)

### Community 10 - "KalistoWidget.kt"
Cohesion: 0.06
Nodes (20): Stats, KalistoWidget, KalistoWidgetReceiver, KalistoWidgets, SessionCard(), startAction(), StreakBlock(), WidgetContent() (+12 more)

### Community 12 - "StatsScreen.kt"
Cohesion: 0.05
Nodes (6): AnimatedCheck(), MorphingEmoji(), MorphShape, PageIndicator(), OnboardingScreen(), PageLayout()

### Community 13 - "Changelog"
Cohesion: 0.40
Nodes (4): 0.1.0, 0.2.0, 0.3.0, Changelog

### Community 18 - "gen_golden.mjs"
Cohesion: 0.11
Nodes (17): cases, cleanCases, code, ex(), GOLDEN_DIR, iconInputs, intInputs, logExo() (+9 more)

### Community 21 - "CustomExoEditorContent"
Cohesion: 0.13
Nodes (8): ExoBounds, AddField(), CustomExoEditorContent(), CustomExoEditorPreview(), CustomExoEditorScreen(), CustomExoEditorViewModel, CustomExoForm, CustomExoUiState

### Community 25 - "AppData"
Cohesion: 0.11
Nodes (8): DataStorage, KalistoRepository, Removed, RoomDataStorage, AppData, CustomExo, Log, Session

### Community 26 - "UpdateManager"
Cohesion: 0.12
Nodes (12): ReleaseInfo, UpdateCheckResult, FAILED, UP_TO_DATE, UpdateManager, UpdateState, Available, Downloading (+4 more)

### Community 28 - "SessionsScreen.kt"
Cohesion: 0.08
Nodes (14): CascadeItem(), CascadeTracker, rememberCascadeTracker(), EmptyState(), CategoryHeader(), ExerciseRow(), ExercisesContent(), ExercisesPreview() (+6 more)

### Community 29 - "SessionEditorScreen.kt"
Cohesion: 0.07
Nodes (10): DiscardChangesDialog(), NumberEntryDialog(), ResIcon(), SectionTitle(), Stepper(), CategoryChips(), checkIcon(), ExerciseBadges() (+2 more)

### Community 30 - "TrackingViewModel"
Cohesion: 0.08
Nodes (20): LogEntryUi, LogExoStatus, Actual, Detailed, Done, Missed, LogHistory, LogMonthGroup (+12 more)

### Community 31 - "SessionsViewModel.kt"
Cohesion: 0.17
Nodes (7): SessionMath, exerciseIndex(), SessionCardUi, SessionsUiState, SessionsViewModel, SessionMathTest, Expected

### Community 32 - "Confetti"
Cohesion: 0.16
Nodes (3): Celebration(), Confetti, ConfettiTest

### Community 33 - "LogExo"
Cohesion: 0.07
Nodes (21): Feeling, EASY, GOOD, HARD, LogExo, LogReview, SoundProfile, CLASSIC (+13 more)

### Community 34 - "PlayerScreen.kt"
Cohesion: 0.09
Nodes (3): HealthPermissionsRationaleActivity, BackButton(), pageTransition()

### Community 36 - "KalistoMigrationTest"
Cohesion: 0.12
Nodes (3): EntityMapper, EntityMapperTest, KalistoMigrationTest

### Community 37 - "InMemoryStorage"
Cohesion: 0.21
Nodes (5): Equipment, Settings, InMemoryBackup, InMemoryStorage, ImportRepositoryTest

### Community 38 - "ExercisePickerSheet"
Cohesion: 0.19
Nodes (5): Catalog, Group, ExercisePickerSheet(), PickerRow(), CatalogTest

### Community 40 - "KalistoRepository.kt"
Cohesion: 0.33
Nodes (4): ImportMerge, ImportMode, MERGE, REPLACE

### Community 41 - "Exercise"
Cohesion: 0.24
Nodes (9): Exercise, toExercise(), ExerciseLibrary, FlexDefaults, FlexExo, FlexPlan, LibraryExo, LibraryFile (+1 more)

### Community 43 - "EquipmentViewModel.kt"
Cohesion: 0.31
Nodes (6): allows(), owns(), with(), EquipmentItemUi, EquipmentUiState, EquipmentViewModel

### Community 44 - "PlayerScreen"
Cohesion: 0.21
Nodes (11): MissingContent(), NextLabel(), PlayerScreen(), RequestNotificationPermissionOnce(), RunningContent(), StepHeader(), BigDigits(), MorphBadge() (+3 more)

### Community 45 - "SessionEditorContent"
Cohesion: 0.13
Nodes (12): NumberEdit, SessionEditorContent(), SessionEditorPreview(), SessionEditorScreen(), DraftExo, EditorUiState, ExoField, REST (+4 more)

### Community 46 - "ExerciseRecordMapperTest.kt"
Cohesion: 0.26
Nodes (3): ExerciseRecordMapper, PhoneInfo, ExerciseRecordMapperTest

### Community 47 - "AppPermission.kt"
Cohesion: 0.11
Nodes (16): AppPermission, AppPermissions, PermissionRequest, HealthConnect, Runtime, SystemSettings, OnboardingPage, Permission (+8 more)

### Community 49 - "PlayerEngineTest"
Cohesion: 0.26
Nodes (3): CountdownBeep, RestStarted, PlayerEngineTest

### Community 50 - "RemindersScreen"
Cohesion: 0.16
Nodes (5): ReminderSchedule, PermissionHint(), RemindersScreen(), RemindersUi, RemindersViewModel

### Community 53 - "Kalisto — consignes pour Claude"
Cohesion: 0.29
Nodes (6): Commandes, Format d'échange (PWA web `main` + appli Android `material-design`, la référence), graphify, Kalisto — consignes pour Claude, Standards, Versions et release

### Community 55 - "SettingsScreen.kt"
Cohesion: 0.10
Nodes (20): GroupPosition, groupPosition(), First, Last, Middle, Single, SettingsGroup(), SettingsRow() (+12 more)

### Community 56 - "NumberField"
Cohesion: 0.50
Nodes (4): NumberField, REST, SETS, VALUE

### Community 57 - "StatsScreen"
Cohesion: 0.22
Nodes (13): PersonalRecord, AnimatedCount(), dayDescription(), DayLogRow(), DaySheet(), HeatmapGrid(), MuscleBars(), RecordsList() (+5 more)

### Community 58 - "pwa_source.mjs"
Cohesion: 0.17
Nodes (16): all, checkCount(), fail(), mainLibrary(), mdLibrary(), plain(), target, evalInVm() (+8 more)

### Community 59 - "PlayerState"
Cohesion: 0.21
Nodes (6): Countdown, PlayerPhase, FINISHED, REST, WORK, PlayerState

### Community 60 - "SessionPlayer"
Cohesion: 0.16
Nodes (4): PlayerEffects, SessionPlayer, SessionPlayerTest, Recorder

### Community 61 - "gen_player_golden.mjs"
Cohesion: 0.18
Nodes (11): advanceRecording(), autoRun(), html, makeRecorder(), OUT, pwa, result, REVIEW_ANSWERS (+3 more)

### Community 63 - "gen_pwa_fixture.mjs"
Cohesion: 0.18
Nodes (7): { chromium }, FIXTURES, root, server, T0, TYPES, REPO_ROOT

### Community 64 - "Body"
Cohesion: 0.52
Nodes (6): Body(), Buttons(), ChangelogText(), Header(), UpdateSheet(), UpdateSheetActions

### Community 66 - "ReleaseInfo.kt"
Cohesion: 0.22
Nodes (3): ReleaseAsset, ReleaseParser, ReleaseParserTest

### Community 67 - "gen_md_fixture.mjs"
Cohesion: 0.13
Nodes (10): { chromium }, FIXTURES, html, injectedData(), libExo(), md, root, server (+2 more)

### Community 68 - ".parse"
Cohesion: 0.18
Nodes (3): ImportIntents, IncomingIntent, ImportIntentsTest

### Community 70 - "e2e_transfer.mjs"
Cohesion: 0.08
Nodes (14): { chromium }, EXPORT_KEYS, fixture, FIXTURES, LINK_RE, LS_KEYS, mainDir, MOBILE (+6 more)

### Community 71 - ".assertJsonEquals"
Cohesion: 0.12
Nodes (4): MdFixtureTest, PwaFixtureTest, PwaTransferE2ETest, ChromeIntent

### Community 72 - "HealthConnectManager.kt"
Cohesion: 0.12
Nodes (4): HealthAvailability, AVAILABLE, UNAVAILABLE, UPDATE_REQUIRED

### Community 73 - "ExerciseTipsSheet.kt"
Cohesion: 0.14
Nodes (16): EquipmentKeys, Pill(), BadgeTone, Neutral, Primary, Secondary, Tertiary, EmojiBadge() (+8 more)

### Community 74 - ".parse"
Cohesion: 0.26
Nodes (6): Changelog, ChangelogLine, Bullet, Heading, Paragraph, ChangelogTest

### Community 75 - ".compute"
Cohesion: 0.23
Nodes (3): Streak, Streaks, StatsTest

### Community 78 - "ImportViewModel.kt"
Cohesion: 0.14
Nodes (11): Caption(), DoneContent(), ImportScreen(), PreviewContent(), SourcesContent(), ImportStep, Done, Sources (+3 more)

### Community 79 - "AppContainer.kt"
Cohesion: 0.15
Nodes (4): AppContainer, HealthConnectManager, ImportReader, Architecture (`app/src/main/java/com/karelisio/kalisto/`)

### Community 80 - "ExchangeFormat.kt"
Cohesion: 0.18
Nodes (3): ExchangeFormat, ImportPreview, Js

### Community 83 - "StatsScreen.kt"
Cohesion: 0.07
Nodes (3): read(), rememberPermissionStatus(), HealthConnectRow()

### Community 84 - "gen_md_golden.mjs"
Cohesion: 0.14
Nodes (13): fullBody, GOLDEN_DIR, html, importCode, imported, md, native, nativeText (+5 more)

### Community 86 - "ReduceMotion.kt"
Cohesion: 0.12
Nodes (4): sharedSessionBounds(), ReduceMotion, rememberReduceMotion(), ContentObserver

### Community 88 - "KalistoRoot"
Cohesion: 0.17
Nodes (8): defersUpdateSheet(), isTopLevel(), KalistoRoot(), Provide(), ReminderNav, OpenSessions, StartSession, slides()

### Community 91 - "StatsSnapshot"
Cohesion: 0.26
Nodes (6): ExerciseResolver, MuscleVolume, MuscleVolumes, PersonalRecords, DatedLog, StatsSnapshot

### Community 92 - "ExercisesViewModel"
Cohesion: 0.21
Nodes (4): ExercisesScreen(), ExerciseFilters, ExercisesUiState, ExercisesViewModel

### Community 93 - "Heatmap.kt"
Cohesion: 0.35
Nodes (5): Heatmap, HeatmapDay, Heatmaps, MonthLabel, WeekCount

### Community 94 - "Architecture (`app/src/main/java/com/karelisio/kalisto/`)"
Cohesion: 0.24
Nodes (3): KalistoApp, ReminderBootReceiver, ReminderReceiver

### Community 95 - "Text"
Cohesion: 0.49
Nodes (7): Text, CounterTile(), CountField(), ProgressionCard(), ReviewContent(), ReviewExoCard(), ReviewHeader()

### Community 100 - "ImportSource"
Cohesion: 0.36
Nodes (3): ImportInbox, ImportSource, Payload

## Knowledge Gaps
- **65 isolated node(s):** `REPS`, `TIME`, `EASY`, `GOOD`, `HARD` (+60 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 459 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **40 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Session` connect `AppData` to `ExoType`, `PlayerViewModel`, `KalistoWidget.kt`, `ExchangeMapper`, `SessionsScreen.kt`, `SessionsViewModel.kt`, `LogExo`, `KalistoMigrationTest`, `InMemoryStorage`, `EditRepositoryTest`, `KalistoRepository.kt`, `Exercise`, `PlayerViewModel.kt`, `SessionEditorContent`, `PlayerEngineTest`, `RemindersScreen`, `PlayerState`, `SessionPlayer`, `.compute`, `AppPermission.kt`, `Replay`, `StatsSnapshot`, `.flatten`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `Session` (e.g. with `.`formule - repos du dernier exercice retire, arrondi JS demi vers le haut`()` and `.`muscles - union ordonnee, exercices perso inclus, libId inconnu ignore`()`) actually correct?**
  _`Session` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `REPS`, `TIME`, `EASY` to the rest of the system?**
  _65 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `KalistoRoot.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.058823529411764705 - nodes in this community are weakly interconnected._
- **Why does `Log` connect `AppData` to `ExoType`, `PlayerViewModel`, `KalistoWidget.kt`, `ExchangeMapper`, `PlayerService.kt`, `SessionsScreen.kt`, `TrackingViewModel`, `LogExo`, `KalistoMigrationTest`, `InMemoryStorage`, `KalistoRepository.kt`, `PlayerViewModel.kt`, `ExerciseRecordMapperTest.kt`, `RemindersScreen`, `LogRepositoryTest`, `HealthConnectManager.kt`, `.compute`, `StatsSnapshot`, `Architecture (`app/src/main/java/com/karelisio/kalisto/`)`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `KalistoRepository` (e.g. with `.repo()` and `.repo()`) actually correct?**
  _`KalistoRepository` has 3 INFERRED edges - model-reasoned connections that need verification._
- **Should `env` be split into smaller, more focused modules?**
  _Cohesion score 0.04756871035940803 - nodes in this community are weakly interconnected._