# Kalisto — consignes pour Claude

Appli Android native de calisthénie (`com.karelisio.kalisto`), refonte de la PWA « Calisthénie
Maison » (dépôt voisin `../Calisthenie-Maison`, lecture seule). Locale, sans compte, en français.

## Standards
- Kotlin + Compose, Material 3 Expressive ; couleurs dynamiques, repli orange/corail (`ui/theme`).
- Textes visibles en français dans `res/values/strings.xml` ; respecter `LocalReduceMotion`.
- Dépendances UNIQUEMENT via `gradle/libs.versions.toml`, versions stables (exception justifiée).
- Edge-to-edge : Scaffold racine = bas/côtés, LargeTopAppBar = haut. APK via GitHub Releases.
- Ne JAMAIS perdre de données : migrations Room testées (schémas `app/schemas` commités), pas de
  `fallbackToDestructiveMigration`, import sauvegardé puis annulable. Même keystore toujours ;
  rien de sensible commité (keystore, mots de passe, local.properties).

## Commandes
```bash
export ANDROID_HOME=/chemin/vers/android-sdk   # ou sdk.dir dans local.properties
./gradlew assembleDebug assembleRelease lint testDebugUnitTest
node tools/extract_library.mjs   # EXO_LIB… de la PWA → app/src/main/assets/library.json
node tools/gen_pwa_fixture.mjs   # export réel de la PWA (Playwright) → test/resources/fixtures
node tools/gen_golden.mjs        # sorties du cleanData JS → test/resources/golden
./gradlew testDebugUnitTest -Pkalisto.updateGolden=true  # réécrit golden/native_export.json
```
Release signée en local : `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
## Architecture (`app/src/main/java/com/karelisio/kalisto/`)
- `KalistoApp` → `AppContainer` (DI manuelle) : `repository`, `library`, `viewModelFactory`.
- `domain/` pur (`SessionMath` = calculs de `renderHome`, `Catalog` filtres, `ExoBounds`) ;
  `library/` ; `exchange/` format PWA (`Clean` = port exact du bloc VALIDATION) ; `data/`
  `KalistoRepository` (save/delete/restore en transaction), Room 3, DataStore, sauvegarde d'import.
- `ui/<ecran>/` écran + ViewModel (args de route : `SavedStateHandle.toRoute`) ; `ui/navigation/`
  routes typées + `sharedSessionBounds` ; `ui/components/`. À venir `transfer/`, `player/`.

## Format d'échange avec la PWA
- Export = `gatherAllData()` : `{app:'calisthenie-maison', version:1, exportedAt (ISO UTC ms),
  sessions, customExos, settings:{sound,vibrate}, equipment, logs}`, clés dans cet ordre.
- Import : JSON brut ou base64url(gzip(JSON)), puis `cleanData` strict (refus en bloc, message
  « séance n°2 : aucun exercice ») ; relecture/annulation en non strict. Sections absentes ignorées.
- Séance `{id,name,restBetween?,exos:[{libId,name,icon,type,sets,val,rest}]}` ; perso
  `{id,name,cat,type,icon,sets,val,rest,custom:true,equip?,level?,bandTip?,muscles?,tips?}` ;
  suivi `{id,sessionName,dateISO,exercises:[{name,icon,type,plannedSets,plannedVal,completed,
  actualSets,actualVal}]}` : id de suivi vide ou dupliqué possible, `dateISO` gardé brut.
- PWA modifiée : relancer les scripts `tools/` ; tout écart JS/Kotlin casse `GoldenCleanTest`.

## Versions et release
- `VERSION` = `versionName` ; `versionCode` = `GITHUB_RUN_NUMBER`. Release : incrémenter `VERSION`,
  ajouter `## X.Y.Z` au `CHANGELOG.md`, pousser sur `main` (le workflow signe, tague et publie).
- AGP 9 (Kotlin intégré : ne pas appliquer `org.jetbrains.kotlin.android`), KSP 2.3, Gradle 9,
  compileSdk 37.2, targetSdk 36, minSdk 26.

## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

Rules:
- When graphify-out/graph.json exists, use the graph before your first grep, search or source-file read for a codebase question, and put this rule in every subagent prompt that explores code. For a precise structural lookup, run a terse `file:line` command — `graphify def NAME`, `graphify callers NAME` / `graphify callees NAME` (add `--depth 3` for callers of callers), `graphify chain FROM TO`, `graphify importers FILE`, `graphify tests NAME`, or `graphify outline FILE`; `callers` already cross-checks with rg, so do not grep again to confirm. Use `graphify query "<question>"` for a broad question about how a feature spans files. Read raw files only for the lines these commands point to. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. When the answer is under a Markdown heading, `graphify section "<heading>"` prints that section's text, so the .md need not be opened. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
- A committed graphify-out/graph.json is rewritten whole on every build, so a large diff to it in a pull request is expected. Do not flag it as churn or suggest skipping the graph rebuild or its hooks.
