package com.karelisio.kalisto.exchange

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** Import refusé : [message] en français, identique à celui de la PWA. */
class ImportException(message: String) : Exception(message)

/** Lecture JSON aussi stricte que `JSON.parse` et accès typés façon JS (`typeof`). */
internal object JsonText {

    const val UNREADABLE = "texte illisible, vérifie que tu as bien tout copié"

    private val json = Json // configuration par défaut : ni commentaires ni virgules finales
    private val NUMBER = Regex("""-?(?:0|[1-9][0-9]*)(?:\.[0-9]+)?(?:[eE][+-]?[0-9]+)?""")

    /**
     * Équivalent de `JSON.parse`. kotlinx accepte des littéraux non entre guillemets
     * (`abc`, `01`, `NaN`) et des caractères de contrôle bruts dans les chaînes, que JS
     * refuse : on les rejette aussi.
     */
    fun parse(text: String): JsonElement {
        if (hasControlCharInString(text)) throw ImportException(UNREADABLE)
        val element = try {
            json.parseToJsonElement(text)
        } catch (_: RuntimeException) { // SerializationException, profondeur…
            throw ImportException(UNREADABLE)
        }
        if (!isStrictJson(element)) throw ImportException(UNREADABLE)
        return element
    }

    /** Caractère de contrôle brut dans une chaîne : JSON.parse le refuse, pas kotlinx. */
    private fun hasControlCharInString(text: String): Boolean {
        var inString = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (inString) {
                when {
                    c == '\\' -> i++ // saute le caractère échappé
                    c == '"' -> inString = false
                    c < ' ' -> return true
                }
            } else if (c == '"') {
                inString = true
            }
            i++
        }
        return false
    }

    private fun isStrictJson(root: JsonElement): Boolean {
        val stack = ArrayDeque<JsonElement>().apply { add(root) }
        while (stack.isNotEmpty()) {
            when (val e = stack.removeLast()) {
                is JsonObject -> stack.addAll(e.values)
                is JsonArray -> stack.addAll(e)
                is JsonPrimitive -> if (!e.isString && e !is JsonNull &&
                    e.content != "true" && e.content != "false" && !NUMBER.matches(e.content)
                ) return false
            }
        }
        return true
    }

    /** `typeof v === 'string'`. */
    fun isString(v: JsonElement?): Boolean = v is JsonPrimitive && v.isString

    /** `typeof v === 'number'` (y compris un littéral hors bornes, lu comme ±Infinity). */
    fun isNumber(v: JsonElement?): Boolean =
        v is JsonPrimitive && !v.isString && v !is JsonNull && v.content != "true" && v.content != "false"

    /** `typeof v === 'boolean'`. */
    fun isBoolean(v: JsonElement?): Boolean =
        v is JsonPrimitive && !v.isString && (v.content == "true" || v.content == "false")

    fun numberValue(v: JsonPrimitive): Double = v.content.toDouble()

    /** `v === true`. */
    fun isTrue(v: JsonElement?): Boolean = isBoolean(v) && (v as JsonPrimitive).content == "true"

    /** `v === s` pour une chaîne. */
    fun isStringEqual(v: JsonElement?, s: String): Boolean = isString(v) && (v as JsonPrimitive).content == s

    /** `v == null` (absent ou null). */
    fun isNullish(v: JsonElement?): Boolean = v == null || v is JsonNull

    /**
     * Nombre JSON tel que JS le réécrirait : entier sans « .0 » quand c'est possible
     * (`JSON.stringify(30)` → `30`), sinon la valeur double (relue à l'identique).
     */
    fun number(d: Double): JsonPrimitive =
        if (d == floor(d) && kotlin.math.abs(d) < MAX_SAFE) JsonPrimitive(d.toLong()) else JsonPrimitive(d)

    private const val MAX_SAFE = 9007199254740992.0 // 2^53
    private fun floor(d: Double) = kotlin.math.floor(d)
}
