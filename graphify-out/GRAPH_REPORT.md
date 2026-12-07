# Graph Report - Kalisto  (2026-12-07)

## Corpus Check
- 142 files · ~86,174 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 50 file(s) not represented in the graph (top: .xml 42, (none) 2, .properties 2)
- WARNING: 50 of 193 files seen (26%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1810 nodes · 5544 edges · 85 communities (50 shown, 35 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 165 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `38b461e4`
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
- TrackingScreen.kt
- ReduceMotion.kt
- Session
- InMemoryStorage
- Catalog
- EditRepositoryTest
- KalistoRepository.kt
- ExercisesViewModel.kt
- AppContainer
- EquipmentViewModel.kt
- SessionEditorContent
- GoldenCleanTest.kt
- AppPermission.kt
- PlayerNotifications.kt
- SettingsViewModel.kt
- KalistoRoot
- KalistoApp
- AppSmokeTest.kt
- Kalisto — consignes pour Claude
- .parse
- NumberField
- CleanRulesTest
- pwa_source.mjs
- PlayerPhase
- SessionPlayer
- gen_player_golden.mjs
- LogRepositoryTest
- gen_pwa_fixture.mjs
- .cleanInt
- ReleaseInfo.kt
- .assertJsonEquals
- .parse
- SettingsScreen
- PlayerUi
- ExchangeFormat.kt
- OnboardingScreen
- PlayerState
- .parse
- Text
- UpdateInstaller.kt
- ImportUndoActions.kt
- ImportViewModel
- TimerRing
- BackupStore
- Body
- PermissionsScreen
- OnboardingPage

## God Nodes (most connected - your core abstractions)
1. `KalistoRepository` - 70 edges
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
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `AppContainer`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/AppContainer.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `DataExport`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/transfer/DataExport.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `ImportInbox`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/transfer/ImportInbox.kt
- `Architecture (`app/src/main/java/com/karelisio/kalisto/`)` --references--> `ImportReader`  [INFERRED]
  CLAUDE.md → app/src/main/java/com/karelisio/kalisto/transfer/ImportReader.kt

## Import Cycles
- None detected.

## Communities (85 total, 35 thin omitted)

### Community 0 - "PlayerEvent"
Cohesion: 0.11
Nodes (11): Countdown, PlayerEngine, PlayerEvent, CountdownBeep, CountdownEnded, ExerciseStarted, LastSet, RestStarted (+3 more)

### Community 1 - "AppVersion"
Cohesion: 0.22
Nodes (3): AppVersion, AppVersionTest, UpdatePolicyTest

### Community 3 - "env"
Cohesion: 0.05
Nodes (39): name, runs-on, steps, timeout-minutes, concurrency, cancel-in-progress, group, APK (+31 more)

### Community 4 - "assertequals"
Cohesion: 0.08
Nodes (5): ExerciseLibrary, LibraryExo, LibraryFile, TestSupport, ExerciseLibraryTest

### Community 7 - "ReviewAnswer"
Cohesion: 0.29
Nodes (3): ReviewAnswer, SessionReview, SessionReviewTest

### Community 8 - "TopLevelDestination"
Cohesion: 0.20
Nodes (10): openTab(), CustomExoEditorRoute, PlayerRoute, SessionEditorRoute, TopLevelDestination, Exercises, Sessions, Settings (+2 more)

### Community 9 - "KalistoDao"
Cohesion: 0.07
Nodes (12): CustomExoEntity, LogEntity, LogExoEntity, LogWithExos, SessionEntity, SessionExoEntity, SessionWithExos, EntityMapper (+4 more)

### Community 10 - "Kalisto"
Cohesion: 0.40
Nodes (4): Choix d'implémentation, Installation (proches), Kalisto, Étapes manuelles

### Community 18 - "gen_golden.mjs"
Cohesion: 0.11
Nodes (17): cases, cleanCases, code, ex(), GOLDEN_DIR, iconInputs, intInputs, logExo() (+9 more)

### Community 21 - "CustomExoEditorContent"
Cohesion: 0.08
Nodes (10): ExoBounds, AddField(), CustomExoEditorContent(), CustomExoEditorPreview(), CustomExoEditorScreen(), CustomExoEditorViewModel, CustomExoForm, CustomExoUiState (+2 more)

### Community 25 - "AppData"
Cohesion: 0.14
Nodes (3): KalistoRepository, Removed, AppData

### Community 26 - "PreferencesStore"
Cohesion: 0.06
Nodes (13): PreferencesStore, ReleaseInfo, UpdateCheckResult, FAILED, UP_TO_DATE, UpdateManager, UpdateState, Available (+5 more)

### Community 28 - "SessionsScreen.kt"
Cohesion: 0.07
Nodes (18): CascadeItem(), CascadeTracker, rememberCascadeTracker(), EmptyState(), Pill(), ResIcon(), Stepper(), CategoryHeader() (+10 more)

### Community 29 - "SessionEditorScreen.kt"
Cohesion: 0.08
Nodes (7): EquipmentKeys, DiscardChangesDialog(), NumberEntryDialog(), CategoryChips(), checkIcon(), ExerciseBadges(), SearchField()

### Community 30 - "LogHistory.kt"
Cohesion: 0.08
Nodes (12): LogEntryUi, LogHistory, LogMonthGroup, LogCard(), LogExoRow(), setsByValue(), TrackingContent(), TrackingPreview() (+4 more)

### Community 31 - "SessionsViewModel.kt"
Cohesion: 0.17
Nodes (7): SessionMath, exerciseIndex(), SessionCardUi, SessionsUiState, SessionsViewModel, SessionMathTest, Expected

### Community 32 - "ExercisePickerSheet.kt"
Cohesion: 0.15
Nodes (14): SectionTitle(), BadgeTone, Neutral, Primary, Secondary, Tertiary, EmojiBadge(), stableIndex() (+6 more)

### Community 33 - "TrackingScreen.kt"
Cohesion: 0.10
Nodes (20): BackButton(), GroupPosition, groupPosition(), First, Last, Middle, Single, SettingsGroup() (+12 more)

### Community 35 - "ReduceMotion.kt"
Cohesion: 0.05
Nodes (8): ImportException, ImportReader, sharedSessionBounds(), ReduceMotion, rememberReduceMotion(), ContentObserver, GitHubReleases, ImportReaderTest

### Community 36 - "Session"
Cohesion: 0.18
Nodes (14): DataStorage, CustomExo, Equipment, ExoType, REPS, TIME, Log, LogExo (+6 more)

### Community 37 - "InMemoryStorage"
Cohesion: 0.20
Nodes (3): InMemoryBackup, InMemoryStorage, ImportRepositoryTest

### Community 38 - "Catalog"
Cohesion: 0.16
Nodes (7): Catalog, Group, Exercise, toExercise(), ExercisePickerSheet(), PickerRow(), CatalogTest

### Community 40 - "KalistoRepository.kt"
Cohesion: 0.22
Nodes (4): ImportMerge, ImportMode, MERGE, REPLACE

### Community 41 - "ExercisesViewModel.kt"
Cohesion: 0.21
Nodes (6): ExercisesScreen(), ExerciseFilters, ExercisesUiState, ExercisesViewModel, LibraryUi, libraryUi()

### Community 42 - "AppContainer"
Cohesion: 0.15
Nodes (4): AppContainer, ImportInbox, ImportSource, Payload

### Community 43 - "EquipmentViewModel.kt"
Cohesion: 0.31
Nodes (6): allows(), owns(), with(), EquipmentItemUi, EquipmentUiState, EquipmentViewModel

### Community 45 - "SessionEditorContent"
Cohesion: 0.13
Nodes (12): ExoEditorCard(), NumberEdit, SessionEditorContent(), SessionEditorPreview(), SessionEditorScreen(), DraftExo, EditorUiState, ExoField (+4 more)

### Community 47 - "AppPermission.kt"
Cohesion: 0.13
Nodes (9): AppPermission, AppPermissions, PermissionRequest, Runtime, SystemSettings, openSettings(), read(), rememberPermissionRequester() (+1 more)

### Community 50 - "KalistoRoot"
Cohesion: 0.25
Nodes (5): defersUpdateSheet(), isTopLevel(), KalistoRoot(), Provide(), slides()

### Community 51 - "KalistoApp"
Cohesion: 0.16
Nodes (3): KalistoApp, PlayerActionReceiver, InstallResultReceiver

### Community 52 - "AppSmokeTest.kt"
Cohesion: 0.06
Nodes (3): MainActivity, AppSmokeTest, TransferFlowTest

### Community 53 - "Kalisto — consignes pour Claude"
Cohesion: 0.18
Nodes (8): UpdatePolicy, Architecture (`app/src/main/java/com/karelisio/kalisto/`), Commandes, Format d'échange avec la PWA, graphify, Kalisto — consignes pour Claude, Standards, Versions et release

### Community 56 - "NumberField"
Cohesion: 0.50
Nodes (4): NumberField, REST, SETS, VALUE

### Community 58 - "pwa_source.mjs"
Cohesion: 0.17
Nodes (11): block, ids, lib, out, target, DATA_START, evalInVm(), pwaDir() (+3 more)

### Community 59 - "PlayerPhase"
Cohesion: 0.50
Nodes (4): PlayerPhase, FINISHED, REST, WORK

### Community 60 - "SessionPlayer"
Cohesion: 0.12
Nodes (4): PlayerEffects, SessionPlayer, SessionPlayerTest, Recorder

### Community 61 - "gen_player_golden.mjs"
Cohesion: 0.18
Nodes (11): advanceRecording(), autoRun(), html, makeRecorder(), OUT, pwa, result, REVIEW_ANSWERS (+3 more)

### Community 63 - "gen_pwa_fixture.mjs"
Cohesion: 0.17
Nodes (7): { chromium }, FIXTURES, root, server, T0, TYPES, REPO_ROOT

### Community 66 - "ReleaseInfo.kt"
Cohesion: 0.22
Nodes (3): ReleaseAsset, ReleaseParser, ReleaseParserTest

### Community 68 - ".parse"
Cohesion: 0.28
Nodes (3): ImportIntents, IncomingIntent, ImportIntentsTest

### Community 69 - "SettingsScreen"
Cohesion: 0.18
Nodes (3): DataExport, Uri, SettingsScreen()

### Community 70 - "PlayerUi"
Cohesion: 0.23
Nodes (12): PlayerUi, Loading, Missing, Review, Running, CelebrationSlot(), CounterTile(), CountField() (+4 more)

### Community 72 - "OnboardingScreen"
Cohesion: 0.19
Nodes (6): AnimatedCheck(), MorphingEmoji(), PageIndicator(), OnboardingScreen(), PageLayout(), pageTransition()

### Community 73 - "PlayerState"
Cohesion: 0.25
Nodes (9): PlayerState, Controls(), MissingContent(), NextLabel(), PlayerScreen(), RequestNotificationPermissionOnce(), RunningContent(), semanticsLabel() (+1 more)

### Community 74 - ".parse"
Cohesion: 0.26
Nodes (6): Changelog, ChangelogLine, Bullet, Heading, Paragraph, ChangelogTest

### Community 75 - "Text"
Cohesion: 0.30
Nodes (11): Text, Caption(), DoneContent(), ImportScreen(), PreviewContent(), SourcesContent(), ImportStep, Done (+3 more)

### Community 80 - "TimerRing"
Cohesion: 0.36
Nodes (5): BigDigits(), MorphBadge(), PhaseColors, phaseColors(), TimerRing()

### Community 82 - "Body"
Cohesion: 0.52
Nodes (6): Body(), Buttons(), ChangelogText(), Header(), UpdateSheet(), UpdateSheetActions

### Community 83 - "PermissionsScreen"
Cohesion: 0.47
Nodes (3): GrantedStatus(), PermissionCard(), PermissionsScreen()

### Community 84 - "OnboardingPage"
Cohesion: 0.40
Nodes (5): OnboardingPage, Permission, Ready, WebApp, Welcome

## Knowledge Gaps
- **41 isolated node(s):** `Payload`, `Sessions`, `Exercises`, `Tracking`, `Stats` (+36 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 348 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **35 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `KalistoRepository` connect `AppData` to `assertequals`, `Clean`, `CustomExoEditorContent`, `PlayerViewModel`, `LogHistory.kt`, `SessionsViewModel.kt`, `Session`, `InMemoryStorage`, `EditRepositoryTest`, `KalistoRepository.kt`, `ExercisesViewModel.kt`, `AppContainer`, `EquipmentViewModel.kt`, `PlayerViewModel.kt`, `SessionEditorContent`, `SettingsViewModel.kt`, `Kalisto — consignes pour Claude`, `LogRepositoryTest`, `ExchangeFormat.kt`, `ImportUndoActions.kt`, `ImportViewModel`, `BackupStore`?**
  _High betweenness centrality (0.104) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `KalistoRepository` (e.g. with `.repo()` and `.repo()`) actually correct?**
  _`KalistoRepository` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Payload`, `Sessions`, `Exercises` to the rest of the system?**
  _41 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `PlayerEvent` be split into smaller, more focused modules?**
  _Cohesion score 0.10637054354178843 - nodes in this community are weakly interconnected._
- **Why does `Session` connect `Session` to `PlayerEvent`, `assertequals`, `InMemoryStorage`, `ReviewAnswer`, `KalistoRepository.kt`, `KalistoDao`, `PlayerState`, `EditRepositoryTest`, `PlayerViewModel.kt`, `SessionEditorContent`, `SessionsScreen.kt`, `Equipment`, `.parse`, `AppData`, `SessionPlayer`, `SessionsViewModel.kt`?**
  _High betweenness centrality (0.072) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `Session` (e.g. with `.`formule - repos du dernier exercice retire, arrondi JS demi vers le haut`()` and `.`muscles - union ordonnee, exercices perso inclus, libId inconnu ignore`()`) actually correct?**
  _`Session` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Should `KalistoRoot.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05714285714285714 - nodes in this community are weakly interconnected._