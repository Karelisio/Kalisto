# Kalisto

Application Android de calisthénie à la maison : séances, suivi, statistiques.
Refonte native (Kotlin, Jetpack Compose, Material 3 Expressive) de la PWA
« Calisthénie Maison ». Tout reste sur le téléphone : pas de compte, pas de serveur.

## Installation (proches)

1. Sur le téléphone, ouvrir la page **Releases** du dépôt et télécharger le fichier
   `kalisto-vX.Y.Z.apk` de la dernière version.
2. À l'ouverture, Android demande d'**autoriser l'installation d'applis inconnues** pour le
   navigateur (ou le gestionnaire de fichiers) : accepter.
3. Ouvrir l'APK et confirmer l'installation. Les mises à jour s'installent de la même façon,
   par-dessus l'ancienne version, sans perte de données.

Transfert des données depuis la PWA : **à venir**.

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
- **Stockage** : Room 3 (listes, une transaction par import, schémas exportés pour des
  migrations testées) et DataStore (réglages, équipement, indicateurs). Séances par défaut semées
  une seule fois, comme la PWA : une liste vidée ne se re-remplit pas.
