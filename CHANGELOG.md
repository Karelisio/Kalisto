# Changelog

Toutes les versions notables de Kalisto. Le workflow de release publie la section
`## X.Y.Z` correspondant au fichier `VERSION` comme notes de la GitHub Release.

## 0.2.0

Première version utilisable, à parité avec la version web.

- Séances : liste avec durée estimée et muscles, création et édition (glisser pour réordonner), suppression annulable ; 6 séances par défaut.
- Bibliothèque de 38 exercices avec fiches conseils, exercices perso, équipement qui filtre la bibliothèque.
- Lecteur de séance lisible de loin : minuteur qui continue écran verrouillé (notification de contrôle), bips des 3 dernières secondes, vibration, annonces vocales.
- Bilan de fin et suivi (historique, détail, suppression annulable).
- Transfert depuis la version web en un tap, import d'un fichier ou d'un texte, export ; « Annuler l'import » disponible.
- Présentation au premier lancement et écran Autorisations (notifications, alarmes exactes, installation, batterie).
- Mises à jour directement dans l'appli.

## 0.1.0

- Squelette de l'application Android native (Kotlin, Jetpack Compose, Material 3 Expressive).
- Navigation à 4 onglets : Séances, Suivi, Stats, Réglages (écrans provisoires « Bientôt »).
- Thème orange/corail avec couleurs dynamiques (Android 12+) et mode sombre automatique.
- Écran de démarrage animé et icône adaptative (thème des icônes Android 13+).
- Build, lint, tests et publication d'APK signé via GitHub Actions.
