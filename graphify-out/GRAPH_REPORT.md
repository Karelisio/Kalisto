# Graph Report - Kalisto  (2026-12-07)

## Corpus Check
- 202 files · ~205,435 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 56 file(s) not represented in the graph (top: .xml 48, (none) 2, .properties 2)
- WARNING: 56 of 261 files seen (21%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2620 nodes · 8456 edges · 121 communities (67 shown, 54 thin omitted)
- Extraction: 96% EXTRACTED · 4% INFERRED · 0% AMBIGUOUS · INFERRED: 321 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `971b220e`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- WarmupMode
- AppVersion
- KalistoRoot.kt
- env
- ExoType
- PlayerFeedback
- e2e_md_transfer.mjs
- PlayerViewModel
- TopLevelDestination
- KalistoDao
- KalistoWidget.kt
- .`lien kalisto de material-design - URI seule - import puis export sans perte`
- StatsScreen.kt
- Changelog
- CopyChangelogAsset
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
- exerciseIndex
- Confetti
- TrackingContent
- PlayerScreen.kt
- OnboardingScreen.kt
- KalistoMigrationTest
- InMemoryStorage
- Equipment
- EditRepositoryTest
- KalistoRepository.kt
- Exercise
- PlayerViewModel.kt
- EquipmentViewModel.kt
- PlayerScreen
- Catalog
- EntityMapper.kt
- AppPermission.kt
- PlayerNotifications.kt
- PlayerEvent
- RemindersViewModel.kt
- AppContainer.kt
- AppSmokeTest.kt
- PlayerViewModel.kt
- ReminderSettings
- SettingsScreen.kt
- NumberField
- Architecture (`app/src/main/java/com/karelisio/kalisto/`)
- pwa_source.mjs
- Reminders
- Exercise
- gen_player_golden.mjs
- LogRepositoryTest
- gen_pwa_fixture.mjs
- Body
- ReleaseInfo.kt
- gen_md_fixture.mjs
- .parse
- LogExo
- e2e_transfer.mjs
- .assertJsonEquals
- activitynotfoundexception
- SessionEditorViewModel
- PlayerScreen
- .compute
- AppPermission.kt
- SettingsViewModel
- ImportViewModel.kt
- TrackingViewModel.kt
- .compute
- ImportUndoActions.kt
- Replay
- EmojiBadge
- gen_md_golden.mjs
- ReduceMotion.kt
- DataExport.kt
- .render
- MainActivity.kt
- HealthConnectManager
- TransferFlowTest
- ImportIntents
- Architecture (`app/src/main/java/com/karelisio/kalisto/`)
- ReminderNotifications
- ExerciseLibraryTest
- ImportSource
- BackupStore
- SessionsViewModel
- PlayerFeedback.kt
- .suggest
- Kalisto
- SessionPlayer
- BeepSynth.kt
- PlayerEngineMdTest.kt
- gen_flex_golden.mjs
- WidgetLayout
- PlayerScreen.kt
- FlexGoldenTest
- SoundProfile
- PermissionsScreen
- UtteranceProgressListener
- OnboardingPage
- MoveSessionTest

## God Nodes (most connected - your core abstractions)
1. `Session` - 106 edges
2. `Log` - 82 edges
3. `KalistoRepository` - 81 edges
4. `Text` - 79 edges
5. `AppData` - 73 edges
6. `ExoType` - 69 edges
7. `SessionExo` - 69 edges
8. `Exercise` - 61 edges
9. `Equipment` - 57 edges
10. `PlayerEvent` - 50 edges

## Surprising Connections (you probably didn't know these)
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `KalistoWidget`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/widget/KalistoWidget.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `WidgetData`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/widget/WidgetData.kt
- `Choix d'implémentation` --references--> `WidgetData`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/kalisto/widget/WidgetData.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `SessionPlayer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/player/SessionPlayer.kt
- `Choix d'implémentation` --references--> `SessionPlayer`  [INFERRED]
  README.md → app/src/main/java/com/karelisio/kalisto/player/SessionPlayer.kt

## Import Cycles
- None detected.

## Communities (121 total, 54 thin omitted)

### Community 0 - "WarmupMode"
Cohesion: 0.24
Nodes (7): Flex, FlexCatalog, FlexCounts, FlexEntry, WarmupMode, LONG, SHORT

### Community 1 - "AppVersion"
Cohesion: 0.18
Nodes (4): AppVersion, UpdatePolicy, AppVersionTest, UpdatePolicyTest

### Community 2 - "KalistoRoot.kt"
Cohesion: 0.05
Nodes (9): defersUpdateSheet(), isTopLevel(), KalistoRoot(), popFrom(), Provide(), ReminderNav, OpenSessions, StartSession (+1 more)

### Community 3 - "env"
Cohesion: 0.05
Nodes (39): name, runs-on, steps, timeout-minutes, concurrency, cancel-in-progress, group, APK (+31 more)

### Community 6 - "e2e_md_transfer.mjs"
Cohesion: 0.08
Nodes (19): afterStartup(), capacitorStub(), { chromium }, EXPORT_KEYS, fixture, FIXTURES, html, INTENT_RE (+11 more)

### Community 7 - "PlayerViewModel"
Cohesion: 0.10
Nodes (8): Controls(), PlayerUi, Loading, Missing, OnlyLunges, Review, Running, PlayerViewModel

### Community 8 - "TopLevelDestination"
Cohesion: 0.19
Nodes (10): openTab(), CustomExoEditorRoute, PlayerRoute, SessionEditorRoute, TopLevelDestination, Exercises, Sessions, Settings (+2 more)

### Community 9 - "KalistoDao"
Cohesion: 0.10
Nodes (9): CustomExoEntity, LogEntity, LogExoEntity, LogWithExos, SessionEntity, SessionExoEntity, SessionWithExos, KalistoDao (+1 more)

### Community 10 - "KalistoWidget.kt"
Cohesion: 0.12
Nodes (6): KalistoWidget, KalistoWidgetReceiver, SessionCard(), startAction(), StreakBlock(), WidgetContent()

### Community 13 - "Changelog"
Cohesion: 0.40
Nodes (4): 0.1.0, 0.2.0, 0.3.0, Changelog

### Community 18 - "gen_golden.mjs"
Cohesion: 0.11
Nodes (17): cases, cleanCases, code, ex(), GOLDEN_DIR, iconInputs, intInputs, logExo() (+9 more)

### Community 19 - "Clean"
Cohesion: 0.06
Nodes (7): Clean, ExchangeFormat, Js, JsonText, CleanRulesTest, GoldenCleanTest, NativeExportRoundTripTest

### Community 21 - "CustomExoEditorContent"
Cohesion: 0.11
Nodes (10): ExoBounds, AddField(), CustomExoEditorContent(), CustomExoEditorPreview(), CustomExoEditorScreen(), CustomExoEditorViewModel, CustomExoForm, CustomExoUiState (+2 more)

### Community 25 - "KalistoRepository"
Cohesion: 0.16
Nodes (3): KalistoRepository, Removed, AppData

### Community 26 - "UpdateManager"
Cohesion: 0.14
Nodes (12): ReleaseInfo, UpdateCheckResult, FAILED, UP_TO_DATE, UpdateManager, UpdateState, Available, Downloading (+4 more)

### Community 28 - "SessionsScreen.kt"
Cohesion: 0.08
Nodes (17): Lock, EQUIPMENT, LUNGE, CascadeItem(), CascadeTracker, rememberCascadeTracker(), lockEmoji(), CategoryHeader() (+9 more)

### Community 29 - "SessionEditorScreen.kt"
Cohesion: 0.07
Nodes (25): DiscardChangesDialog(), EmptyState(), NumberEntryDialog(), Pill(), ResIcon(), SectionTitle(), Stepper(), CategoryChips() (+17 more)

### Community 30 - "TrackingViewModel"
Cohesion: 0.19
Nodes (7): LogExoStatus, Actual, Detailed, Done, Missed, LogHistory, LogHistoryTest

### Community 31 - "exerciseIndex"
Cohesion: 0.22
Nodes (4): SessionMath, exerciseIndex(), SessionMathTest, Expected

### Community 32 - "Confetti"
Cohesion: 0.23
Nodes (3): Celebration(), Confetti, ConfettiTest

### Community 33 - "TrackingContent"
Cohesion: 0.18
Nodes (18): Text, CounterTile(), CountField(), FeelingCard(), ProgressionCard(), ReviewContent(), ReviewExoCard(), ReviewHeader() (+10 more)

### Community 35 - "OnboardingScreen.kt"
Cohesion: 0.14
Nodes (6): AnimatedCheck(), MorphingEmoji(), PageIndicator(), OnboardingScreen(), PageLayout(), pageTransition()

### Community 36 - "KalistoMigrationTest"
Cohesion: 0.10
Nodes (8): DataStorage, EntityMapper, RoomDataStorage, CustomExo, Session, applyOrder(), KalistoMigrationTest, SessionPlayerTest

### Community 37 - "InMemoryStorage"
Cohesion: 0.27
Nodes (4): Settings, InMemoryBackup, InMemoryStorage, ImportRepositoryTest

### Community 40 - "KalistoRepository.kt"
Cohesion: 0.22
Nodes (4): ImportMerge, ImportMode, MERGE, REPLACE

### Community 41 - "Exercise"
Cohesion: 0.29
Nodes (7): ExerciseLibrary, FlexDefaults, FlexExo, FlexPlan, LibraryExo, LibraryFile, SoundProfileSpec

### Community 42 - "PlayerViewModel.kt"
Cohesion: 0.21
Nodes (4): ExercisesScreen(), ExerciseFilters, ExercisesUiState, ExercisesViewModel

### Community 43 - "EquipmentViewModel.kt"
Cohesion: 0.31
Nodes (6): allows(), owns(), with(), EquipmentItemUi, EquipmentUiState, EquipmentViewModel

### Community 44 - "PlayerScreen"
Cohesion: 0.31
Nodes (7): StepHeader(), BigDigits(), MorphBadge(), PhaseColors, phaseColors(), RingCaption(), TimerRing()

### Community 45 - "Catalog"
Cohesion: 0.15
Nodes (9): Catalog, Group, PickerGroup, LibTab, EXOS, STRETCH, WARMUP, ExercisesPreview() (+1 more)

### Community 46 - "EntityMapper.kt"
Cohesion: 0.06
Nodes (12): LogDates, Log, ExerciseResolver, MuscleVolumes, Stats, ExerciseRecordMapper, PhoneInfo, ReminderSchedule (+4 more)

### Community 47 - "AppPermission.kt"
Cohesion: 0.20
Nodes (8): AppPermission, AppPermissions, PermissionRequest, HealthConnect, Runtime, SystemSettings, openSettings(), rememberPermissionRequester()

### Community 49 - "PlayerEvent"
Cohesion: 0.05
Nodes (27): Countdown, PlayerEngine, PlayerEvent, CountdownBeep, CountdownEnded, ExerciseStarted, FlexStarted, LastSet (+19 more)

### Community 55 - "SettingsScreen.kt"
Cohesion: 0.07
Nodes (30): EquipmentKeys, HealthPermissionsRationaleActivity, BackButton(), GroupPosition, groupPosition(), First, Last, Middle (+22 more)

### Community 56 - "NumberField"
Cohesion: 0.50
Nodes (4): NumberField, REST, SETS, VALUE

### Community 57 - "Architecture (`app/src/main/java/com/karelisio/kalisto/`)"
Cohesion: 0.06
Nodes (20): Lunges, ReviewAnswer, SessionReview, Changelog, ChangelogLine, Bullet, Heading, Paragraph (+12 more)

### Community 58 - "pwa_source.mjs"
Cohesion: 0.18
Nodes (17): all, checkCount(), fail(), mainLibrary(), mdLibrary(), plain(), target, DATA_START (+9 more)

### Community 61 - "gen_player_golden.mjs"
Cohesion: 0.19
Nodes (10): advanceRecording(), autoRun(), html, makeRecorder(), OUT, pwa, result, REVIEW_ANSWERS (+2 more)

### Community 63 - "gen_pwa_fixture.mjs"
Cohesion: 0.18
Nodes (6): { chromium }, FIXTURES, root, server, T0, TYPES

### Community 64 - "Body"
Cohesion: 0.31
Nodes (7): Body(), Buttons(), ChangelogText(), Header(), UpdateSheet(), UpdateSheetActions, WhatsNewSheet()

### Community 66 - "ReleaseInfo.kt"
Cohesion: 0.24
Nodes (3): ReleaseAsset, ReleaseParser, ReleaseParserTest

### Community 67 - "gen_md_fixture.mjs"
Cohesion: 0.13
Nodes (11): { chromium }, FIXTURES, html, injectedData(), libExo(), md, root, server (+3 more)

### Community 69 - "LogExo"
Cohesion: 0.13
Nodes (12): Feeling, EASY, GOOD, HARD, LogExo, LogReview, ThemeMode, DARK (+4 more)

### Community 70 - "e2e_transfer.mjs"
Cohesion: 0.08
Nodes (14): { chromium }, EXPORT_KEYS, fixture, FIXTURES, LINK_RE, LS_KEYS, mainDir, MOBILE (+6 more)

### Community 71 - ".assertJsonEquals"
Cohesion: 0.14
Nodes (5): MdCompatTest, MdFixtureTest, PwaFixtureTest, PwaTransferE2ETest, ChromeIntent

### Community 73 - "SessionEditorViewModel"
Cohesion: 0.14
Nodes (8): NumberEdit, DraftExo, EditorUiState, ExoField, REST, SETS, VALUE, SessionEditorViewModel

### Community 74 - "PlayerScreen"
Cohesion: 0.18
Nodes (8): MissingContent(), NextLabel(), PlayerScreen(), RepCountField(), RequestNotificationPermissionOnce(), RunningContent(), semanticsLabel(), WideButton()

### Community 75 - ".compute"
Cohesion: 0.08
Nodes (25): Heatmap, HeatmapDay, Heatmaps, MonthLabel, WeekCount, MuscleVolume, PersonalRecord, PersonalRecords (+17 more)

### Community 78 - "ImportViewModel.kt"
Cohesion: 0.13
Nodes (11): ImportPreview, Caption(), DoneContent(), ImportScreen(), PreviewContent(), ImportStep, Done, Sources (+3 more)

### Community 80 - ".compute"
Cohesion: 0.37
Nodes (3): WidgetData, WidgetSession, WidgetDataTest

### Community 83 - "EmojiBadge"
Cohesion: 0.18
Nodes (8): BadgeTone, Neutral, Primary, Secondary, Tertiary, EmojiBadge(), stableIndex(), toneColors()

### Community 84 - "gen_md_golden.mjs"
Cohesion: 0.12
Nodes (14): fullBody, GOLDEN_DIR, html, importCode, imported, md, native, nativeText (+6 more)

### Community 86 - "ReduceMotion.kt"
Cohesion: 0.06
Nodes (8): ImportException, ImportReader, sharedSessionBounds(), ReduceMotion, rememberReduceMotion(), ContentObserver, GitHubReleases, ImportReaderTest

### Community 88 - ".render"
Cohesion: 0.24
Nodes (3): BeepProfile, BeepSynth, BeepSynthTest

### Community 90 - "HealthConnectManager"
Cohesion: 0.13
Nodes (5): HealthAvailability, AVAILABLE, UNAVAILABLE, UPDATE_REQUIRED, HealthConnectManager

### Community 94 - "Architecture (`app/src/main/java/com/karelisio/kalisto/`)"
Cohesion: 0.12
Nodes (6): KalistoApp, PlayerActionReceiver, ReminderBootReceiver, ReminderReceiver, InstallResultReceiver, KalistoWidgets

### Community 97 - "ImportSource"
Cohesion: 0.36
Nodes (3): ImportInbox, ImportSource, Payload

### Community 99 - "SessionsViewModel"
Cohesion: 0.19
Nodes (3): SessionCardUi, SessionsUiState, SessionsViewModel

### Community 101 - ".suggest"
Cohesion: 0.30
Nodes (3): Progression, ProgressionSuggestion, ProgressionTest

### Community 102 - "Kalisto"
Cohesion: 0.33
Nodes (5): Choix d'implémentation, Fonctionnalités, Installation (proches), Kalisto, Étapes manuelles

### Community 106 - "BeepSynth.kt"
Cohesion: 0.16
Nodes (6): Beeps, Tone, Waveform, SINE, SQUARE, TRIANGLE

### Community 107 - "PlayerEngineMdTest.kt"
Cohesion: 0.11
Nodes (8): withFlexType(), ExoType, REPS, TIME, FlexKind, STRETCH, WARMUP, SessionExo

### Community 108 - "gen_flex_golden.mjs"
Cohesion: 0.15
Nodes (11): cards, cases, code, estimate, extra, GOLDEN_DIR, html, md (+3 more)

### Community 109 - "WidgetLayout"
Cohesion: 0.40
Nodes (4): WidgetLayout, LARGE, MEDIUM, SMALL

### Community 112 - "SoundProfile"
Cohesion: 0.29
Nodes (6): SoundProfile, CLASSIC, HIGH, LOW, SHARP, SOFT

### Community 113 - "PermissionsScreen"
Cohesion: 0.47
Nodes (3): GrantedStatus(), PermissionCard(), PermissionsScreen()

### Community 116 - "OnboardingPage"
Cohesion: 0.40
Nodes (5): OnboardingPage, Permission, Ready, WebApp, Welcome

## Knowledge Gaps
- **78 isolated node(s):** `Ready`, `WebApp`, `Welcome`, `Idle`, `OpenSessions` (+73 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 520 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **54 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Session` connect `KalistoMigrationTest` to `WarmupMode`, `ExoType`, `ExchangeMapper`, `KalistoRepository`, `SessionsScreen.kt`, `exerciseIndex`, `InMemoryStorage`, `EditRepositoryTest`, `KalistoRepository.kt`, `Exercise`, `EntityMapper.kt`, `PlayerEvent`, `PlayerViewModel.kt`, `Architecture (`app/src/main/java/com/karelisio/kalisto/`)`, `LogExo`, `SessionEditorViewModel`, `.compute`, `AppPermission.kt`, `.compute`, `ReminderNotifications`, `SessionsViewModel`, `.suggest`, `PlayerEngineMdTest.kt`?**
  _High betweenness centrality (0.063) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `Session` (e.g. with `LungesTest` and `.`formule - repos du dernier exercice retire, arrondi JS demi vers le haut`()`) actually correct?**
  _`Session` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Ready`, `WebApp`, `Welcome` to the rest of the system?**
  _78 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `KalistoRoot.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.051418439716312055 - nodes in this community are weakly interconnected._
- **Why does `ExoType` connect `PlayerEngineMdTest.kt` to `WarmupMode`, `ExoType`, `StatsScreen.kt`, `CustomExoEditorContent`, `SessionsScreen.kt`, `SessionEditorScreen.kt`, `TrackingViewModel`, `exerciseIndex`, `TrackingContent`, `PlayerScreen.kt`, `KalistoMigrationTest`, `Exercise`, `EntityMapper.kt`, `PlayerEvent`, `PlayerViewModel.kt`, `Exercise`, `LogExo`, `SessionEditorViewModel`, `.compute`, `.suggest`?**
  _High betweenness centrality (0.062) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `KalistoRepository` (e.g. with `.repo()` and `.repo()`) actually correct?**
  _`KalistoRepository` has 3 INFERRED edges - model-reasoned connections that need verification._
- **Should `env` be split into smaller, more focused modules?**
  _Cohesion score 0.04756871035940803 - nodes in this community are weakly interconnected._