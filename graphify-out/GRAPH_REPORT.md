# Graph Report - Kalisto  (2026-12-07)

## Corpus Check
- 200 files · ~202,775 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 56 file(s) not represented in the graph (top: .xml 48, (none) 2, .properties 2)
- WARNING: 56 of 258 files seen (22%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 2588 nodes · 8384 edges · 123 communities (71 shown, 52 thin omitted)
- Extraction: 96% EXTRACTED · 4% INFERRED · 0% AMBIGUOUS · INFERRED: 318 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `8ffb43ad`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- WarmupMode
- AppVersion
- KalistoRoot.kt
- env
- ExoType
- PlayerFeedback
- .`fichier kalisto-donnees json de la PWA - import identique`
- PlayerViewModel
- TopLevelDestination
- KalistoDao
- KalistoWidget.kt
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
- CleanRulesTest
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
- RemindersScreen
- AppContainer.kt
- AppSmokeTest.kt
- Kalisto — consignes pour Claude
- ReminderSettings
- SettingsScreen.kt
- NumberField
- ReviewAnswer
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
- Log
- e2e_transfer.mjs
- .assertJsonEquals
- UpdateInstaller.kt
- TipsContent
- .parse
- .compute
- AppPermission.kt
- SettingsViewModel
- ImportViewModel.kt
- TrackingViewModel.kt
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
- Session
- ExercisesScreen.kt
- .parse
- Architecture (`app/src/main/java/com/karelisio/kalisto/`)
- Text
- ExerciseLibraryTest
- UpdateInstaller.kt
- BackupStore
- SessionsViewModel
- PlayerFeedback.kt
- .suggest
- .onCreate
- SessionPlayer
- BeepSynth.kt
- gen_flex_golden.mjs
- Js
- PermissionUi.kt
- FlexGoldenTest
- SoundProfile
- PermissionsScreen
- .checkWhatsNew
- UtteranceProgressListener
- OnboardingPage
- Architecture (`app/src/main/java/com/karelisio/kalisto/`)
- ReleaseInfo
- MoveSessionTest

## God Nodes (most connected - your core abstractions)
1. `Session` - 106 edges
2. `Log` - 82 edges
3. `KalistoRepository` - 79 edges
4. `Text` - 79 edges
5. `AppData` - 73 edges
6. `ExoType` - 69 edges
7. `SessionExo` - 69 edges
8. `Exercise` - 61 edges
9. `Equipment` - 57 edges
10. `PlayerEvent` - 50 edges

## Surprising Connections (you probably didn't know these)
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `AppContainer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/AppContainer.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `MainActivity`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/MainActivity.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `KalistoRepository`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/data/KalistoRepository.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `LibTab`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/domain/Catalog.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `Lock`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/domain/Catalog.kt

## Import Cycles
- None detected.

## Communities (123 total, 52 thin omitted)

### Community 0 - "WarmupMode"
Cohesion: 0.27
Nodes (7): Flex, FlexCatalog, FlexCounts, FlexEntry, WarmupMode, LONG, SHORT

### Community 1 - "AppVersion"
Cohesion: 0.17
Nodes (4): AppVersion, UpdatePolicy, AppVersionTest, UpdatePolicyTest

### Community 2 - "KalistoRoot.kt"
Cohesion: 0.05
Nodes (9): defersUpdateSheet(), isTopLevel(), KalistoRoot(), popFrom(), Provide(), ReminderNav, OpenSessions, StartSession (+1 more)

### Community 3 - "env"
Cohesion: 0.05
Nodes (39): name, runs-on, steps, timeout-minutes, concurrency, cancel-in-progress, group, APK (+31 more)

### Community 6 - ".`fichier kalisto-donnees json de la PWA - import identique`"
Cohesion: 0.19
Nodes (3): NativeExportRoundTripTest, PwaTransferE2ETest, ChromeIntent

### Community 7 - "PlayerViewModel"
Cohesion: 0.09
Nodes (11): Controls(), MissingContent(), NextLabel(), PlayerScreen(), RepCountField(), RequestNotificationPermissionOnce(), RunningContent(), semanticsLabel() (+3 more)

### Community 8 - "TopLevelDestination"
Cohesion: 0.19
Nodes (10): openTab(), CustomExoEditorRoute, PlayerRoute, SessionEditorRoute, TopLevelDestination, Exercises, Sessions, Settings (+2 more)

### Community 9 - "KalistoDao"
Cohesion: 0.14
Nodes (8): CustomExoEntity, LogEntity, LogExoEntity, LogWithExos, SessionEntity, SessionExoEntity, SessionWithExos, KalistoDao

### Community 10 - "KalistoWidget.kt"
Cohesion: 0.07
Nodes (18): KalistoWidget, KalistoWidgetReceiver, SessionCard(), startAction(), StreakBlock(), WidgetContent(), WidgetData, WidgetLayout (+10 more)

### Community 12 - "StatsScreen.kt"
Cohesion: 0.04
Nodes (10): CascadeItem(), CascadeTracker, rememberCascadeTracker(), AnimatedCheck(), MorphingEmoji(), MorphShape, PageIndicator(), OnboardingScreen() (+2 more)

### Community 13 - "Changelog"
Cohesion: 0.40
Nodes (4): 0.1.0, 0.2.0, 0.3.0, Changelog

### Community 18 - "gen_golden.mjs"
Cohesion: 0.11
Nodes (17): cases, cleanCases, code, ex(), GOLDEN_DIR, iconInputs, intInputs, logExo() (+9 more)

### Community 21 - "CustomExoEditorContent"
Cohesion: 0.06
Nodes (18): ExoBounds, AddField(), CustomExoEditorContent(), CustomExoEditorPreview(), CustomExoEditorScreen(), CustomExoEditorViewModel, CustomExoForm, CustomExoUiState (+10 more)

### Community 25 - "KalistoRepository"
Cohesion: 0.14
Nodes (3): KalistoRepository, Removed, AppData

### Community 26 - "UpdateManager"
Cohesion: 0.15
Nodes (4): UpdateCheckResult, FAILED, UP_TO_DATE, UpdateManager

### Community 28 - "SessionsScreen.kt"
Cohesion: 0.11
Nodes (9): sessionSharedKey(), SessionCard(), SessionsContent(), SessionsPreview(), SessionsScreen(), SwipeableSessionCard(), WarmupChip(), WarmupModeButtons() (+1 more)

### Community 29 - "SessionEditorScreen.kt"
Cohesion: 0.10
Nodes (11): BackButton(), DiscardChangesDialog(), EmptyState(), NumberEntryDialog(), Pill(), SectionTitle(), Stepper(), ExoEditorCard() (+3 more)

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
Cohesion: 0.24
Nodes (9): DonePill(), feelingLabel(), LogCard(), LogExoRow(), MissedPill(), ReviewNote(), setsByValue(), TrackingContent() (+1 more)

### Community 36 - "KalistoMigrationTest"
Cohesion: 0.08
Nodes (9): DataStorage, EntityMapper, RoomDataStorage, CustomExo, ImportMode, MERGE, REPLACE, EntityMapperTest (+1 more)

### Community 37 - "InMemoryStorage"
Cohesion: 0.21
Nodes (4): Settings, InMemoryBackup, InMemoryStorage, ImportRepositoryTest

### Community 41 - "Exercise"
Cohesion: 0.29
Nodes (7): ExerciseLibrary, FlexDefaults, FlexExo, FlexPlan, LibraryExo, LibraryFile, SoundProfileSpec

### Community 42 - "PlayerViewModel.kt"
Cohesion: 0.19
Nodes (6): ExercisesScreen(), ExerciseFilters, ExercisesUiState, ExercisesViewModel, LibraryUi, libraryUi()

### Community 43 - "EquipmentViewModel.kt"
Cohesion: 0.36
Nodes (3): EquipmentItemUi, EquipmentUiState, EquipmentViewModel

### Community 44 - "PlayerScreen"
Cohesion: 0.33
Nodes (6): BigDigits(), MorphBadge(), PhaseColors, phaseColors(), RingCaption(), TimerRing()

### Community 45 - "Catalog"
Cohesion: 0.17
Nodes (7): Catalog, PickerGroup, LibTab, EXOS, STRETCH, WARMUP, LibraryTabsTest

### Community 46 - "EntityMapper.kt"
Cohesion: 0.09
Nodes (5): LogDates, Stats, ExerciseRecordMapper, PhoneInfo, ExerciseRecordMapperTest

### Community 47 - "AppPermission.kt"
Cohesion: 0.22
Nodes (8): AppPermission, AppPermissions, PermissionRequest, HealthConnect, Runtime, SystemSettings, openSettings(), rememberPermissionRequester()

### Community 49 - "PlayerEvent"
Cohesion: 0.06
Nodes (21): Countdown, PlayerEngine, PlayerEvent, CountdownBeep, CountdownEnded, ExerciseStarted, FlexStarted, LastSet (+13 more)

### Community 50 - "RemindersScreen"
Cohesion: 0.18
Nodes (4): PermissionHint(), RemindersScreen(), RemindersUi, RemindersViewModel

### Community 53 - "Kalisto — consignes pour Claude"
Cohesion: 0.29
Nodes (6): Commandes, Format d'échange (PWA web `main` + appli Android `material-design`, la référence), graphify, Kalisto — consignes pour Claude, Standards, Versions et release

### Community 55 - "SettingsScreen.kt"
Cohesion: 0.09
Nodes (26): EquipmentKeys, GroupPosition, groupPosition(), First, Last, Middle, Single, SettingsGroup() (+18 more)

### Community 56 - "NumberField"
Cohesion: 0.50
Nodes (4): NumberField, REST, SETS, VALUE

### Community 57 - "ReviewAnswer"
Cohesion: 0.11
Nodes (13): FlexKind, STRETCH, WARMUP, PlayerPhase, FINISHED, REST, WORK, PlayerState (+5 more)

### Community 58 - "pwa_source.mjs"
Cohesion: 0.20
Nodes (14): all, checkCount(), fail(), mainLibrary(), mdLibrary(), plain(), target, evalInVm() (+6 more)

### Community 60 - "Exercise"
Cohesion: 0.20
Nodes (6): Group, allows(), owns(), Exercise, toExercise(), ExercisesPreview()

### Community 61 - "gen_player_golden.mjs"
Cohesion: 0.18
Nodes (11): advanceRecording(), autoRun(), html, makeRecorder(), OUT, pwa, result, REVIEW_ANSWERS (+3 more)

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
Cohesion: 0.12
Nodes (11): { chromium }, FIXTURES, html, injectedData(), libExo(), md, root, server (+3 more)

### Community 68 - ".parse"
Cohesion: 0.17
Nodes (3): ImportIntents, IncomingIntent, ImportIntentsTest

### Community 69 - "Log"
Cohesion: 0.14
Nodes (15): withFlexType(), ExoType, REPS, TIME, Feeling, EASY, GOOD, HARD (+7 more)

### Community 70 - "e2e_transfer.mjs"
Cohesion: 0.08
Nodes (14): { chromium }, EXPORT_KEYS, fixture, FIXTURES, LINK_RE, LS_KEYS, mainDir, MOBILE (+6 more)

### Community 71 - ".assertJsonEquals"
Cohesion: 0.13
Nodes (4): GoldenCleanTest, MdCompatTest, MdFixtureTest, PwaFixtureTest

### Community 73 - "TipsContent"
Cohesion: 0.52
Nodes (5): ExerciseTipsSheet(), TipList(), TipsContent(), TipsContentPreview(), TipsContext

### Community 74 - ".parse"
Cohesion: 0.26
Nodes (6): Changelog, ChangelogLine, Bullet, Heading, Paragraph, ChangelogTest

### Community 75 - ".compute"
Cohesion: 0.08
Nodes (25): Heatmap, HeatmapDay, Heatmaps, MonthLabel, WeekCount, MuscleVolume, PersonalRecord, PersonalRecords (+17 more)

### Community 77 - "SettingsViewModel"
Cohesion: 0.14
Nodes (6): ThemeMode, DARK, LIGHT, SYSTEM, SettingsUiState, SettingsViewModel

### Community 78 - "ImportViewModel.kt"
Cohesion: 0.12
Nodes (9): ImportInbox, ImportSource, Payload, ImportStep, Done, Sources, Working, ImportUiState (+1 more)

### Community 79 - "TrackingViewModel.kt"
Cohesion: 0.22
Nodes (3): StatsViewModel, TrackingUiState, TrackingViewModel

### Community 83 - "StatsScreen.kt"
Cohesion: 0.07
Nodes (8): BadgeTone, Neutral, Primary, Secondary, Tertiary, EmojiBadge(), stableIndex(), toneColors()

### Community 84 - "gen_md_golden.mjs"
Cohesion: 0.12
Nodes (14): fullBody, GOLDEN_DIR, html, importCode, imported, md, native, nativeText (+6 more)

### Community 86 - "ReduceMotion.kt"
Cohesion: 0.09
Nodes (8): with(), ImportException, ImportReader, sharedSessionBounds(), ReduceMotion, rememberReduceMotion(), ContentObserver, ImportReaderTest

### Community 88 - ".render"
Cohesion: 0.24
Nodes (3): BeepProfile, BeepSynth, BeepSynthTest

### Community 90 - "HealthConnectManager"
Cohesion: 0.11
Nodes (5): HealthAvailability, AVAILABLE, UNAVAILABLE, UPDATE_REQUIRED, HealthConnectManager

### Community 91 - "Session"
Cohesion: 0.22
Nodes (5): Session, SessionExo, ReminderSchedule, applyOrder(), SessionPlayerTest

### Community 92 - "ExercisesScreen.kt"
Cohesion: 0.13
Nodes (16): Lock, EQUIPMENT, LUNGE, ResIcon(), CategoryChips(), checkIcon(), ExerciseBadges(), libTabLabel() (+8 more)

### Community 94 - "Architecture (`app/src/main/java/com/karelisio/kalisto/`)"
Cohesion: 0.12
Nodes (6): KalistoApp, PlayerActionReceiver, ReminderBootReceiver, ReminderReceiver, InstallResultReceiver, KalistoWidgets

### Community 95 - "Text"
Cohesion: 0.19
Nodes (17): Text, PlayerUi, Loading, Missing, OnlyLunges, Running, CounterTile(), CountField() (+9 more)

### Community 99 - "SessionsViewModel"
Cohesion: 0.21
Nodes (3): SessionCardUi, SessionsUiState, SessionsViewModel

### Community 101 - ".suggest"
Cohesion: 0.22
Nodes (5): Progression, ProgressionSuggestion, ExerciseResolver, MuscleVolumes, ProgressionTest

### Community 106 - "BeepSynth.kt"
Cohesion: 0.16
Nodes (6): Beeps, Tone, Waveform, SINE, SQUARE, TRIANGLE

### Community 108 - "gen_flex_golden.mjs"
Cohesion: 0.14
Nodes (13): cards, cases, code, estimate, extra, GOLDEN_DIR, html, md (+5 more)

### Community 112 - "SoundProfile"
Cohesion: 0.29
Nodes (6): SoundProfile, CLASSIC, HIGH, LOW, SHARP, SOFT

### Community 113 - "PermissionsScreen"
Cohesion: 0.47
Nodes (3): GrantedStatus(), PermissionCard(), PermissionsScreen()

### Community 116 - "OnboardingPage"
Cohesion: 0.40
Nodes (5): OnboardingPage, Permission, Ready, WebApp, Welcome

### Community 117 - "Architecture (`app/src/main/java/com/karelisio/kalisto/`)"
Cohesion: 0.29
Nodes (3): Lunges, LungesTest, Architecture (`app/src/main/java/com/karelisio/kalisto/`)

### Community 118 - "ReleaseInfo"
Cohesion: 0.30
Nodes (8): ReleaseInfo, UpdateState, Available, Downloading, Failed, Idle, Installing, NeedsInstallPermission

## Knowledge Gaps
- **78 isolated node(s):** `WARMUP`, `EXOS`, `STRETCH`, `EQUIPMENT`, `LUNGE` (+73 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 499 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **52 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Session` connect `Session` to `WarmupMode`, `ExoType`, `KalistoWidget.kt`, `ExchangeMapper`, `CustomExoEditorContent`, `KalistoRepository`, `SessionsScreen.kt`, `exerciseIndex`, `KalistoMigrationTest`, `InMemoryStorage`, `EditRepositoryTest`, `KalistoRepository.kt`, `Exercise`, `EntityMapper.kt`, `PlayerEvent`, `ReviewAnswer`, `Exercise`, `Log`, `.compute`, `AppPermission.kt`, `Replay`, `SessionsViewModel`, `.suggest`, `PlayerEngineMdTest.kt`, `Architecture (`app/src/main/java/com/karelisio/kalisto/`)`?**
  _High betweenness centrality (0.084) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `Session` (e.g. with `LungesTest` and `.`formule - repos du dernier exercice retire, arrondi JS demi vers le haut`()`) actually correct?**
  _`Session` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `WARMUP`, `EXOS`, `STRETCH` to the rest of the system?**
  _78 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `KalistoRoot.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05272895467160037 - nodes in this community are weakly interconnected._
- **Why does `Log` connect `Log` to `ExoType`, `KalistoWidget.kt`, `ExchangeMapper`, `PlayerService.kt`, `KalistoRepository`, `SessionsScreen.kt`, `TrackingViewModel`, `TrackingContent`, `KalistoMigrationTest`, `InMemoryStorage`, `KalistoRepository.kt`, `EntityMapper.kt`, `ReviewAnswer`, `LogRepositoryTest`, `.compute`, `TrackingViewModel.kt`, `HealthConnectManager`, `Session`, `Architecture (`app/src/main/java/com/karelisio/kalisto/`)`, `PlayerFeedback.kt`, `.suggest`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `KalistoRepository` (e.g. with `.repo()` and `.repo()`) actually correct?**
  _`KalistoRepository` has 3 INFERRED edges - model-reasoned connections that need verification._
- **Should `env` be split into smaller, more focused modules?**
  _Cohesion score 0.04756871035940803 - nodes in this community are weakly interconnected._