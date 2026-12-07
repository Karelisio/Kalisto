package com.karelisio.kalisto.ui.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.kalisto.reminders.ReminderSchedule
import com.karelisio.kalisto.reminders.ReminderSettings
import com.karelisio.kalisto.reminders.Reminders
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.DayOfWeek
import java.time.ZonedDateTime

/** Écran Rappels : réglages enregistrés et prochaine occurrence. */
data class RemindersUi(val settings: ReminderSettings = ReminderSettings(), val next: ZonedDateTime? = null)

class RemindersViewModel(
    private val reminders: Reminders,
    private val now: () -> ZonedDateTime = ZonedDateTime::now,
) : ViewModel() {

    val state: StateFlow<RemindersUi> = reminders.settings
        .map { RemindersUi(it, ReminderSchedule.next(it, now())) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RemindersUi())

    /** Les modifications rapides s'enchaînent sur la dernière valeur enregistrée. */
    private val writes = Mutex()

    private fun update(transform: (ReminderSettings) -> ReminderSettings) {
        viewModelScope.launch {
            writes.withLock { reminders.update(transform(reminders.settings.first())) }
        }
    }

    fun setEnabled(on: Boolean) = update { s ->
        // Première activation sans jour choisi : du lundi au vendredi par défaut.
        if (on && s.days.isEmpty()) s.copy(enabled = true, days = WEEKDAYS) else s.copy(enabled = on)
    }

    fun toggleDay(day: DayOfWeek) = update { s -> s.copy(days = if (day in s.days) s.days - day else s.days + day) }

    fun setTime(hour: Int, minute: Int) = update { it.copy(hour = hour, minute = minute) }

    /** Retour sur l'écran (autorisation d'alarme exacte peut-être accordée) : reprogrammation. */
    fun reschedule() {
        viewModelScope.launch { writes.withLock { reminders.reschedule() } }
    }

    fun canScheduleExact(): Boolean = reminders.canScheduleExact()

    private companion object {
        val WEEKDAYS = setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)
    }
}
