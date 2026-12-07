# Changelog

Toutes les versions notables de Kalisto. Le workflow de release publie la section
`## X.Y.Z` correspondant au fichier `VERSION` comme notes de la GitHub Release.

## 0.3.0

- Bibliothèque à trois onglets : 🔥 Échauffement, 💪 Exercices et 🧘 Étirements, avec leurs catégories, une recherche sans accents (chaque mot compte : « pompes triceps ») et des badges « ↔ unilatéral » et « 🦵 fente ».
- Échauffements et étirements ajoutables à tes séances (recherche sur les trois onglets dans le sélecteur) ; un échauffement se fait en durée ou en répétitions, et « un côté puis l'autre » se règle exercice par exercice.
- « Éviter les fentes » (Mon équipement) : en cas de gêne au genou, les fentes sont grisées dans la bibliothèque et retirées des séances au moment de les jouer, sans toucher aux séances enregistrées.
- Exercices perso : muscles à choisir dans une liste (en plus de la saisie libre) et option « Unilatéral » pour les exercices en durée.
- Thème clair, sombre ou système dans les Réglages.
- Séances réordonnables par glisser (poignée de chaque carte) ou « Monter / Descendre » ; l'ordre est gardé et exporté.
- « ✨ Nouveautés » : ce qui a changé s'affiche une fois après chaque mise à jour, et reste consultable dans les Réglages.
- Échauffement et étirements automatiques avant et après chaque séance, choisis selon les muscles travaillés et ton équipement (Court ~3 min ou Long ~7 min, bouton 🔥 dans Séances et dans les Réglages) ; jamais enregistrés dans la séance ni dans le suivi.
- Exercices unilatéraux : pause « Changez de côté » de 5 s à mi-temps (avec bips, passable), ou entre les deux côtés d'une série à répétitions.
- « Rep max » : passer une série à répétitions demande combien tu en as fait, écrit tout de suite dans le bilan.
- Bilan : ressenti (😌 Trop facile, 👌 Parfait, 🥵 Trop dur) et note libre, visibles dans le suivi.
- Conseils consultables en pleine séance : le chrono se met en pause puis repart 3 s après (au repos, ceux du prochain exercice).
- Cinq sonorités de bips au choix (Classique, Grave, Aigu, Doux, Net), à écouter dans les Réglages.
- Durée estimée des séances incluant l'échauffement et les étirements.
- Import sans perte depuis l'appli Android « material-design » : exercices unilatéraux, détail des répétitions série par série, ressenti et note du bilan, réglages (sonorité, thème, échauffement, éviter les fentes) ; l'export reste lisible par la version web et par l'appli Android.
- Bibliothèque de l'appli Android : 43 exercices (5 nouveaux), 30 échauffements et 20 étirements reconnus dans les séances importées.
- Bilan détaillé série par série (« Fait comme prévu » ou une case par série) ; le suivi affiche « 12 · 10 · 8 ».
- Lien `kalisto://import?payload=…` accepté (charge dans l'adresse), en plus du lien de la version web.
- Stats : jours d'affilée et record, calendrier des 17 dernières semaines (touche un jour pour le détail), séances par semaine, volume par muscle sur 4 semaines, records perso par exercice ; graphiques animés.
- Progression suggérée dans le bilan : « +1 rep » ou « +5 s » sur un exercice réussi deux fois de suite, appliquée seulement si tu l'acceptes.
- Rappels d'entraînement : jours et heure au choix, notification avec « Démarrer » la prochaine séance, reprogrammés après un redémarrage ou un changement d'heure.
- Health Connect (optionnel, désactivé par défaut) : chaque séance enregistrée y est ajoutée ; nouvelle page dans la présentation et l'écran Autorisations.
- Widget d'écran d'accueil redimensionnable : jours d'affilée et prochaine séance, à démarrer en un tap ; couleurs de ton fond d'écran.
- Confettis à la fin de chaque séance dans le bilan, anneau du minuteur plus fluide, apparition en cascade de l'historique.
- Finitions : textes, accessibilité et respect du réglage « Supprimer les animations » partout.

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
