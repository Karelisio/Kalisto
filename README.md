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

<!-- À compléter au fil des jalons. -->
