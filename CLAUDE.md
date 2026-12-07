# Kalisto — consignes pour Claude

Appli Android native de calisthénie (package `com.karelisio.kalisto`), refonte de la PWA
« Calisthénie Maison ». Locale, sans compte, interface en français.

## Standards
- Kotlin + Jetpack Compose, Material 3 Expressive (`MaterialExpressiveTheme`, `MotionScheme`,
  `MaterialShapes`) ; couleurs dynamiques avec repli sur le schéma orange/corail (`ui/theme`).
- Tous les textes visibles en français, dans `res/values/strings.xml` (jamais en dur).
- Dépendances et plugins UNIQUEMENT via `gradle/libs.versions.toml` ; versions stables
  (pré-version seulement si une API M3 Expressive l'exige, à justifier en commentaire).
- Respecter « Supprimer les animations » : lire `LocalReduceMotion` (ui/theme/ReduceMotion.kt).
- Edge-to-edge : gérer les insets (Scaffold racine = bas/côtés, LargeTopAppBar = haut).
- Pas de Play Store : APK signé distribué par GitHub Releases.
- Ne JAMAIS perdre de données utilisateur : migrations Room testées, import non destructif
  (sauvegarde/annulation possibles), pas de `fallbackToDestructiveMigration`.
- Toujours le MÊME keystore de signature (sinon les mises à jour ne s'installent plus).
- Rien de sensible commité (keystore, mots de passe, local.properties).

## Commandes
```bash
export ANDROID_HOME=/chemin/vers/android-sdk   # ou sdk.dir dans local.properties
./gradlew assembleDebug assembleRelease lint testDebugUnitTest
```
Release signée en local : variables `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`,
`KEY_PASSWORD` ; sans elles, `assembleRelease` produit un APK non signé.

## Architecture (`app/src/main/java/com/karelisio/kalisto/`)
- `KalistoApp` (Application) instancie `AppContainer` (DI manuelle, pas de Hilt).
- `ui/<ecran>/` (sessions, tracking, stats, settings), `ui/navigation/` (routes typées
  `@Serializable`), `ui/components/`, `ui/theme/`.
- `update/` : version de l'appli (`AppVersion`), futur contrôle des GitHub Releases.
- À créer quand ils serviront : `data/` (Room, DataStore — jalon 2), `library/` (exercices
  intégrés), `exchange/` (format JSON PWA), `transfer/` (import/export), `player/` (séance en cours).

## Format d'échange avec la PWA
JSON produit par `gatherAllData()` de la PWA :
`{ app: 'calisthenie-maison', version: 1, exportedAt, sessions, customExos, settings, equipment, logs }`.
Import tolérant (sections absentes ignorées, comme `applyData`). Schéma détaillé au jalon 2.

## Versions et release
- `VERSION` (racine) = source unique de `versionName` ; `versionCode` = `GITHUB_RUN_NUMBER`.
- Release : incrémenter `VERSION`, ajouter `## X.Y.Z` dans `CHANGELOG.md`, pousser sur `main`.
  Le workflow `.github/workflows/android.yml` voit que le tag `vX.Y.Z` manque, signe l'APK
  (secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`), crée le tag
  et la GitHub Release avec `kalisto-vX.Y.Z.apk`. Sinon : build de vérification non signé.
- Outils : AGP 9 (Kotlin intégré, ne pas appliquer `org.jetbrains.kotlin.android`), Gradle 9,
  compileSdk 37.2 (exigé par les AndroidX récentes), targetSdk 36, minSdk 26.

## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

Rules:
- When graphify-out/graph.json exists, use the graph before your first grep, search or source-file read for a codebase question, and put this rule in every subagent prompt that explores code. For a precise structural lookup, run a terse `file:line` command — `graphify def NAME`, `graphify callers NAME` / `graphify callees NAME` (add `--depth 3` for callers of callers), `graphify chain FROM TO`, `graphify importers FILE`, `graphify tests NAME`, or `graphify outline FILE`; `callers` already cross-checks with rg, so do not grep again to confirm. Use `graphify query "<question>"` for a broad question about how a feature spans files. Read raw files only for the lines these commands point to. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. When the answer is under a Markdown heading, `graphify section "<heading>"` prints that section's text, so the .md need not be opened. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
- A committed graphify-out/graph.json is rewritten whole on every build, so a large diff to it in a pull request is expected. Do not flag it as churn or suggest skipping the graph rebuild or its hooks.
