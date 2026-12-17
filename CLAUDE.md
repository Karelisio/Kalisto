# Kalisto — consignes pour Claude

Appli Android native de calisthénie (`com.karelisio.kalisto`), refonte de la PWA « Calisthénie
Maison » (dépôt voisin `../Calisthenie-Maison`, lecture seule). Locale, sans compte, en français.
## Standards
- Kotlin + Compose, Material 3 Expressive ; couleurs dynamiques, repli orange/corail (`ui/theme`).
- Textes visibles en français dans `res/values/strings.xml` ; respecter `LocalReduceMotion`.
- Dépendances UNIQUEMENT via `gradle/libs.versions.toml`, versions stables (exception justifiée).
- Edge-to-edge : Scaffold racine = bas/côtés, barre d'application = haut. APK via GitHub Releases.
- Ne JAMAIS perdre de données : migrations Room testées (`app/schemas` commités), pas de
  `fallbackToDestructiveMigration`, import et suppressions annulables. Même keystore toujours.
## Commandes
```bash
export ANDROID_HOME=/chemin/vers/android-sdk   # ou sdk.dir dans local.properties
./gradlew assembleDebug assembleRelease lint testDebugUnitTest  # 429 de Maven Central : relancer
node tools/extract_library.mjs    # bibliothèque de material-design → app/src/main/assets/library.json
node tools/gen_pwa_fixture.mjs && node tools/gen_md_fixture.mjs  # vrais exports web/MD ; e2e : tools/e2e_*.mjs
node tools/gen_golden.mjs && node tools/gen_player_golden.mjs && node tools/gen_md_golden.mjs && node tools/gen_flex_golden.mjs
./gradlew testDebugUnitTest -Pkalisto.updateGolden=true  # réécrit golden/native_export.json
```
## Architecture (`app/src/main/java/com/karelisio/kalisto/`)
- `KalistoApp` → `AppContainer` (DI manuelle, UNIQUE détenteur du DataStore `preferences`) :
  `repository`, `library`, `player`, `importInbox`, `updates`, `reminders`, `health`, `viewModelFactory`.
- `domain/` pur (`Catalog` 3 onglets `LibTab`/`Lock`, `Lunges`, `stats/`, `progression/` par `sessionName`, `flex/`
  à hasard injecté) ; `library/` ; `exchange/` (`Clean` = port exact) ; `data/` `KalistoRepository` (`moveSession`).
- `reminders/` : `ReminderSchedule` pur → `ReminderScheduler` (setAlarmClock / repli) → `ReminderReceiver`
  (+ `ReminderBootReceiver` exporté) ; `health/` : `ExerciseRecordMapper` pur, `HealthConnectManager` ;
  `widget/` : `WidgetData` pur → `KalistoWidget` Glance (rafraîchi par `AppContainer.syncWidgets`).
- `player/engine/` moteur pur (côtés, Rep max, `meta` hors bilan), `sound/BeepSynth` ; `SessionPlayer`, `PlayerService`.
  Copie jouée (`PlayerViewModel`) : `Lunges.filter` puis `Flex.withFlex` ; progression remappée par `Lunges.savedIndex`.
- `transfer/` : `ImportIntents.parse` (pur : `kalisto://import` + extra ou `?payload=`, VIEW/SEND) → `ImportInbox`
  → `ImportRoute` ; `ImportReader`, `DataExport`. `update/` : purs (`WhatsNew`, `Changelog.section` sur CHANGELOG.md
  copié en asset par la tâche `copyChangelogAsset`) + `UpdateManager`. Thème : `ThemeMode.isDark` → `MainActivity`.
- `permissions/AppPermission` (relue à ON_RESUME) ; `ui/<ecran>/` écran + ViewModel (`toRoute`), `ui/navigation/`, `ui/components/`.
- Tests JVM purs + Robolectric (`ui/AppSmokeTest`, `ui/TransferFlowTest`, `KalistoMigrationTest`) ; `testTag`.
  Animations : états lus au dessin (`drawWithCache`, `graphicsLayer {}`), infinies via `withInfiniteAnimationFrameNanos`.
## Format d'échange (PWA web `main` + appli Android `material-design`, la référence)
- Export = `gatherAllData()` : `{app:'calisthenie-maison', version:1, exportedAt (ISO UTC ms), sessions,
  customExos, settings, equipment, logs}`, clés dans cet ordre ; SUR-ENSEMBLE lu par les deux versions.
- Import : JSON ou base64url(gzip), `cleanData` strict (refus en bloc ; entrée web = sortie exacte de la PWA)
  + champs MD : `sides`, `reps` (null|int[], pas d'actual* inventé), `feeling`/`note`, réglages `soundProfile,
  theme,warmup,warmupMode,avoidLunges` ; ignorés : `lastSeenBuild,updateAvailable,updateCheckedAt`.
- Séance `{id,name,restBetween?,exos:[{libId,name,icon,type,sets,val,rest,sides?}]}` ; perso `{…,custom:true,
  equip?,level?,bandTip?,muscles?,tips?,sides?}` ; suivi : id vide/dupliqué possible, `dateISO` brut.
- PWA modifiée : relancer les scripts `tools/` ; tout écart JS/Kotlin casse les tests golden.
## Versions et release
- `VERSION` = `versionName` ; `versionCode` = `GITHUB_RUN_NUMBER`. Release : incrémenter `VERSION`,
  ajouter `## X.Y.Z` au `CHANGELOG.md` dans une PR ; à la fusion, la CI
  ([Karelisio/ci-android](https://github.com/Karelisio/ci-android), check requis `android / valide`) publie l'APK. Signature locale : `KEYSTORE_*`, `KEY_*`.
- AGP 9 (Kotlin intégré, pas de plugin kotlin.android), KSP 2.3, compileSdk 37.2, targetSdk 36, minSdk 26.
## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

Rules:
- When graphify-out/graph.json exists, use the graph before your first grep, search or source-file read for a codebase question, and put this rule in every subagent prompt that explores code. For a precise structural lookup, run a terse `file:line` command — `graphify def NAME`, `graphify callers NAME` / `graphify callees NAME` (add `--depth 3` for callers of callers), `graphify chain FROM TO`, `graphify importers FILE`, `graphify tests NAME`, or `graphify outline FILE`; `callers` already cross-checks with rg, so do not grep again to confirm. Use `graphify query "<question>"` for a broad question about how a feature spans files. Read raw files only for the lines these commands point to. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. When the answer is under a Markdown heading, `graphify section "<heading>"` prints that section's text, so the .md need not be opened. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
- A committed graphify-out/graph.json is rewritten whole on every build, so a large diff to it in a pull request is expected. Do not flag it as churn or suggest skipping the graph rebuild or its hooks.
