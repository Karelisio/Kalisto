# Kalisto

Application Android de calisthénie à la maison : séances, suivi, statistiques.
Refonte native (Kotlin, Jetpack Compose, Material 3 Expressive) de la PWA
« Calisthénie Maison ». Tout reste sur le téléphone : pas de compte, pas de serveur.

## Fonctionnalités

- **Séances** : 6 séances par défaut, création et édition (glisser pour réordonner les exercices
  comme les séances), durée estimée et muscles travaillés.
- **Bibliothèque à 3 onglets** (🔥 Échauffement · 💪 Exercices · 🧘 Étirements) : 43 exercices,
  30 échauffements et 20 étirements avec fiches conseils, recherche sans accents, badges
  unilatéral / fente / matériel ; tous ajoutables à une séance (échauffement en durée ou en
  répétitions) ; exercices perso (catégorie, muscles, unilatéral) ; équipement et option
  « Éviter les fentes » (gêne au genou) qui filtrent la bibliothèque et les séances jouées.
- **Échauffement et étirements automatiques** (Court ~3 min / Long ~7 min) choisis selon les
  muscles de la séance et l'équipement, inclus dans la durée estimée.
- **Lecteur** lisible de loin : anneau qui se vide en continu et pulse sur les 3 dernières
  secondes, forme et couleur qui basculent entre travail et repos, pause « Changez de côté »
  des exercices unilatéraux, « Rep max » sur une série ratée, conseils en pleine séance, bips
  (5 sonorités), vibrations, annonces vocales ; continue écran verrouillé (notification de contrôle).
- **Bilan** avec confettis et compteurs animés, détail série par série, ressenti et note,
  progression suggérée (« +1 rep », « +5 s »).
- **Suivi** (historique groupé par mois, suppression annulable) et **Stats** (jours d'affilée,
  calendrier, séances par semaine, volume par muscle, records).
- **Widget** d'écran d'accueil : jours d'affilée et prochaine séance, à démarrer en un tap.
- **Rappels** d'entraînement, **Health Connect** (facultatif), transfert depuis la version web
  (iPhone) et l'appli Android « material-design » sans perte, import / export, mises à jour
  dans l'appli.
- Couleurs dynamiques (Android 12+), thème clair / sombre / système (**Réglages → Thème**),
  « ✨ Nouveautés » après chaque mise à jour, animations désactivées si « Supprimer les
  animations » est activé dans l'accessibilité d'Android.

## Installation (proches)

1. Sur le téléphone, ouvrir la page **Releases** du dépôt (github.com/Karelisio/Kalisto/releases)
   et télécharger le fichier `kalisto-vX.Y.Z.apk` de la dernière version.
2. À l'ouverture, Android demande d'**autoriser l'installation d'applis inconnues** pour le
   navigateur (ou le gestionnaire de fichiers) : accepter, puis ouvrir l'APK et confirmer.
3. Au premier lancement, une courte présentation propose de récupérer les données de la version
   web et d'accorder les autorisations utiles (notifications, alarmes exactes, installation des
   mises à jour, exclusion de l'économie de batterie, Health Connect facultatif). Tout reste modifiable dans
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

**Stats, rappels, Health Connect** : l'onglet **Stats** montre les jours d'affilée, un calendrier
des séances, les séances par semaine, le volume par muscle et les records. **Réglages → Rappels
d'entraînement** programme une notification aux jours et à l'heure choisis (bouton « Démarrer »).
**Réglages → Health Connect** (désactivé par défaut) ajoute chaque séance enregistrée à Health Connect.

**Widget** : appui long sur l'écran d'accueil → Widgets → Kalisto, puis le poser et
l'agrandir à volonté. Petit : les jours d'affilée ; plus grand : aussi la prochaine séance, que
l'on démarre d'un tap (toucher ailleurs ouvre l'appli). Il se met à jour après chaque séance
enregistrée, import ou suppression, et chaque heure pour le changement de jour.

**Téléphones Honor / Huawei (MagicOS)** : pour que le minuteur continue écran éteint, ouvrir
Paramètres → Batterie → Lancement des applis → Kalisto, passer en gestion **manuelle** et laisser
« Exécution en arrière-plan » activée (« Lancement automatique » et « Lancement secondaire »
aussi, pour les rappels et le widget) ; autoriser aussi les notifications de Kalisto. Dans
**Réglages → Autorisations**, accepter l'exclusion de l'optimisation de la batterie.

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

- **Deux versions sources, un format** : la PWA web (branche `main`, utilisateurs iPhone) et
  l'appli Android Capacitor (branche `material-design`, utilisateurs Android) partagent le format
  `gatherAllData()`. La version material-design est la **référence** : bibliothèque
  (`tools/extract_library.mjs` : 43 exercices, 30 échauffements, 20 étirements, constantes) et
  champs du format. Kalisto exporte un **sur-ensemble** lisible par les deux.
- **Validation identique à la PWA** : le bloc VALIDATION de la PWA web (`cleanData` et ses
  `clean*`) est porté à l'identique (`exchange/Clean.kt`) : mêmes bornes, mêmes messages, même
  ordre des clés, même lecture des nombres que JavaScript ; une entrée au format web donne
  exactement la sortie de la PWA (tests différentiels `tools/gen_golden.mjs`, vrai export
  `tools/gen_pwa_fixture.mjs`). Il garde en plus, sans rien perdre, les champs material-design :
  `sides` (exercices de séance et perso), `reps` par série (null ou entiers 0–9999, 200 au plus ;
  pas d'`actualSets`/`actualVal` inventés sur ces lignes), `feeling` (easy/good/hard) et `note`
  (2000 caractères) du bilan, réglages `soundProfile`, `theme`, `warmup`, `warmupMode`,
  `avoidLunges` (valeur inconnue → défaut de l'appli), muscles d'un exercice perso choisis dans
  la liste de l'appli (jusqu'à 17, la PWA web en garde 12). Vérifié sur un vrai export de
  l'appli (`tools/gen_md_fixture.mjs`, séances jouées jusqu'au bilan) et contre son vrai code
  d'import (`tools/gen_md_golden.mjs` : `isValidImportData` + `doImport`).
- **Champs ignorés** : `lastSeenBuild`, `updateAvailable` et `updateCheckedAt` (réglages de
  material-design) sont l'état interne de son programme de mise à jour (dernier journal vu,
  pastille, date de vérification) : ils n'ont pas de sens dans Kalisto, qui a son propre
  mécanisme. L'appli material-design les remet à leur défaut quand elle importe un export Kalisto.
- **Compatibilité avec la PWA web** : elle accepte l'export Kalisto et en ignore les champs
  material-design (elle ne garde que `sound`/`vibrate`, 12 muscles, et met `actualSets`/
  `actualVal` à 0 sur une ligne détaillée série par série). Un import depuis la PWA web ne touche
  pas aux réglages material-design ni à la synthèse vocale (absents de son export).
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
- **Lien de transfert** : la PWA web ouvre
  `intent://import#Intent;scheme=kalisto;package=com.karelisio.kalisto;S.payload=<base64url(gzip(JSON))>;S.browser_fallback_url=…;end`.
  Chrome lance Kalisto (`kalisto://import`, extra `payload`), qui affiche le résumé avant tout
  changement. L'appli material-design peut ouvrir `kalisto://import?payload=…` (repli :
  `#payload=…`) par un simple `startActivity(ACTION_VIEW)` : la catégorie `DEFAULT` suffit, pas
  besoin de `BROWSABLE` ; la charge est lue dans l'URI, sans limite de taille propre à Kalisto. Kalisto reçoit aussi les fichiers `.json` partagés ou ouverts (taille max 20 Mo) et le
  texte partagé ; le presse-papiers n'est lu qu'au toucher de « Coller » (pas d'alerte système).
- **Mise à jour in-app** : `GET api.github.com/repos/Karelisio/Kalisto/releases/latest`, comparaison
  semver du tag `vX.Y.Z` avec la version installée, APK `kalisto-v*.apk` téléchargé dans le cache
  (taille vérifiée, même identifiant d'appli), installé par une session PackageInstaller. « Plus
  tard » ignore cette version jusqu'à la suivante. Pas de vérification automatique en debug.
- **Stockage** : Room 3 (listes, une transaction par import, schémas exportés pour des
  migrations testées) et DataStore (réglages, équipement, indicateurs). Séances par défaut semées
  une seule fois, comme la PWA : une liste vidée ne se re-remplit pas. Base v2 : champs
  material-design en colonnes nullables (absent ≠ null ≠ vide), migration automatique 1 → 2
  testée sur une base v1 remplie (`KalistoMigrationTest`), jamais destructive.
- **Lecteur de séance** : moteur pur (`player/engine/`) porté du bloc PLAYER de la PWA, sur une
  horloge monotone (`elapsedRealtime`) : le temps restant se calcule depuis l'heure de fin, la pause
  garde les millisecondes exactes (aucune dérive) et un changement d'heure n'a pas d'effet. Des
  tests golden rejouent la séance JS réelle (`tools/gen_player_golden.mjs`) sur les 6 séances.
  Ajouts de la version material-design : pause « Changez de côté » (5 s à mi-temps d'un exercice
  `sides` chronométré, ou confirmation entre les deux côtés en répétitions), « Rep max » écrit
  dans le bilan en direct, reprise 3 s après la fermeture des conseils ; étapes d'échauffement /
  étirement sans compteur de séries, hors bilan et hors suivi.
- **Échauffement / étirements** (`domain/flex/Flex`) : port fidèle de `buildWarmupExos` /
  `buildStretchExos` (poids des muscles par séries, 0,45 pour les secondaires, score par
  préfixe, aléa 0,85–1,15 puis complément au hasard, filtre équipement et fentes, mouvements déjà
  dans la séance exclus), hasard injecté. Ajoutés à une copie de la séance au démarrage, jamais
  enregistrés. `tools/gen_flex_golden.mjs` exécute le vrai code avec `Math.random` remplacé par
  mulberry32 (même générateur en Kotlin) : 168 cas (7 séances × court/long × équipement ×
  fentes × 3 graines) et les durées estimées (`estimateFlexSeconds`, `sessionSeconds`).
- **Minuteur en arrière-plan** : la séance vit dans le processus (`SessionPlayer`), menée par un
  service de premier plan `specialUse` (« Minuteur de séance d'entraînement ») qui fait les ticks,
  tient un WakeLock partiel borné à la durée de l'étape (+10 s) et affiche une notification à
  décompte natif avec Pause/Reprendre, Passer, Série faite. Sans permission de notification, le
  minuteur fonctionne quand même. Hors Play Store, le type `specialUse` n'a pas à être justifié.
- **Sons et voix** : bips synthétisés (`player/sound/BeepSynth`, PCM 16 bits : fréquences de la
  PWA transposées par la sonorité choisie, sinus / triangle / carré, attaque de 4 ms anti-clic
  puis décroissance exponentielle comme `exponentialRampToValueAtTime`, gain du profil) joués
  par `AudioTrack` sur l'usage alarme (audibles écran éteint, même avec le volume média à zéro),
  vibrations aux mêmes moments que la PWA, annonces vocales fr-FR (« Échauffement »,
  « Étirements », « Changez de côté », « Dernière série », « Repos N secondes », « Séance
  terminée ») qui baissent la musique (focus audio transitoire *may duck*) ; chacun suit son réglage.
- **Écarts assumés avec la PWA** : ±15 s sur le repos réarment les bips 3-2-1 ; « Recommencer »
  relance l'étape en cours ; les valeurs réelles du bilan sont plafonnées à 9999 ; quitter le bilan
  demande confirmation ; le suivi est trié par date et groupé par mois (date illisible : affichée
  brute, en fin de liste) ; supprimer une entrée ou tout le suivi se fait sans question mais avec
  « Annuler » (l'entrée revient à sa place). Le bilan enregistre au format material-design
  (`reps` par série si détaillé, sinon null ; `feeling` et `note`). Par rapport à la version
  material-design : pas de bouton « Précédent » dans le lecteur ; « Passer » depuis la
  notification passe la série sans demander « Rep max » ; l'option « éviter les fentes » (importée)
  filtre l'échauffement mais pas les exercices de la séance ; le choix de la durée
  d'échauffement passe par une feuille (pas d'appui long sur la puce 🔥).
- **Stats** : calculs purs et testés (`domain/stats/`) sur les entrées dont la date est lisible,
  en jours calendaires du fuseau du téléphone. La série en cours tolère un aujourd'hui encore sans
  séance. Le suivi ne porte que le nom des exercices : leurs muscles sont retrouvés via la séance
  de même nom (son `libId` → bibliothèque ou exercice perso), sinon par nom dans le catalogue.
  Graphe « séances par semaine » avec Vico ; le volume par muscle est un graphe à barres
  horizontales en Compose, Vico 3.4 n'ayant pas d'orientation horizontale.
- **Progression suggérée** : le suivi n'a pas d'id de séance (format PWA : `sessionName`
  seulement). « La fois précédente » est donc la dernière entrée (date la plus récente) portant le
  même nom de séance, et l'exercice y est retrouvé par son nom. Réussi cette fois et la précédente
  → « +1 rep » ou « +5 s » proposé dans le bilan, appliqué à la séance seulement sur « Appliquer »
  (bornes 1–9999). Une séance renommée repart de zéro.
- **Rappels** : une seule alarme à la fois, reprogrammée à chaque déclenchement, au lancement, au
  redémarrage (`BOOT_COMPLETED`), après une mise à jour et un changement d'heure ou de fuseau.
  `setAlarmClock` (le type que Doze et MagicOS respectent le mieux) si « Alarmes et rappels » est
  accordée, sinon `setAndAllowWhileIdle` (quelques minutes de retard possibles). Pas de
  `LOCKED_BOOT_COMPLETED` : les réglages sont lisibles seulement après le déverrouillage. Heure
  inexistante au passage à l'heure d'été : décalée d'une heure ; heure ambiguë : la première.
- **Health Connect** (`connect-client` 1.1.0, optionnel) : seule l'écriture des séances
  d'exercice est demandée. Chaque séance enregistrée depuis le bilan devient un
  `ExerciseSessionRecord` « calisthénie » (titre = nom de séance, début et fin réels du lecteur,
  `clientRecordId` = id de l'entrée du suivi pour ne jamais créer de doublon), « enregistrée
  activement ». Un échec est journalisé sans jamais bloquer l'enregistrement local. Accorder
  l'autorisation depuis l'appli active l'option.
- **Widget** (Jetpack Glance 1.2, `glance-material3`) : `WidgetData` (calcul pur et testé) reprend
  la série des Stats et la séance proposée par « Démarrer » des rappels. Trois tailles
  (`SizeMode.Responsive`), couleurs dynamiques (`GlanceTheme`, repli orange/corail avant
  Android 12), coins arrondis du système (`Scaffold` Glance). Toucher la séance ouvre le lecteur
  par la même voie que la notification de rappel. Rafraîchi par l'appli quand les séances ou le
  suivi changent (seulement si l'affichage change), au changement d'heure ou de fuseau et par
  `updatePeriodMillis` (1 h, changement de jour) ; pas de WorkManager à programmer soi-même
  (Glance l'utilise en interne, aligné sur la dernière version stable).
- **Animations** : toutes passent par `LocalReduceMotion` (réglage système « Supprimer les
  animations »). Les états qui changent à chaque image (anneau du minuteur, morphing, confettis)
  sont lus dans la phase de dessin (`drawWithCache`, `graphicsLayer {}`) : pas de recomposition ni
  d'allocation par image. Confettis : formes `MaterialShapes` préparées une fois, trajectoires en
  forme fermée (gravité, rotation, balancement) calculées à l'instant t, ~2 s, une fois par bilan.
  Transition partagée carte de séance → éditeur / lecteur, listes en cascade sur ressort, retour
  prédictif (Android 13+), haptique discrète sur le lecteur, la série faite et le réordonnancement.
