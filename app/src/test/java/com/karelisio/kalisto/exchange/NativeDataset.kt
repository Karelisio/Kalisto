package com.karelisio.kalisto.exchange

import com.karelisio.kalisto.domain.AppData
import com.karelisio.kalisto.domain.CustomExo
import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogExo
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.domain.Settings
import java.time.Instant

/** Jeu de données domaine fixe (cas limites compris) pour l'aller-retour natif → PWA. */
object NativeDataset {

    val EXPORTED_AT: Instant = Instant.parse("2026-12-01T08:30:00Z")

    private fun exo(libId: String, name: String, icon: String, type: ExoType, sets: Int, value: Int, rest: Int) =
        SessionExo(libId, name, icon, type, sets, value, rest)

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
        ),
        settings = Settings(sound = false, vibrate = true, tts = false), // tts : non exporté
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
        ),
    )
}
