package com.karelisio.kalisto.reminders

import android.content.Context
import com.karelisio.kalisto.data.KalistoRepository
import com.karelisio.kalisto.data.prefs.PreferencesStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.ZonedDateTime

/** Rappels d'entraînement : réglages (DataStore), programmation et déclenchement. */
class Reminders(
    context: Context,
    private val preferences: PreferencesStore,
    private val repository: () -> KalistoRepository,
) {
    private val scheduler = ReminderScheduler(context.applicationContext)
    private val notifications = ReminderNotifications(context.applicationContext)

    val settings: Flow<ReminderSettings> get() = preferences.reminders

    fun canScheduleExact(): Boolean = scheduler.canScheduleExact()

    /** Enregistre les réglages puis reprogramme ; renvoie la prochaine occurrence. */
    suspend fun update(settings: ReminderSettings): ZonedDateTime? {
        preferences.setReminders(settings)
        return scheduler.schedule(settings)
    }

    /** Reprogramme d'après les réglages enregistrés (lancement, redémarrage, changement d'heure). */
    suspend fun reschedule(): ZonedDateTime? = scheduler.schedule(preferences.reminders.first())

    /** Alarme déclenchée : notification avec la prochaine séance, puis occurrence suivante. */
    suspend fun fire() {
        val settings = preferences.reminders.first()
        if (settings.active) {
            val repo = repository()
            notifications.show(ReminderSchedule.nextSession(repo.sessions.first(), repo.logs.first()))
        }
        // Une minute plus tard au minimum : jamais deux fois le même rappel.
        scheduler.schedule(settings, ZonedDateTime.now().plusSeconds(RESCHEDULE_MARGIN_S))
    }

    private companion object {
        const val RESCHEDULE_MARGIN_S = 60L
    }
}
