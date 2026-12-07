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
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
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
 * Le JSON produit garde l'ordre des clés de la PWA (sortie des `clean*`) : clés du web, puis
 * celles de la version material-design là où elle les place. Une clé MD absente à l'import
 * (`sides`, `reps`, `feeling`/`note`, actualSets/actualVal d'une ligne MD) reste absente à
 * l'export ; les réglages, eux, sont toujours exportés en entier (sur-ensemble web + MD).
 */
object ExchangeMapper {

    // ---------- JSON nettoyé → domaine ----------

    /** [clean] = sortie de `cleanData` : seules ses sections présentes sont non nulles. */
    fun toAppData(clean: JsonObject): AppData {
        val settings = clean[Clean.SETTINGS]?.jsonObject
        return AppData(
            sessions = clean[Clean.SESSIONS]?.jsonArray?.map { sessionFromJson(it.jsonObject) },
            customExos = clean[Clean.CUSTOM_EXOS]?.jsonArray?.map { customExoFromJson(it.jsonObject) },
            settings = settings?.let(::settingsFromJson),
            equipment = clean[Clean.EQUIPMENT]?.jsonObject?.let(::equipmentFromJson),
            logs = clean[Clean.LOGS]?.jsonArray?.map { logFromJson(it.jsonObject) },
            absentSettings = settings?.let { s -> Clean.MD_SETTINGS.filterNot(s::containsKey).toSet() }.orEmpty(),
        )
    }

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
        sides = o.bool(Clean.SIDES),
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
        sides = o.bool(Clean.SIDES),
    )

    fun logFromJson(o: JsonObject) = Log(
        id = o.str("id"),
        sessionName = o.str("sessionName"),
        dateISO = o.str("dateISO"),
        exercises = o.getValue("exercises").jsonArray.map { logExoFromJson(it.jsonObject) },
        review = if (Clean.NOTE in o || Clean.FEELING in o) {
            LogReview(
                feeling = Feeling.fromCode(o[Clean.FEELING]?.jsonPrimitive?.contentOrNull),
                note = o[Clean.NOTE]?.jsonPrimitive?.contentOrNull.orEmpty(),
            )
        } else {
            null
        },
    )

    fun logExoFromJson(o: JsonObject) = LogExo(
        name = o.str("name"),
        icon = o.str("icon"),
        type = ExoType.fromCode(o.str("type")),
        plannedSets = o.int("plannedSets"),
        plannedVal = o.int("plannedVal"),
        completed = o.getValue("completed").jsonPrimitive.boolean,
        actualSets = o[Clean.ACTUAL_SETS]?.jsonPrimitive?.int,
        actualVal = o[Clean.ACTUAL_VAL]?.jsonPrimitive?.int,
        reps = (o[Clean.REPS] as? JsonArray)?.map { it.jsonPrimitive.int },
        hasReps = Clean.REPS in o,
    )

    /**
     * Réglages MD absents (export du web) : défauts MD ici, la valeur actuelle étant gardée à
     * l'import ([AppData.absentSettings]). Champs natifs (tts…) : valeurs par défaut.
     */
    fun settingsFromJson(o: JsonObject): Settings {
        val d = Settings()
        return Settings(
            sound = o.getValue("sound").jsonPrimitive.boolean,
            vibrate = o.getValue("vibrate").jsonPrimitive.boolean,
            soundProfile = o[Clean.SOUND_PROFILE]?.let { SoundProfile.fromCode(it.jsonPrimitive.contentOrNull) } ?: d.soundProfile,
            theme = o[Clean.THEME]?.let { ThemeMode.fromCode(it.jsonPrimitive.contentOrNull) } ?: d.theme,
            warmup = o.bool(Clean.WARMUP) ?: d.warmup,
            warmupMode = o[Clean.WARMUP_MODE]?.let { WarmupMode.fromCode(it.jsonPrimitive.contentOrNull) } ?: d.warmupMode,
            avoidLunges = o.bool(Clean.AVOID_LUNGES) ?: d.avoidLunges,
        )
    }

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
        e.sides?.let { put(Clean.SIDES, it) }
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
        e.sides?.let { put(Clean.SIDES, it) }
    }

    fun logToJson(l: Log) = buildJsonObject {
        put("id", l.id)
        put("sessionName", l.sessionName)
        put("dateISO", l.dateISO)
        put("exercises", buildJsonArray { l.exercises.forEach { add(logExoToJson(it)) } })
        l.review?.let { r ->
            put(Clean.FEELING, r.feeling?.code?.let(::JsonPrimitive) ?: JsonNull)
            put(Clean.NOTE, r.note)
        }
    }

    fun logExoToJson(e: LogExo) = buildJsonObject {
        put("name", e.name)
        put("icon", e.icon)
        put("type", e.type.code)
        put("plannedSets", e.plannedSets)
        put("plannedVal", e.plannedVal)
        put("completed", e.completed)
        e.actualSets?.let { put(Clean.ACTUAL_SETS, it) }
        e.actualVal?.let { put(Clean.ACTUAL_VAL, it) }
        if (e.hasReps || e.reps != null) put(Clean.REPS, e.reps?.let { r -> JsonArray(r.map(::JsonPrimitive)) } ?: JsonNull)
    }

    /**
     * Sur-ensemble : `sound`, `vibrate` (web) puis les réglages MD dans son ordre. Les états
     * internes du programme de mise à jour MD et les réglages natifs (tts) ne sont pas exportés.
     */
    fun settingsToJson(s: Settings) = buildJsonObject {
        put("sound", s.sound)
        put("vibrate", s.vibrate)
        put(Clean.SOUND_PROFILE, s.soundProfile.code)
        put(Clean.THEME, s.theme.code)
        put(Clean.WARMUP, s.warmup)
        put(Clean.WARMUP_MODE, s.warmupMode.code)
        put(Clean.AVOID_LUNGES, s.avoidLunges)
    }

    /** Réglages tels que [Clean.cleanSettings] les sortirait (clés MD absentes omises). */
    fun settingsToCleanJson(s: Settings, absent: Set<String>) =
        JsonObject(settingsToJson(s).filterKeys { it !in absent })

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
        data.settings?.let { put(Clean.SETTINGS, settingsToCleanJson(it, data.absentSettings)) }
        data.equipment?.let { put(Clean.EQUIPMENT, equipmentToJson(it)) }
    }

    private fun JsonObject.str(key: String): String = getValue(key).jsonPrimitive.content
    private fun JsonObject.int(key: String): Int = getValue(key).jsonPrimitive.int
    private fun JsonObject.bool(key: String): Boolean? = this[key]?.jsonPrimitive?.booleanOrNull
}
