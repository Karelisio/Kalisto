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
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/**
 * Conversions sans perte entre le JSON nettoyé par [Clean] et le modèle domaine.
 * Le JSON produit garde l'ordre des clés de la PWA (sortie des `clean*`).
 */
object ExchangeMapper {

    // ---------- JSON nettoyé → domaine ----------

    /** [clean] = sortie de `cleanData` : seules ses sections présentes sont non nulles. */
    fun toAppData(clean: JsonObject): AppData = AppData(
        sessions = clean[Clean.SESSIONS]?.jsonArray?.map { sessionFromJson(it.jsonObject) },
        customExos = clean[Clean.CUSTOM_EXOS]?.jsonArray?.map { customExoFromJson(it.jsonObject) },
        settings = clean[Clean.SETTINGS]?.jsonObject?.let(::settingsFromJson),
        equipment = clean[Clean.EQUIPMENT]?.jsonObject?.let(::equipmentFromJson),
        logs = clean[Clean.LOGS]?.jsonArray?.map { logFromJson(it.jsonObject) },
    )

    fun sessionFromJson(o: JsonObject) = Session(
        id = o.str("id"),
        name = o.str("name"),
        restBetween = o["restBetween"]?.jsonPrimitive?.double,
        exos = o.getValue("exos").jsonArray.map { sessionExoFromJson(it.jsonObject) },
    )

    fun sessionExoFromJson(o: JsonObject) = SessionExo(
        libId = o.str("libId"),
        name = o.str("name"),
        icon = o.str("icon"),
        type = ExoType.fromCode(o.str("type")),
        sets = o.int("sets"),
        value = o.int("val"),
        rest = o.int("rest"),
    )

    fun customExoFromJson(o: JsonObject) = CustomExo(
        id = o.str("id"),
        name = o.str("name"),
        cat = o.str("cat"),
        type = ExoType.fromCode(o.str("type")),
        icon = o.str("icon"),
        sets = o.int("sets"),
        value = o.int("val"),
        rest = o.int("rest"),
        equip = o["equip"]?.jsonPrimitive?.content,
        level = o["level"]?.jsonPrimitive?.content,
        bandTip = o["bandTip"]?.jsonPrimitive?.content,
        muscles = o["muscles"]?.jsonArray?.map { it.jsonPrimitive.content }.orEmpty(),
        tips = o["tips"]?.jsonArray?.map { it.jsonPrimitive.content }.orEmpty(),
    )

    fun logFromJson(o: JsonObject) = Log(
        id = o.str("id"),
        sessionName = o.str("sessionName"),
        dateISO = o.str("dateISO"),
        exercises = o.getValue("exercises").jsonArray.map { logExoFromJson(it.jsonObject) },
    )

    fun logExoFromJson(o: JsonObject) = LogExo(
        name = o.str("name"),
        icon = o.str("icon"),
        type = ExoType.fromCode(o.str("type")),
        plannedSets = o.int("plannedSets"),
        plannedVal = o.int("plannedVal"),
        completed = o.getValue("completed").jsonPrimitive.boolean,
        actualSets = o.int("actualSets"),
        actualVal = o.int("actualVal"),
    )

    /** Champs natifs (tts…) absents du format d'échange : valeurs par défaut. */
    fun settingsFromJson(o: JsonObject) = Settings(
        sound = o.getValue("sound").jsonPrimitive.boolean,
        vibrate = o.getValue("vibrate").jsonPrimitive.boolean,
    )

    fun equipmentFromJson(o: JsonObject) = Equipment(
        pullupBar = o.getValue("pullupBar").jsonPrimitive.boolean,
        dipBar = o.getValue("dipBar").jsonPrimitive.boolean,
        chair = o.getValue("chair").jsonPrimitive.boolean,
        bench = o.getValue("bench").jsonPrimitive.boolean,
        bands = o.getValue("bands").jsonPrimitive.boolean,
    )

    // ---------- domaine → JSON (même forme que la sortie des clean*) ----------

    fun sessionsToJson(list: List<Session>) = JsonArray(list.map(::sessionToJson))
    fun customExosToJson(list: List<CustomExo>) = JsonArray(list.map(::customExoToJson))
    fun logsToJson(list: List<Log>) = JsonArray(list.map(::logToJson))

    fun sessionToJson(s: Session) = buildJsonObject {
        put("id", s.id)
        put("name", s.name)
        s.restBetween?.let { put("restBetween", JsonText.number(it)) }
        put("exos", buildJsonArray { s.exos.forEach { add(sessionExoToJson(it)) } })
    }

    fun sessionExoToJson(e: SessionExo) = buildJsonObject {
        put("libId", e.libId)
        put("name", e.name)
        put("icon", e.icon)
        put("type", e.type.code)
        put("sets", e.sets)
        put("val", e.value)
        put("rest", e.rest)
    }

    fun customExoToJson(e: CustomExo) = buildJsonObject {
        put("id", e.id)
        put("name", e.name)
        put("cat", e.cat)
        put("type", e.type.code)
        put("icon", e.icon)
        put("sets", e.sets)
        put("val", e.value)
        put("rest", e.rest)
        put("custom", true)
        e.equip?.let { put("equip", it) }
        e.level?.let { put("level", it) }
        e.bandTip?.let { put("bandTip", it) }
        if (e.muscles.isNotEmpty()) put("muscles", JsonArray(e.muscles.map(::JsonPrimitive)))
        if (e.tips.isNotEmpty()) put("tips", JsonArray(e.tips.map(::JsonPrimitive)))
    }

    fun logToJson(l: Log) = buildJsonObject {
        put("id", l.id)
        put("sessionName", l.sessionName)
        put("dateISO", l.dateISO)
        put("exercises", buildJsonArray { l.exercises.forEach { add(logExoToJson(it)) } })
    }

    fun logExoToJson(e: LogExo) = buildJsonObject {
        put("name", e.name)
        put("icon", e.icon)
        put("type", e.type.code)
        put("plannedSets", e.plannedSets)
        put("plannedVal", e.plannedVal)
        put("completed", e.completed)
        put("actualSets", e.actualSets)
        put("actualVal", e.actualVal)
    }

    /** Uniquement `sound` et `vibrate` : le format reste celui de la PWA. */
    fun settingsToJson(s: Settings) = buildJsonObject {
        put("sound", s.sound)
        put("vibrate", s.vibrate)
    }

    fun equipmentToJson(e: Equipment) = buildJsonObject {
        put("pullupBar", e.pullupBar)
        put("dipBar", e.dipBar)
        put("chair", e.chair)
        put("bench", e.bench)
        put("bands", e.bands)
    }

    /** Sections présentes de [data], dans l'ordre de sortie de `cleanData`. */
    fun toCleanJson(data: AppData): JsonObject = buildJsonObject {
        data.sessions?.let { put(Clean.SESSIONS, sessionsToJson(it)) }
        data.customExos?.let { put(Clean.CUSTOM_EXOS, customExosToJson(it)) }
        data.logs?.let { put(Clean.LOGS, logsToJson(it)) }
        data.settings?.let { put(Clean.SETTINGS, settingsToJson(it)) }
        data.equipment?.let { put(Clean.EQUIPMENT, equipmentToJson(it)) }
    }

    private fun JsonObject.str(key: String): String = getValue(key).jsonPrimitive.content
    private fun JsonObject.int(key: String): Int = getValue(key).jsonPrimitive.int
}
