package com.karelisio.kalisto.exchange

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.random.Random

/**
 * Port fidèle du bloc VALIDATION de la PWA (`cleanData` et ses `clean*`), sur des
 * [JsonElement] : mêmes bornes, mêmes messages, même ordre des clés en sortie.
 *
 * - strict (import) : le premier élément fautif fait refuser le tout ([ImportException]).
 * - non strict (relecture, annulation d'import) : l'élément fautif est ignoré.
 *
 * @param libraryIds ids des exercices intégrés (EXO_LIB), interdits aux exercices perso.
 * @param newId générateur d'id (`uid(prefix)` de la PWA), injectable pour les tests.
 */
class Clean(
    libraryIds: Collection<String>,
    private val newId: (prefix: String) -> String = ::uid,
) {
    private val libraryIds: List<String> = libraryIds.toList()

    /** `cleanData(data, strict)` : ne renvoie que les sections présentes. */
    fun cleanData(data: JsonElement?, strict: Boolean): JsonObject {
        if (data !is JsonObject) fail(NO_DATA)
        val out = LinkedHashMap<String, JsonElement>()
        listOf(
            Triple(SESSIONS, ::cleanSessions, MAX_SESSIONS),
            Triple(CUSTOM_EXOS, ::cleanCustomExos, MAX_CUSTOM_EXOS),
            Triple(LOGS, ::cleanLogs, MAX_LOGS),
        ).forEach { (key, clean, max) ->
            val v = data[key]
            if (JsonText.isNullish(v)) return@forEach
            if (v !is JsonArray) {
                if (strict) fail("« $key » doit être une liste")
                return@forEach
            }
            if (strict && v.size > max) fail("trop d'éléments dans « $key » (${v.size}, maximum $max)")
            out[key] = JsonArray(clean(v, strict))
        }
        listOf(SETTINGS to DEFAULT_SETTINGS, EQUIPMENT to DEFAULT_EQUIPMENT).forEach { (key, defaults) ->
            val v = data[key]
            if (JsonText.isNullish(v)) return@forEach
            if (v !is JsonObject) {
                if (strict) fail("« $key » doit être un objet")
                return@forEach
            }
            out[key] = cleanFlags(v, defaults)
        }
        if (out.isEmpty()) fail(NO_DATA)
        return JsonObject(out)
    }

    fun cleanSessions(v: JsonElement?, strict: Boolean): List<JsonObject> =
        uniqueIds(cleanList(v, ::cleanSession, strict, "séance"), "s_", emptyList())

    fun cleanCustomExos(v: JsonElement?, strict: Boolean): List<JsonObject> =
        uniqueIds(cleanList(v, { e, _ -> cleanCustomExo(e) }, strict, "exercice personnalisé"), "custom_", libraryIds)

    fun cleanLogs(v: JsonElement?, strict: Boolean): List<JsonObject> =
        cleanList(v, ::cleanLog, strict, "entrée du suivi")

    /** `uniqueIds` : id vide ou déjà vu → nouvel id `prefix…` (position de la clé conservée). */
    fun uniqueIds(list: List<JsonObject>, prefix: String, taken: Collection<String>): List<JsonObject> {
        val before = list.map { (it[ID] as? JsonPrimitive)?.content.orEmpty() }
        val after = uniqueIdStrings(before, prefix, taken)
        return list.mapIndexed { i, x ->
            if (before[i] == after[i]) x else JsonObject(LinkedHashMap(x).apply { put(ID, JsonPrimitive(after[i])) })
        }
    }

    /** Cœur de `uniqueIds` sur une liste d'ids : garde le premier exemplaire de chaque id. */
    fun uniqueIdStrings(ids: List<String>, prefix: String, taken: Collection<String>): List<String> {
        val seen = HashSet(taken)
        return ids.map { id ->
            if (id.isNotEmpty() && seen.add(id)) return@map id
            // La PWA ne revérifie pas l'id tiré au sort ; on le fait (collision quasi impossible).
            var fresh = newId(prefix)
            while (!seen.add(fresh)) fresh = newId(prefix)
            fresh
        }
    }

    fun cleanSession(s: JsonElement?, strict: Boolean): JsonObject {
        if (s !is JsonObject) fail(UNREADABLE_ITEM)
        val rawExos = s["exos"] as? JsonArray ?: fail("liste d'exercices manquante")
        if (strict && rawExos.size > MAX_EXOS) fail("plus de $MAX_EXOS exercices")
        val exos = cleanList(rawExos, { e, _ -> cleanExo(e) }, strict, "exercice")
        if (exos.isEmpty()) fail("aucun exercice")
        val restBetween = s["restBetween"]
        return buildJsonObject {
            put(ID, cleanText(s[ID], 100))
            put("name", cleanText(s["name"], 200).ifEmpty { "Séance sans nom" })
            // Repos entre exercices des premières versions, inutilisé depuis : conservé tel quel.
            if (JsonText.isNumber(restBetween) && JsonText.numberValue(restBetween as JsonPrimitive).isFinite()) {
                put("restBetween", JsonText.number(JsonText.numberValue(restBetween)))
            }
            put("exos", JsonArray(exos))
        }
    }

    fun cleanExo(e: JsonElement?): JsonObject {
        if (e !is JsonObject) fail(UNREADABLE_ITEM)
        val name = cleanText(e["name"], 200)
        if (name.isEmpty()) fail("nom manquant")
        val type = cleanType(e["type"])
        return buildJsonObject {
            put("libId", cleanText(e["libId"], 100))
            put("name", name)
            put("icon", cleanIcon(e["icon"]))
            put("type", type)
            put("sets", cleanInt(e["sets"], 3, 1, MAX_SETS))
            put("val", cleanInt(e["val"], if (type == TIME) 30 else 12, 1, MAX_VAL))
            put("rest", cleanInt(e["rest"], 45, 0, MAX_REST))
        }
    }

    fun cleanCustomExo(e: JsonElement?): JsonObject {
        val x = cleanExo(e)
        e as JsonObject
        val equip = e["equip"]
        val level = cleanText(e["level"], 40)
        val bandTip = cleanText(e["bandTip"], 1000)
        val muscles = cleanTexts(e["muscles"], 12, 60)
        val tips = cleanTexts(e["tips"], 12, 1000)
        return buildJsonObject {
            put(ID, cleanText(e[ID], 100))
            put("name", x.getValue("name"))
            put("cat", cleanText(e["cat"], 60).ifEmpty { "Personnalisé" })
            put("type", x.getValue("type"))
            put("icon", x.getValue("icon"))
            put("sets", x.getValue("sets"))
            put("val", x.getValue("val"))
            put("rest", x.getValue("rest"))
            put("custom", true)
            // Compléments facultatifs qu'un programme partagé peut porter.
            if (JsonText.isString(equip)) {
                (equip as JsonPrimitive).content.takeIf { it in EQUIPMENT_KEYS }?.let { put("equip", it) }
            }
            if (level.isNotEmpty()) put("level", level)
            if (bandTip.isNotEmpty()) put("bandTip", bandTip)
            if (muscles.isNotEmpty()) put("muscles", JsonArray(muscles.map(::JsonPrimitive)))
            if (tips.isNotEmpty()) put("tips", JsonArray(tips.map(::JsonPrimitive)))
        }
    }

    fun cleanLogExo(e: JsonElement?): JsonObject {
        if (e !is JsonObject) fail(UNREADABLE_ITEM)
        return buildJsonObject {
            put("name", cleanText(e["name"], 200).ifEmpty { "Exercice" })
            put("icon", cleanIcon(e["icon"]))
            put("type", cleanType(e["type"]))
            put("plannedSets", cleanInt(e["plannedSets"], 0, 0, MAX_VAL))
            put("plannedVal", cleanInt(e["plannedVal"], 0, 0, MAX_VAL))
            put("completed", JsonText.isTrue(e["completed"]))
            put("actualSets", cleanInt(e["actualSets"], 0, 0, MAX_VAL))
            put("actualVal", cleanInt(e["actualVal"], 0, 0, MAX_VAL))
        }
    }

    fun cleanLog(l: JsonElement?, strict: Boolean): JsonObject {
        if (l !is JsonObject) fail(UNREADABLE_ITEM)
        val rawExercises = l["exercises"] as? JsonArray ?: fail("liste d'exercices manquante")
        if (strict && rawExercises.size > MAX_EXOS) fail("plus de $MAX_EXOS exercices")
        return buildJsonObject {
            put(ID, cleanText(l[ID], 100))
            put("sessionName", cleanText(l["sessionName"], 200).ifEmpty { "Séance" })
            put("dateISO", cleanText(l["dateISO"], 40))
            put("exercises", JsonArray(cleanList(rawExercises, { e, _ -> cleanLogExo(e) }, strict, "exercice")))
        }
    }

    companion object {
        const val SESSIONS = "sessions"
        const val CUSTOM_EXOS = "customExos"
        const val LOGS = "logs"
        const val SETTINGS = "settings"
        const val EQUIPMENT = "equipment"

        const val MAX_SETS = 99
        const val MAX_VAL = 9999
        const val MAX_REST = 3600
        const val MAX_EXOS = 200
        const val MAX_SESSIONS = 1000
        const val MAX_CUSTOM_EXOS = 1000
        const val MAX_LOGS = 20000

        const val NO_DATA = "ce texte ne contient pas de données de l'app"
        private const val UNREADABLE_ITEM = "format illisible"
        private const val ID = "id"
        private const val TIME = "time"

        val DEFAULT_SETTINGS: List<Pair<String, Boolean>> = listOf("sound" to true, "vibrate" to true)
        val DEFAULT_EQUIPMENT: List<Pair<String, Boolean>> = listOf(
            "pullupBar" to false, "dipBar" to false, "chair" to false, "bench" to false, "bands" to false,
        )

        /** Clés de EQUIPMENT_LABELS (même ordre). */
        val EQUIPMENT_KEYS: List<String> = DEFAULT_EQUIPMENT.map { it.first }

        private fun fail(message: String): Nothing = throw ImportException(message)

        /** `uid(prefix)` : prefix + Date.now() en base 36 + 6 caractères aléatoires base 36. */
        fun uid(prefix: String): String {
            val random = (1..6).joinToString("") { Random.nextInt(36).toString(36) }
            return prefix + System.currentTimeMillis().toString(36) + random
        }

        /** `cleanText(v, max)` : chaîne ou nombre → `String(v).trim().slice(0, max)`, sinon "". */
        fun cleanText(v: JsonElement?, max: Int): String {
            val s = when {
                JsonText.isString(v) -> (v as JsonPrimitive).content
                JsonText.isNumber(v) -> Js.numberToString(JsonText.numberValue(v as JsonPrimitive))
                else -> return ""
            }
            return Js.slice(Js.trim(s), max)
        }

        /** `cleanInt(v, def, min, max)` : nombre, ou chaîne non vide lue par `Number()`, arrondi `Math.round`, borné. */
        fun cleanInt(v: JsonElement?, def: Int, min: Int, max: Int): Int {
            val n = when {
                JsonText.isNumber(v) -> JsonText.numberValue(v as JsonPrimitive)
                JsonText.isString(v) && Js.trim((v as JsonPrimitive).content).isNotEmpty() -> Js.stringToNumber(v.content)
                else -> Double.NaN
            }
            return if (n.isFinite()) Js.round(n).coerceIn(min.toDouble(), max.toDouble()).toInt() else def
        }

        /** `cleanIcon(v)` : chaîne non vide d'au plus 16 unités UTF-16, sinon ⭐. */
        fun cleanIcon(v: JsonElement?): String {
            val s = if (JsonText.isString(v)) Js.trim((v as JsonPrimitive).content) else ""
            return if (s.isNotEmpty() && s.length <= 16) s else "⭐"
        }

        /** `cleanTexts(v, maxItems, maxLen)`. */
        fun cleanTexts(v: JsonElement?, maxItems: Int, maxLen: Int): List<String> =
            if (v is JsonArray) v.map { cleanText(it, maxLen) }.filter { it.isNotEmpty() }.take(maxItems) else emptyList()

        /** `cleanFlags(v, defaults)` : un booléen par clé de [defaults], dans leur ordre. */
        fun cleanFlags(v: JsonElement?, defaults: List<Pair<String, Boolean>>): JsonObject = buildJsonObject {
            defaults.forEach { (key, def) ->
                val x = (v as? JsonObject)?.get(key)
                put(key, if (JsonText.isBoolean(x)) JsonText.isTrue(x) else def)
            }
        }

        /** `cleanList(arr, fn, strict, label)` : strict → « label n°i : message ». */
        fun cleanList(
            arr: JsonElement?,
            fn: (JsonElement, Boolean) -> JsonObject,
            strict: Boolean,
            label: String,
        ): List<JsonObject> {
            val out = ArrayList<JsonObject>()
            (arr as? JsonArray ?: return out).forEachIndexed { i, x ->
                try {
                    out.add(fn(x, strict))
                } catch (e: Exception) { // comme le `catch` JS : toute erreur
                    if (strict) fail("$label n°${i + 1} : ${e.message}")
                }
            }
            return out
        }

        private fun cleanType(v: JsonElement?): String = if (JsonText.isStringEqual(v, TIME)) TIME else "reps"
    }
}
