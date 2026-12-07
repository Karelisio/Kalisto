package com.karelisio.kalisto.data.db

import com.karelisio.kalisto.domain.CustomExo
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogExo
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeParseException

/** Conversions domaine ⇄ lignes Room ; l'ordre des listes est porté par `position`. */
internal object EntityMapper {

    private val stringList = ListSerializer(String.serializer())

    fun sessionRows(list: List<Session>): Pair<List<SessionEntity>, List<SessionExoEntity>> {
        val sessions = list.mapIndexed { i, s -> SessionEntity(s.id, i, s.name, s.restBetween) }
        val exos = list.flatMap { s ->
            s.exos.mapIndexed { j, e ->
                SessionExoEntity(s.id, j, e.libId, e.name, e.icon, e.type.code, e.sets, e.value, e.rest)
            }
        }
        return sessions to exos
    }

    fun sessions(rows: List<SessionEntity>, exoRows: List<SessionExoEntity>): List<Session> {
        val bySession = exoRows.groupBy { it.sessionId }
        return rows.sortedBy { it.position }.map { s -> session(s, bySession[s.id].orEmpty()) }
    }

    fun session(s: SessionEntity, exos: List<SessionExoEntity>) = Session(
        id = s.id,
        name = s.name,
        restBetween = s.restBetween,
        exos = exos.sortedBy { it.position }.map {
            SessionExo(it.libId, it.name, it.icon, ExoType.fromCode(it.type), it.sets, it.value, it.rest)
        },
    )

    fun customExoRows(list: List<CustomExo>): List<CustomExoEntity> = list.mapIndexed { i, e ->
        CustomExoEntity(
            id = e.id, position = i, name = e.name, cat = e.cat, type = e.type.code, icon = e.icon,
            sets = e.sets, value = e.value, rest = e.rest, equip = e.equip, level = e.level,
            bandTip = e.bandTip,
            muscles = Json.encodeToString(stringList, e.muscles),
            tips = Json.encodeToString(stringList, e.tips),
        )
    }

    fun customExo(e: CustomExoEntity) = CustomExo(
        id = e.id, name = e.name, cat = e.cat, type = ExoType.fromCode(e.type), icon = e.icon,
        sets = e.sets, value = e.value, rest = e.rest, equip = e.equip, level = e.level,
        bandTip = e.bandTip,
        muscles = Json.decodeFromString(stringList, e.muscles),
        tips = Json.decodeFromString(stringList, e.tips),
    )

    /** rowId = position + 1 : la table est vidée avant, les enfants peuvent donc s'y référer. */
    fun logRows(list: List<Log>): Pair<List<LogEntity>, List<LogExoEntity>> {
        val logs = list.mapIndexed { i, l ->
            LogEntity(i + 1L, i, l.id, l.sessionName, l.dateISO, parseInstantMillis(l.dateISO))
        }
        val exos = list.flatMapIndexed { i, l ->
            l.exercises.mapIndexed { j, e ->
                LogExoEntity(
                    i + 1L, j, e.name, e.icon, e.type.code, e.plannedSets, e.plannedVal,
                    e.completed, e.actualSets, e.actualVal,
                )
            }
        }
        return logs to exos
    }

    fun logs(rows: List<LogEntity>, exoRows: List<LogExoEntity>): List<Log> {
        val byLog = exoRows.groupBy { it.logRowId }
        return rows.sortedBy { it.position }.map { log(it, byLog[it.rowId].orEmpty()) }
    }

    fun log(l: LogEntity, exos: List<LogExoEntity>) = Log(
        id = l.id,
        sessionName = l.sessionName,
        dateISO = l.dateISO,
        exercises = exos.sortedBy { it.position }.map {
            LogExo(
                it.name, it.icon, ExoType.fromCode(it.type), it.plannedSets, it.plannedVal,
                it.completed, it.actualSets, it.actualVal,
            )
        },
    )

    /** Lecture de `dateISO` (toISOString, ISO avec décalage ou date seule en UTC), sinon null. */
    fun parseInstantMillis(dateISO: String): Long? {
        val parsers = listOf<(String) -> Instant>(
            { Instant.parse(it) },
            { OffsetDateTime.parse(it).toInstant() },
            { LocalDate.parse(it).atStartOfDay().toInstant(ZoneOffset.UTC) },
        )
        for (parse in parsers) {
            try {
                return parse(dateISO).toEpochMilli()
            } catch (_: DateTimeParseException) {
                // format suivant
            } catch (_: ArithmeticException) {
                return null
            }
        }
        return null
    }
}
