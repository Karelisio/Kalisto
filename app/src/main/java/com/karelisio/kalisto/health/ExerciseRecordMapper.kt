package com.karelisio.kalisto.health

import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata
import com.karelisio.kalisto.domain.Log
import java.time.Instant
import java.time.ZoneId

/** Téléphone qui a mené la séance (métadonnées Health Connect). */
data class PhoneInfo(val manufacturer: String?, val model: String?)

/**
 * Séance enregistrée depuis le bilan → `ExerciseSessionRecord` (pur, sans appel à Health
 * Connect) : calisthénie, titre = nom de séance, début / fin réels du lecteur (fin forcée
 * après le début), décalages horaires du fuseau local à ces instants, et métadonnées
 * « enregistrée activement » (le lecteur a suivi la séance en direct) avec
 * `clientRecordId` = id de l'entrée du suivi : renvoyer la même entrée remplace l'ancienne au
 * lieu de la dupliquer.
 */
object ExerciseRecordMapper {

    fun toRecord(log: Log, start: Instant, end: Instant, zone: ZoneId, phone: PhoneInfo): ExerciseSessionRecord {
        val safeEnd = if (end.isAfter(start)) end else start.plusSeconds(1)
        val rules = zone.rules
        return ExerciseSessionRecord(
            startTime = start,
            startZoneOffset = rules.getOffset(start),
            endTime = safeEnd,
            endZoneOffset = rules.getOffset(safeEnd),
            metadata = Metadata.activelyRecorded(
                device = Device(type = Device.TYPE_PHONE, manufacturer = phone.manufacturer, model = phone.model),
                clientRecordId = clientRecordId(log),
            ),
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_CALISTHENICS,
            title = log.sessionName.take(MAX_TITLE).ifBlank { null },
        )
    }

    /** Id de l'entrée (`log_<ms>`) ; repli sur nom + date si l'id est vide (données importées). */
    fun clientRecordId(log: Log): String = log.id.ifBlank { "kalisto_${log.sessionName}_${log.dateISO}" }

    private const val MAX_TITLE = 1000
}
