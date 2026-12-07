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
