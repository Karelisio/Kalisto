package com.karelisio.kalisto.exchange

import com.karelisio.kalisto.domain.AppData
import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.Settings
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Base64
import java.util.zip.GZIPInputStream

/** Aperçu d'un import validé, à confirmer par l'utilisateur. */
data class ImportPreview(val data: AppData, val summary: String)

/**
 * Format d'échange JSON de la PWA (`gatherAllData` / import) : export, lecture, résumé.
 * Sur-ensemble des deux versions : la PWA web (main, utilisateurs iPhone) et l'appli
 * material-design (Android). Chacune relit l'export de Kalisto ; la PWA web ignore alors les
 * champs MD (`sides`, `reps`, `feeling`, `note`, réglages MD).
 */
class ExchangeFormat(private val clean: Clean) {

    /**
     * Export identique à `gatherAllData()` : `app`, `version`, `exportedAt`, `sessions`,
     * `customExos`, `settings` (sound, vibrate et réglages MD ; ni tts ni les états de mise à
     * jour MD), `equipment`, `logs`. [data] doit contenir toutes les sections.
     */
    fun exportJson(data: AppData, exportedAt: Instant): JsonObject = buildJsonObject {
        put("app", APP_ID)
        put("version", FORMAT_VERSION)
        put("exportedAt", isoString(exportedAt))
        put(Clean.SESSIONS, ExchangeMapper.sessionsToJson(data.sessions.orEmpty()))
        put(Clean.CUSTOM_EXOS, ExchangeMapper.customExosToJson(data.customExos.orEmpty()))
        put(Clean.SETTINGS, ExchangeMapper.settingsToJson(data.settings ?: Settings()))
        put(Clean.EQUIPMENT, ExchangeMapper.equipmentToJson(data.equipment ?: Equipment()))
        put(Clean.LOGS, ExchangeMapper.logsToJson(data.logs.orEmpty()))
    }

    /** Texte d'export, indenté de 2 espaces comme `JSON.stringify(…, null, 2)`. */
    fun exportText(data: AppData, exportedAt: Instant): String =
        PRETTY.encodeToString(JsonElement.serializer(), exportJson(data, exportedAt))

    /**
     * Lit un texte collé ou partagé : JSON brut (ancien copier-coller, espaces et retours
     * compris) ou charge base64url(gzip(JSON)), avec ou sans `=` final ; puis `cleanData`
     * strict.
     * @throws ImportException avec le message à afficher.
     */
    fun parseImport(text: String): ImportPreview {
        val cleaned = clean.cleanData(decode(text), strict = true)
        val data = ExchangeMapper.toAppData(cleaned)
        return ImportPreview(data, summary(data))
    }

    /** Texte → JSON (`JSON.parse` strict), en décompressant la forme base64url(gzip). */
    fun decode(text: String): JsonElement {
        val raw = Js.trim(text)
        if (raw.isEmpty()) throw ImportException(EMPTY)
        return try {
            JsonText.parse(raw)
        } catch (notJson: ImportException) {
            // Pas du JSON : peut-être une charge compressée (sinon, même refus que la PWA).
            val unpacked = try {
                gunzipBase64Url(raw)
            } catch (_: ImportException) {
                throw notJson
            }
            JsonText.parse(unpacked)
        }
    }

    private fun gunzipBase64Url(payload: String): String {
        val compact = payload.filterNot { Js.trim(it.toString()).isEmpty() }.trimEnd('=')
        if (compact.isEmpty() || compact.any { it !in BASE64_CHARS }) throw ImportException(JsonText.UNREADABLE)
        val bytes = try {
            Base64.getUrlDecoder().decode(compact.replace('+', '-').replace('/', '_'))
        } catch (_: IllegalArgumentException) {
            throw ImportException(JsonText.UNREADABLE)
        }
        if (bytes.size < 2 || bytes[0] != 0x1f.toByte() || bytes[1] != 0x8b.toByte()) {
            throw ImportException(JsonText.UNREADABLE)
        }
        return try {
            GZIPInputStream(bytes.inputStream()).use { input ->
                val out = ByteArrayOutputStream()
                val buffer = ByteArray(BUFFER)
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    out.write(buffer, 0, n)
                    if (out.size() > MAX_DECOMPRESSED) throw ImportException(JsonText.UNREADABLE)
                }
                out.toString(Charsets.UTF_8.name())
            }
        } catch (_: IOException) {
            throw ImportException(JsonText.UNREADABLE)
        }
    }

    companion object {
        const val APP_ID = "calisthenie-maison"
        const val FORMAT_VERSION = 1
        const val EMPTY = "colle d'abord un texte exporté"

        private const val BUFFER = 8192
        private const val MAX_DECOMPRESSED = 64 * 1024 * 1024 // garde-fou contre une « bombe » gzip
        private const val BASE64_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_+/"

        private val ISO = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC)

        private val PRETTY = Json {
            prettyPrint = true
            prettyPrintIndent = "  "
        }

        /** `new Date().toISOString()` : UTC, millisecondes, suffixe Z. */
        fun isoString(instant: Instant): String = ISO.format(instant)

        /** « 6 séances, 3 exercices perso, 42 entrées de suivi » (sections absentes omises). */
        fun summary(data: AppData): String {
            val parts = buildList {
                data.sessions?.let { add(count(it.size, "séance", "séances")) }
                data.customExos?.let { add(count(it.size, "exercice perso", "exercices perso")) }
                data.logs?.let { add(count(it.size, "entrée de suivi", "entrées de suivi")) }
                if (isEmpty()) {
                    if (data.settings != null) add("réglages")
                    if (data.equipment != null) add("équipement")
                }
            }
            return parts.joinToString(", ")
        }

        /** Accord français : 0 et 1 au singulier. */
        private fun count(n: Int, singular: String, plural: String) = "$n ${if (n > 1) plural else singular}"
    }
}
