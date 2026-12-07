# Graph Report - Kalisto  (2026-12-07)

## Corpus Check
- 192 files · ~196,798 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 56 file(s) not represented in the graph (top: .xml 48, (none) 2, .properties 2)
- WARNING: 56 of 250 files seen (22%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2488 nodes · 7971 edges · 122 communities (79 shown, 43 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 274 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `588775e4`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- WarmupMode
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
- CustomExo
- StatsScreen.kt
- Changelog
- .claude/CLAUDE.md
- gen_golden.mjs
- Clean
- ExchangeMapper
- CustomExoEditorContent
- PreferencesStore
- PlayerService.kt
- KalistoRepository
- UpdateManager
- SessionsScreen.kt
- SessionEditorScreen.kt
- TrackingViewModel
- SessionsViewModel.kt
- Confetti
- ExchangeMapper.kt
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
- PlayerEvent
- RemindersScreen
- KalistoApp
- AppSmokeTest.kt
- Kalisto — consignes pour Claude
- ReminderSettings
- SettingsScreen.kt
- NumberField
- ReviewAnswer
- pwa_source.mjs
- PlayerPhase
- PlayerState
- gen_player_golden.mjs
- LogRepositoryTest
- gen_pwa_fixture.mjs
- Body
- ReleaseInfo.kt
- gen_md_fixture.mjs
- .parse
- Log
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
- .render
- MainActivity.kt
- HealthConnectManager
- StatsSnapshot
- ExercisesScreen.kt
- Heatmap.kt
- Architecture (`app/src/main/java/com/karelisio/kalisto/`)
- Text
- ExerciseLibraryTest
- UpdateInstaller.kt
- BackupStore
- .compute
- PlayerFeedback.kt
- .suggest
- EquipmentScreen.kt
- SessionPlayer
- BeepSynth.kt
- gen_flex_golden.mjs
- Js
- RemindersScreen
- FlexGoldenTest
- SoundProfile
- PermissionsScreen
- Kalisto
- UtteranceProgressListener
- OnboardingPage
- WidgetLayout

## God Nodes (most connected - your core abstractions)
1. `Session` - 100 edges
2. `Log` - 82 edges
3. `KalistoRepository` - 77 edges
4. `AppData` - 70 edges
5. `SessionExo` - 66 edges
6. `ExoType` - 63 edges
7. `Text` - 61 edges
8. `Equipment` - 52 edges
9. `Exercise` - 51 edges
10. `PlayerEvent` - 50 edges

## Surprising Connections (you probably didn't know these)
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `AppContainer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/AppContainer.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `PlayerFeedback`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/player/PlayerFeedback.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `PlayerService`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/player/PlayerService.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `SessionPlayer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/player/SessionPlayer.kt
- `Choix d'implémentation` --references--> `SessionPlayer`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/kalisto/player/SessionPlayer.kt

## Import Cycles
- None detected.

## Communities (122 total, 43 thin omitted)

### Community 0 - "WarmupMode"
Cohesion: 0.16
Nodes (10): Flex, FlexCatalog, FlexCounts, FlexEntry, FlexKind, STRETCH, WARMUP, WarmupMode (+2 more)

### Community 1 - "AppVersion"
Cohesion: 0.18
Nodes (4): AppVersion, UpdatePolicy, AppVersionTest, UpdatePolicyTest

### Community 2 - "KalistoRoot.kt"
Cohesion: 0.05
Nodes (9): defersUpdateSheet(), isTopLevel(), KalistoRoot(), popFrom(), Provide(), ReminderNav, OpenSessions, StartSession (+1 more)

### Community 3 - "env"
Cohesion: 0.05
Nodes (39): name, runs-on, steps, timeout-minutes, concurrency, cancel-in-progress, group, APK (+31 more)

### Community 6 - ".parse"
Cohesion: 0.18
Nodes (3): JsonText, GoldenCleanTest, NativeExportRoundTripTest

### Community 7 - "PlayerViewModel"
Cohesion: 0.09
Nodes (9): Controls(), MissingContent(), NextLabel(), PlayerScreen(), RepCountField(), RequestNotificationPermissionOnce(), RunningContent(), semanticsLabel() (+1 more)

### Community 8 - "TopLevelDestination"
Cohesion: 0.19
Nodes (10): openTab(), CustomExoEditorRoute, PlayerRoute, SessionEditorRoute, TopLevelDestination, Exercises, Sessions, Settings (+2 more)

### Community 9 - "KalistoDao"
Cohesion: 0.10
Nodes (9): CustomExoEntity, LogEntity, LogExoEntity, LogWithExos, SessionEntity, SessionExoEntity, SessionWithExos, KalistoDao (+1 more)

### Community 10 - "KalistoWidget.kt"
Cohesion: 0.11
Nodes (6): KalistoWidget, KalistoWidgetReceiver, SessionCard(), startAction(), StreakBlock(), WidgetContent()

### Community 11 - "CustomExo"
Cohesion: 0.11
Nodes (3): DataStorage, RoomDataStorage, CustomExo

### Community 12 - "StatsScreen.kt"
Cohesion: 0.05
Nodes (7): CascadeItem(), CascadeTracker, rememberCascadeTracker(), AnimatedCheck(), MorphingEmoji(), MorphShape, PageIndicator()

### Community 13 - "Changelog"
Cohesion: 0.40
Nodes (4): 0.1.0, 0.2.0, 0.3.0, Changelog

### Community 18 - "gen_golden.mjs"
Cohesion: 0.11
Nodes (17): cases, cleanCases, code, ex(), GOLDEN_DIR, iconInputs, intInputs, logExo() (+9 more)

### Community 21 - "CustomExoEditorContent"
Cohesion: 0.14
Nodes (8): ExoBounds, AddField(), CustomExoEditorContent(), CustomExoEditorPreview(), CustomExoEditorScreen(), CustomExoEditorViewModel, CustomExoForm, CustomExoUiState

### Community 25 - "KalistoRepository"
Cohesion: 0.16
Nodes (3): KalistoRepository, Removed, AppData

### Community 26 - "UpdateManager"
Cohesion: 0.14
Nodes (12): ReleaseInfo, UpdateCheckResult, FAILED, UP_TO_DATE, UpdateManager, UpdateState, Available, Downloading (+4 more)

### Community 28 - "SessionsScreen.kt"
Cohesion: 0.12
Nodes (9): ResIcon(), sessionSharedKey(), WideButton(), SessionCard(), SessionsContent(), SessionsPreview(), SessionsScreen(), SwipeableSessionCard() (+1 more)

### Community 29 - "SessionEditorScreen.kt"
Cohesion: 0.08
Nodes (12): EquipmentKeys, DiscardChangesDialog(), EmptyState(), NumberEntryDialog(), Pill(), SectionTitle(), Stepper(), ExoEditorCard() (+4 more)

### Community 30 - "TrackingViewModel"
Cohesion: 0.14
Nodes (10): LogDates, LogEntryUi, LogExoStatus, Actual, Detailed, Done, Missed, LogHistory (+2 more)

### Community 31 - "SessionsViewModel.kt"
Cohesion: 0.14
Nodes (9): Session, SessionMath, exerciseIndex(), SessionCardUi, SessionsUiState, SessionsViewModel, SessionMathTest, Expected (+1 more)

### Community 32 - "Confetti"
Cohesion: 0.23
Nodes (3): Celebration(), Confetti, ConfettiTest

### Community 33 - "ExchangeMapper.kt"
Cohesion: 0.10
Nodes (9): Feeling, EASY, GOOD, HARD, ThemeMode, DARK, LIGHT, SYSTEM (+1 more)

### Community 36 - "KalistoMigrationTest"
Cohesion: 0.14
Nodes (3): EntityMapper, EntityMapperTest, KalistoMigrationTest

### Community 37 - "InMemoryStorage"
Cohesion: 0.25
Nodes (4): Settings, InMemoryBackup, InMemoryStorage, ImportRepositoryTest

### Community 38 - "ExercisePickerSheet"
Cohesion: 0.20
Nodes (6): Catalog, Group, Equipment, ExercisePickerSheet(), PickerRow(), CatalogTest

### Community 40 - "KalistoRepository.kt"
Cohesion: 0.27
Nodes (4): ImportMerge, ImportMode, MERGE, REPLACE

### Community 41 - "Exercise"
Cohesion: 0.18
Nodes (9): Exercise, toExercise(), ExerciseLibrary, FlexDefaults, FlexExo, FlexPlan, LibraryExo, LibraryFile (+1 more)

### Community 42 - "PlayerViewModel.kt"
Cohesion: 0.14
Nodes (5): ExerciseFilters, ExercisesUiState, ExercisesViewModel, LibraryUi, libraryUi()

### Community 43 - "EquipmentViewModel.kt"
Cohesion: 0.33
Nodes (5): allows(), owns(), EquipmentItemUi, EquipmentUiState, EquipmentViewModel

### Community 44 - "PlayerScreen"
Cohesion: 0.27
Nodes (7): StepHeader(), BigDigits(), MorphBadge(), PhaseColors, phaseColors(), RingCaption(), TimerRing()

### Community 45 - "SessionEditorContent"
Cohesion: 0.17
Nodes (7): DraftExo, EditorUiState, ExoField, REST, SETS, VALUE, SessionEditorViewModel

### Community 46 - "ExerciseRecordMapperTest.kt"
Cohesion: 0.26
Nodes (3): ExerciseRecordMapper, PhoneInfo, ExerciseRecordMapperTest

### Community 47 - "AppPermission.kt"
Cohesion: 0.22
Nodes (7): AppPermission, AppPermissions, PermissionRequest, HealthConnect, Runtime, SystemSettings, openSettings()

### Community 49 - "PlayerEvent"
Cohesion: 0.07
Nodes (19): Countdown, PlayerEngine, PlayerEvent, CountdownBeep, CountdownEnded, ExerciseStarted, FlexStarted, LastSet (+11 more)

### Community 50 - "RemindersScreen"
Cohesion: 0.16
Nodes (3): Reminders, RemindersUi, RemindersViewModel

### Community 53 - "Kalisto — consignes pour Claude"
Cohesion: 0.29
Nodes (6): Commandes, Format d'échange (PWA web `main` + appli Android `material-design`, la référence), graphify, Kalisto — consignes pour Claude, Standards, Versions et release

### Community 54 - "ReminderSettings"
Cohesion: 0.13
Nodes (4): ReminderSchedule, ReminderSettings, ReminderScheduler, ReminderScheduleTest

### Community 55 - "SettingsScreen.kt"
Cohesion: 0.10
Nodes (19): GroupPosition, First, Last, Middle, Single, SettingsGroup(), SettingsRow(), SwitchRow() (+11 more)

### Community 56 - "NumberField"
Cohesion: 0.50
Nodes (4): NumberField, REST, SETS, VALUE

### Community 57 - "ReviewAnswer"
Cohesion: 0.22
Nodes (3): ReviewAnswer, SessionReview, SessionReviewTest

### Community 58 - "pwa_source.mjs"
Cohesion: 0.20
Nodes (14): all, checkCount(), fail(), mainLibrary(), mdLibrary(), plain(), target, evalInVm() (+6 more)

### Community 59 - "PlayerPhase"
Cohesion: 0.50
Nodes (4): PlayerPhase, FINISHED, REST, WORK

### Community 60 - "PlayerState"
Cohesion: 0.13
Nodes (9): PlayerState, PlayerSteps, PlayerEffects, PlayerUi, Loading, Missing, Review, Running (+1 more)

### Community 61 - "gen_player_golden.mjs"
Cohesion: 0.18
Nodes (11): advanceRecording(), autoRun(), html, makeRecorder(), OUT, pwa, result, REVIEW_ANSWERS (+3 more)

### Community 63 - "gen_pwa_fixture.mjs"
Cohesion: 0.18
Nodes (6): { chromium }, FIXTURES, root, server, T0, TYPES

### Community 64 - "Body"
Cohesion: 0.52
Nodes (6): Body(), Buttons(), ChangelogText(), Header(), UpdateSheet(), UpdateSheetActions

### Community 66 - "ReleaseInfo.kt"
Cohesion: 0.28
Nodes (3): ReleaseAsset, ReleaseParser, ReleaseParserTest

### Community 67 - "gen_md_fixture.mjs"
Cohesion: 0.12
Nodes (11): { chromium }, FIXTURES, html, injectedData(), libExo(), md, root, server (+3 more)

### Community 68 - ".parse"
Cohesion: 0.13
Nodes (5): ImportIntents, IncomingIntent, ImportIntentsTest, PwaTransferE2ETest, ChromeIntent

### Community 69 - "Log"
Cohesion: 0.14
Nodes (9): ExoType, REPS, TIME, Log, LogExo, LogReview, SessionExo, TrackingPreview() (+1 more)

### Community 70 - "e2e_transfer.mjs"
Cohesion: 0.08
Nodes (14): { chromium }, EXPORT_KEYS, fixture, FIXTURES, LINK_RE, LS_KEYS, mainDir, MOBILE (+6 more)

### Community 71 - ".assertJsonEquals"
Cohesion: 0.19
Nodes (3): MdCompatTest, MdFixtureTest, PwaFixtureTest

### Community 72 - "HealthConnectManager.kt"
Cohesion: 0.14
Nodes (5): HealthAvailability, AVAILABLE, UNAVAILABLE, UPDATE_REQUIRED, WebApp

### Community 73 - "ExerciseTipsSheet.kt"
Cohesion: 0.15
Nodes (13): BadgeTone, Neutral, Primary, Secondary, Tertiary, EmojiBadge(), stableIndex(), toneColors() (+5 more)

### Community 74 - ".parse"
Cohesion: 0.26
Nodes (6): Changelog, ChangelogLine, Bullet, Heading, Paragraph, ChangelogTest

### Community 78 - "ImportViewModel.kt"
Cohesion: 0.12
Nodes (9): ImportInbox, ImportSource, Payload, ImportStep, Done, Sources, Working, ImportUiState (+1 more)

### Community 79 - "AppContainer.kt"
Cohesion: 0.12
Nodes (5): AppContainer, StatsViewModel, TrackingScreen(), TrackingUiState, TrackingViewModel

### Community 83 - "StatsScreen.kt"
Cohesion: 0.09
Nodes (12): AnimatedCount(), dayDescription(), DayLogRow(), DaySheet(), HeatmapGrid(), MuscleBars(), RecordsList(), recordValue() (+4 more)

### Community 84 - "gen_md_golden.mjs"
Cohesion: 0.12
Nodes (14): fullBody, GOLDEN_DIR, html, importCode, imported, md, native, nativeText (+6 more)

### Community 86 - "ReduceMotion.kt"
Cohesion: 0.08
Nodes (8): with(), ImportException, ImportReader, sharedSessionBounds(), ReduceMotion, rememberReduceMotion(), ContentObserver, ImportReaderTest

### Community 87 - "DataExport.kt"
Cohesion: 0.17
Nodes (3): DataExport, Uri, SettingsScreen()

### Community 88 - ".render"
Cohesion: 0.24
Nodes (3): BeepProfile, BeepSynth, BeepSynthTest

### Community 90 - "HealthConnectManager"
Cohesion: 0.18
Nodes (3): HealthConnectManager, rememberPermissionRequester(), HealthConnectRow()

### Community 91 - "StatsSnapshot"
Cohesion: 0.15
Nodes (8): ExerciseResolver, MuscleVolume, MuscleVolumes, PersonalRecord, PersonalRecords, DatedLog, StatsSnapshot, Streak

### Community 92 - "ExercisesScreen.kt"
Cohesion: 0.08
Nodes (9): CategoryChips(), checkIcon(), ExerciseBadges(), SearchField(), CategoryHeader(), ExerciseRow(), ExercisesContent(), ExercisesPreview() (+1 more)

### Community 93 - "Heatmap.kt"
Cohesion: 0.32
Nodes (5): Heatmap, HeatmapDay, Heatmaps, MonthLabel, WeekCount

### Community 94 - "Architecture (`app/src/main/java/com/karelisio/kalisto/`)"
Cohesion: 0.22
Nodes (5): KalistoApp, ReminderBootReceiver, ReminderReceiver, KalistoWidgets, Architecture (`app/src/main/java/com/karelisio/kalisto/`)

### Community 95 - "Text"
Cohesion: 0.17
Nodes (19): Text, CounterTile(), CountField(), FeelingCard(), ProgressionCard(), ReviewContent(), ReviewExoCard(), ReviewHeader() (+11 more)

### Community 99 - ".compute"
Cohesion: 0.24
Nodes (5): Stats, Streaks, WidgetData, WidgetSession, WidgetDataTest

### Community 101 - ".suggest"
Cohesion: 0.35
Nodes (3): Progression, ProgressionSuggestion, ProgressionTest

### Community 102 - "EquipmentScreen.kt"
Cohesion: 0.22
Nodes (8): HealthPermissionsRationaleActivity, BackButton(), groupPosition(), EquipmentContent(), equipmentEmoji(), EquipmentPreview(), EquipmentScreen(), KalistoTheme()

### Community 106 - "BeepSynth.kt"
Cohesion: 0.15
Nodes (6): Beeps, Tone, Waveform, SINE, SQUARE, TRIANGLE

### Community 108 - "gen_flex_golden.mjs"
Cohesion: 0.14
Nodes (13): cards, cases, code, estimate, extra, GOLDEN_DIR, html, md (+5 more)

### Community 110 - "RemindersScreen"
Cohesion: 0.18
Nodes (6): OnboardingScreen(), PageLayout(), read(), rememberPermissionStatus(), PermissionHint(), RemindersScreen()

### Community 112 - "SoundProfile"
Cohesion: 0.29
Nodes (6): SoundProfile, CLASSIC, HIGH, LOW, SHARP, SOFT

### Community 113 - "PermissionsScreen"
Cohesion: 0.47
Nodes (3): GrantedStatus(), PermissionCard(), PermissionsScreen()

### Community 114 - "Kalisto"
Cohesion: 0.33
Nodes (5): Choix d'implémentation, Fonctionnalités, Installation (proches), Kalisto, Étapes manuelles

### Community 116 - "OnboardingPage"
Cohesion: 0.40
Nodes (5): OnboardingPage, Permission, Ready, WebApp, Welcome

### Community 117 - "WidgetLayout"
Cohesion: 0.40
Nodes (4): WidgetLayout, LARGE, MEDIUM, SMALL

## Knowledge Gaps
- **72 isolated node(s):** `REPS`, `TIME`, `WARMUP`, `STRETCH`, `EASY` (+67 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 487 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **43 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Log` connect `Log` to `WarmupMode`, `ExoType`, `KalistoWidget.kt`, `CustomExo`, `ExchangeMapper`, `PlayerService.kt`, `KalistoRepository`, `SessionsScreen.kt`, `TrackingViewModel`, `ExchangeMapper.kt`, `KalistoMigrationTest`, `InMemoryStorage`, `KalistoRepository.kt`, `PlayerViewModel.kt`, `ExerciseRecordMapperTest.kt`, `ReminderSettings`, `ReviewAnswer`, `LogRepositoryTest`, `HealthConnectManager.kt`, `.compute`, `AppContainer.kt`, `ExchangeFormat.kt`, `StatsSnapshot`, `Architecture (`app/src/main/java/com/karelisio/kalisto/`)`, `.compute`, `PlayerFeedback.kt`, `.suggest`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `Session` (e.g. with `.`formule - repos du dernier exercice retire, arrondi JS demi vers le haut`()` and `.`muscles - union ordonnee, exercices perso inclus, libId inconnu ignore`()`) actually correct?**
  _`Session` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `REPS`, `TIME`, `WARMUP` to the rest of the system?**
  _72 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `KalistoRoot.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05272895467160037 - nodes in this community are weakly interconnected._
- **Why does `KalistoRepository` connect `KalistoRepository` to `ExoType`, `PlayerViewModel`, `CustomExo`, `Clean`, `CustomExoEditorContent`, `SessionsViewModel.kt`, `InMemoryStorage`, `ExercisePickerSheet`, `EditRepositoryTest`, `KalistoRepository.kt`, `Exercise`, `PlayerViewModel.kt`, `EquipmentViewModel.kt`, `SessionEditorContent`, `RemindersScreen`, `LogRepositoryTest`, `Log`, `SettingsViewModel`, `ImportViewModel.kt`, `AppContainer.kt`, `ExchangeFormat.kt`, `ImportUndoActions.kt`, `Architecture (`app/src/main/java/com/karelisio/kalisto/`)`, `BackupStore`?**
  _High betweenness centrality (0.071) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `KalistoRepository` (e.g. with `.repo()` and `.repo()`) actually correct?**
  _`KalistoRepository` has 3 INFERRED edges - model-reasoned connections that need verification._
- **Should `env` be split into smaller, more focused modules?**
  _Cohesion score 0.04756871035940803 - nodes in this community are weakly interconnected._