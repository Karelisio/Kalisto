package com.karelisio.kalisto.exchange

import com.karelisio.kalisto.domain.AppData
import com.karelisio.kalisto.domain.CustomExo
import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Feeling
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogExo
import com.karelisio.kalisto.domain.LogReview
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.domain.Settings
import com.karelisio.kalisto.domain.SoundProfile
import com.karelisio.kalisto.domain.ThemeMode
import com.karelisio.kalisto.domain.WarmupMode
import java.time.Instant

/**
 * Jeu de données domaine fixe (cas limites compris) pour les allers-retours natif → PWA web
 * et natif → version material-design : formats web et MD mêlés (séances avec ou sans
 * `sides`, échauffement `w_…` et étirement `s_…`, suivi `actualSets` et suivi `reps`).
 */
object NativeDataset {

    val EXPORTED_AT: Instant = Instant.parse("2026-12-01T08:30:00Z")

    private fun exo(libId: String, name: String, icon: String, type: ExoType, sets: Int, value: Int, rest: Int, sides: Boolean? = null) =
        SessionExo(libId, name, icon, type, sets, value, rest, sides)

    /** Ligne du suivi au format material-design : `reps` (null = comme prévu), sans actualSets/actualVal. */
    private fun md(name: String, icon: String, type: ExoType, sets: Int, value: Int, reps: List<Int>?) =
        LogExo(name, icon, type, sets, value, completed = reps == null || reps.all { it >= value }, reps = reps, hasReps = true)

    /** Les 17 libellés de MUSCLE_OPTIONS moins 3 : plus que les 12 muscles admis par le web. */
    val MD_MUSCLES = listOf(
        "Abdominaux", "Avant-bras", "Dos", "Épaules", "Fessiers", "Fessiers (moyen)", "Fléchisseurs de hanche", "Hanches",
        "Ischio-jambiers", "Lombaires", "Mollets", "Obliques", "Quadriceps", "Trapèzes",
    )

    private fun done(name: String, icon: String, type: ExoType, sets: Int, value: Int, completed: Boolean = true) =
        LogExo(name, icon, type, sets, value, completed, if (completed) sets else sets - 1, if (completed) value else 0)

    val data = AppData(
        sessions = listOf(
            Session("s_full", "Full Body Débutant", exos = listOf(
                exo("squat", "Squats", "🦵", ExoType.REPS, 3, 15, 45),
                exo("plank", "Gainage (Planche)", "🧘", ExoType.TIME, 3, 30, 30),
            )),
            Session("s_legacy", "Routine v1", restBetween = 30.0, exos = listOf(
                exo("pushup", "Pompes", "💪", ExoType.REPS, 1, 1, 0),
            )),
            Session("s_frac", "Repos fractionnaire", restBetween = 1.5, exos = listOf(
                exo("", "Étirements libres", "⭐", ExoType.TIME, 99, 9999, 3600),
            )),
            Session("s_mq5x2ab3cdef", "Circuit 🛋️ « salon »", restBetween = 0.0, exos = listOf(
                exo("custom_1700000000000", "Pompes archer", "🏹", ExoType.REPS, 4, 6, 90),
                exo("jump_squat", "Squats sautés", "👨‍👩‍👧‍👦", ExoType.REPS, 3, 12, 60),
            )),
            // Séance créée dans la version material-design : `sides` partout, échauffement et étirement.
            Session("s_1796000000000", "Jambes unilatérales", exos = listOf(
                exo("w_ankles", "Rotations de chevilles", "🦶", ExoType.TIME, 3, 20, 30, sides = true),
                exo("pistol_squat_assisted", "Pistol Squat assisté", "🤝", ExoType.REPS, 3, 6, 60, sides = true),
                exo("squat", "Squats", "🦵", ExoType.REPS, 3, 15, 45, sides = false),
                exo("custom_1796000500000", "Chaise murale unijambe", "⭐", ExoType.TIME, 2, 30, 45, sides = true),
                exo("s_quads", "Étirement quadriceps (debout)", "🦵", ExoType.TIME, 1, 30, 15, sides = true),
            )),
        ),
        customExos = listOf(
            CustomExo(
                id = "custom_1700000000000", name = "Pompes archer", cat = "Haut du corps – Push", type = ExoType.REPS,
                icon = "🏹", sets = 3, value = 6, rest = 90, equip = "pullupBar", level = "Avancé",
                bandTip = "Élastique sous la poitrine.", muscles = (1..12).map { "Muscle $it" },
                tips = listOf("Un bras tendu sur le côté.", "Alterne les côtés."),
            ),
            CustomExo("custom_1700000500000", "Gainage dynamique", "Abdos / Core", ExoType.TIME, "⭐", 3, 40, 20),
            CustomExo("custom_bands", "Pont fessier élastique", "Bas du corps", ExoType.REPS, "🍑", 3, 15, 45,
                equip = "bands", bandTip = "Élastique au-dessus des genoux."),
            // Créé dans la version material-design : unilatéral, 14 muscles cochés.
            CustomExo("custom_1796000500000", "Chaise murale unijambe", "Bas du corps", ExoType.TIME, "⭐", 3, 30, 45,
                muscles = MD_MUSCLES, sides = true),
            CustomExo("custom_1796000600000", "Tirage élastique", "Haut du corps – Pull", ExoType.REPS, "⭐", 3, 12, 45,
                muscles = listOf("Dos", "Biceps")),
        ),
        // Réglages material-design différents des défauts ; tts : natif, non exporté.
        settings = Settings(
            sound = false, vibrate = true, soundProfile = SoundProfile.SHARP, theme = ThemeMode.DARK, warmup = false,
            warmupMode = WarmupMode.LONG, avoidLunges = true, tts = false,
        ),
        equipment = Equipment(pullupBar = true, bands = true),
        logs = listOf(
            Log("log_1796064312345", "Full Body Débutant", "2026-11-30T18:45:12.345Z", listOf(
                done("Squats", "🦵", ExoType.REPS, 3, 15),
                done("Gainage (Planche)", "🧘", ExoType.TIME, 3, 30, completed = false),
            )),
            Log("", "Séance", "2026-02-14T07:30:00Z", emptyList()), // id vide (très ancienne entrée)
            Log("log_1796064312345", "Routine v1", "2026-11-30T18:45:12.345Z", listOf(done("Pompes", "💪", ExoType.REPS, 1, 1))),
            Log("log_old", "Repos fractionnaire", "2025-01-05", listOf(done("Étirements libres", "⭐", ExoType.TIME, 99, 9999))),
            Log("log_nodate", "Circuit 🛋️ « salon »", "", listOf(
                LogExo("Pompes archer", "🏹", ExoType.REPS, 0, 0, false, 0, 0),
            )),
            // Suivi material-design : détail par série, ressenti et note (multiligne, emoji).
            Log("log_1796158800000", "Jambes unilatérales", "2026-12-01T19:00:00.000Z", listOf(
                md("Rotations de chevilles", "🦶", ExoType.TIME, 3, 20, null),
                md("Pistol Squat assisté", "🤝", ExoType.REPS, 3, 6, listOf(6, 5, 0)),
                md("Squats", "🦵", ExoType.REPS, 3, 15, listOf(15, 16, 15)),
                md("Chaise murale unijambe", "⭐", ExoType.TIME, 2, 30, listOf(32, 28)),
            ), review = LogReview(Feeling.HARD, "Genou gauche sensible 🦵\nÀ refaire avec plus de repos.")),
            // Bilan MD sans ressenti ni note : `feeling: null, note: ""`.
            Log("log_1796245200000", "Jambes unilatérales", "2026-12-02T19:00:00.000Z", listOf(
                md("Squats", "🦵", ExoType.REPS, 3, 15, null),
            ), review = LogReview()),
            Log("log_1796331600000", "Full Body Débutant", "2026-12-03T19:00:00.000Z", listOf(
                md("Squats", "🦵", ExoType.REPS, 3, 15, listOf(15, 15, 15)),
            ), review = LogReview(Feeling.EASY, "")),
        ),
    )
}
