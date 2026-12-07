# Kalisto

Application Android de calisthénie à la maison : séances, suivi, statistiques.
Refonte native (Kotlin, Jetpack Compose, Material 3 Expressive) de la PWA
« Calisthénie Maison ». Tout reste sur le téléphone : pas de compte, pas de serveur.

## Installation (proches)

1. Sur le téléphone, ouvrir la page **Releases** du dépôt (github.com/Karelisio/Kalisto/releases)
   et télécharger le fichier `kalisto-vX.Y.Z.apk` de la dernière version.
2. À l'ouverture, Android demande d'**autoriser l'installation d'applis inconnues** pour le
   navigateur (ou le gestionnaire de fichiers) : accepter, puis ouvrir l'APK et confirmer.
3. Au premier lancement, une courte présentation propose de récupérer les données de la version
   web et d'accorder les autorisations utiles (notifications, alarmes exactes, installation des
   mises à jour, exclusion de l'économie de batterie). Tout reste modifiable dans
   **Réglages → Autorisations** ; la présentation se relance depuis les Réglages.

**Récupérer ses données de la version web** (https://karelisio.github.io/Calisthenie-Maison/) :

- *En un tap* : sur ce téléphone, ouvrir la version web **dans Chrome** (bouton « Ouvrir la version
  web » de la présentation) et toucher « Transférer mes données » : Kalisto s'ouvre sur l'écran
  d'import avec le résumé (« 6 séances, 3 exercices perso, 42 entrées de suivi »), il reste à confirmer.
- *Par fichier ou texte* : exporter depuis la version web, puis dans Kalisto **Réglages → Importer
  des données** (choisir le fichier, coller le texte, ou partager le fichier `.json` vers Kalisto).
- Si Kalisto contient déjà des données personnelles, choisir **Remplacer** ou **Fusionner**
  (garde tes données et ajoute celles importées, dédoublonnées). Un bandeau « Annuler l'import »
  reste affiché dans les Séances tant qu'on n'a pas touché « Garder ».

**Mises à jour** : Kalisto vérifie lui-même la dernière Release (au plus toutes les 6 h) et propose
« Mettre à jour » : téléchargement puis installation par-dessus, sans perte de données
(**Réglages → Rechercher une mise à jour** pour forcer). La première fois, Android demande
d'autoriser Kalisto à installer des applis. Sauvegarde : **Réglages → Exporter mes données**.

**Téléphones Honor / Huawei (MagicOS)** : pour que le minuteur continue écran éteint, ouvrir
Paramètres → Batterie → Lancement des applis → Kalisto, passer en gestion **manuelle** et laisser
« Exécution en arrière-plan » activée ; autoriser aussi les notifications de Kalisto.

## Étapes manuelles

Pour que le workflow publie des APK signés, ajouter dans
**Settings → Secrets and variables → Actions** les 4 secrets suivants, à partir d'un keystore
existant :

| Secret | Contenu |
| --- | --- |
| `KEYSTORE_BASE64` | le keystore encodé : `base64 -w0 mon.jks` |
| `KEYSTORE_PASSWORD` | mot de passe du keystore |
| `KEY_ALIAS` | alias de la clé |
| `KEY_PASSWORD` | mot de passe de la clé |

**Important :** garder **toujours le même keystore** (et le sauvegarder en lieu sûr) : un APK signé avec
une autre clé ne peut pas mettre à jour l'appli déjà installée.

Publier une version : changer `VERSION`, ajouter la section `## X.Y.Z` dans `CHANGELOG.md`,
pousser sur `main`.

## Choix d'implémentation

- **Validation identique à la PWA** : le bloc VALIDATION de la PWA (`cleanData` et ses `clean*`)
  est porté à l'identique (`exchange/Clean.kt`) : mêmes bornes, mêmes messages, même ordre des
  clés, même lecture des nombres que JavaScript. Des tests différentiels comparent le port à la
  vraie fonction JS (`tools/gen_golden.mjs`) et à un vrai export de la PWA (`tools/gen_pwa_fixture.mjs`).
- **Réglages exportés limités à `sound` et `vibrate`** : l'export natif reste identique à celui de
  la PWA ; les réglages propres à l'appli (synthèse vocale…) ne sortent pas et sont conservés à
  l'import.
- **Import** : texte JSON collé (comme la PWA) ou forme compacte base64url(gzip). Contrôle strict :
  un seul élément invalide fait refuser le tout, sans rien modifier.
  - *Remplacer* : chaque section présente remplace la section actuelle (comme la PWA) ; proposé
    sans question si l'appli ne contient que les séances par défaut, sans suivi ni exercice perso.
  - *Fusionner* : séances et exercices perso dédoublonnés par id (la version importée remplace
    celle de même id ; ordre : existants puis nouveaux) ; suivi complété des entrées absentes ;
    réglages et équipement importés s'ils sont présents. Les ids en double sont régénérés.
- **Entrées de suivi sans id** : les anciennes versions de la PWA ont pu en créer (id vide ou
  dupliqué). Elles ne servent donc jamais de clé (clé interne + position) ; en fusion, une entrée
  sans id est ajoutée sauf si une entrée strictement identique existe déjà. La date (`dateISO`)
  est gardée telle quelle.
- **Sauvegarde d'import en fichier** : avant chaque import, l'état actuel est écrit au format
  d'échange dans `import_backup.json` (écriture atomique). « Annuler l'import » le relit avec la
  validation tolérante ; « Garder » masque seulement le bouton, la copie reste jusqu'au prochain
  import.
- **Lien de transfert de la version web** : la PWA ouvre
  `intent://import#Intent;scheme=kalisto;package=com.karelisio.kalisto;S.payload=<base64url(gzip(JSON))>;S.browser_fallback_url=…;end`.
  Chrome lance Kalisto (`kalisto://import`, extra `payload`), qui affiche le résumé avant tout
  changement. Kalisto reçoit aussi les fichiers `.json` partagés ou ouverts (taille max 20 Mo) et le
  texte partagé ; le presse-papiers n'est lu qu'au toucher de « Coller » (pas d'alerte système).
- **Mise à jour in-app** : `GET api.github.com/repos/Karelisio/Kalisto/releases/latest`, comparaison
  semver du tag `vX.Y.Z` avec la version installée, APK `kalisto-v*.apk` téléchargé dans le cache
  (taille vérifiée, même identifiant d'appli), installé par une session PackageInstaller. « Plus
  tard » ignore cette version jusqu'à la suivante. Pas de vérification automatique en debug.
- **Stockage** : Room 3 (listes, une transaction par import, schémas exportés pour des
  migrations testées) et DataStore (réglages, équipement, indicateurs). Séances par défaut semées
  une seule fois, comme la PWA : une liste vidée ne se re-remplit pas.
- **Lecteur de séance** : moteur pur (`player/engine/`) porté du bloc PLAYER de la PWA, sur une
  horloge monotone (`elapsedRealtime`) : le temps restant se calcule depuis l'heure de fin, la pause
  garde les millisecondes exactes (aucune dérive) et un changement d'heure n'a pas d'effet. Des
  tests golden rejouent la séance JS réelle (`tools/gen_player_golden.mjs`) sur les 6 séances.
- **Minuteur en arrière-plan** : la séance vit dans le processus (`SessionPlayer`), menée par un
  service de premier plan `specialUse` (« Minuteur de séance d'entraînement ») qui fait les ticks,
  tient un WakeLock partiel borné à la durée de l'étape (+10 s) et affiche une notification à
  décompte natif avec Pause/Reprendre, Passer, Série faite. Sans permission de notification, le
  minuteur fonctionne quand même. Hors Play Store, le type `specialUse` n'a pas à être justifié.
- **Sons et voix** : bips `ToneGenerator` sur le flux d'alarme (audibles écran éteint, même avec
  le volume média à zéro), vibrations aux mêmes moments que la PWA, annonces vocales fr-FR
  (« Dernière série », « Repos N secondes », « Séance terminée ») qui baissent la musique
  (focus audio transitoire *may duck*) ; chacun suit son réglage.
- **Écarts assumés avec la PWA** : ±15 s sur le repos réarment les bips 3-2-1 ; « Recommencer »
  relance l'étape en cours ; les valeurs réelles du bilan sont plafonnées à 9999 ; quitter le bilan
  demande confirmation ; le suivi est trié par date et groupé par mois (date illisible : affichée
  brute, en fin de liste) ; supprimer une entrée ou tout le suivi se fait sans question mais avec
  « Annuler » (l'entrée revient à sa place).
