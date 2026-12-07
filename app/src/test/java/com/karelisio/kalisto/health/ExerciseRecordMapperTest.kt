package com.karelisio.kalisto.health

import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata
import com.karelisio.kalisto.domain.Log
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

/** Mapping entrée du suivi → ExerciseSessionRecord, sans appeler Health Connect. */
class ExerciseRecordMapperTest {

    private val log = Log("log_1765100000000", "Full Body Débutant", "2026-12-07T10:30:00.000Z", emptyList())
    private val phone = PhoneInfo("HONOR", "Magic7")
    private val paris = ZoneId.of("Europe/Paris")

    @Test
    fun `seance de calisthenie avec debut, fin, titre et id client`() {
        val start = Instant.parse("2026-12-07T10:00:00Z")
        val end = Instant.parse("2026-12-07T10:30:00Z")
        val r = ExerciseRecordMapper.toRecord(log, start, end, paris, phone)
        assertEquals(ExerciseSessionRecord.EXERCISE_TYPE_CALISTHENICS, r.exerciseType)
        assertEquals("Full Body Débutant", r.title)
        assertEquals(start, r.startTime)
        assertEquals(end, r.endTime)
        assertEquals(ZoneOffset.ofHours(1), r.startZoneOffset)
        assertEquals(ZoneOffset.ofHours(1), r.endZoneOffset)
        assertEquals("log_1765100000000", r.metadata.clientRecordId)
        assertEquals(0L, r.metadata.clientRecordVersion)
        assertEquals(Metadata.RECORDING_METHOD_ACTIVELY_RECORDED, r.metadata.recordingMethod)
        assertEquals(Device(Device.TYPE_PHONE, "HONOR", "Magic7"), r.metadata.device)
    }

    @Test
    fun `fin forcee apres le debut et decalages a chaque instant`() {
        // Nuit du passage à l'heure d'été : début +01:00, fin +02:00.
        val start = Instant.parse("2026-03-29T00:45:00Z")
        val end = Instant.parse("2026-03-29T01:15:00Z")
        val r = ExerciseRecordMapper.toRecord(log, start, end, paris, phone)
        assertEquals(ZoneOffset.ofHours(1), r.startZoneOffset)
        assertEquals(ZoneOffset.ofHours(2), r.endZoneOffset)
        val same = ExerciseRecordMapper.toRecord(log, start, start, paris, phone)
        assertEquals(start.plusSeconds(1), same.endTime)
    }

    @Test
    fun `id client de repli si l'entree n'a pas d'id`() {
        val noId = log.copy(id = "")
        assertEquals("kalisto_Full Body Débutant_2026-12-07T10:30:00.000Z", ExerciseRecordMapper.clientRecordId(noId))
    }
}
