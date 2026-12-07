package com.karelisio.kalisto.update

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.longOrNull

/** APK attaché à une GitHub Release. */
data class ReleaseAsset(val name: String, val url: String, val size: Long)

/** Dernière GitHub Release utile à la mise à jour. */
data class ReleaseInfo(
    val tag: String,
    val version: AppVersion,
    val body: String,
    val asset: ReleaseAsset?,
)

/** Lecture de la réponse de `GET /repos/{owner}/{repo}/releases/latest`. */
object ReleaseParser {

    private val APK_NAME = Regex("""^kalisto-v.+\.apk$""", RegexOption.IGNORE_CASE)
    private val json = Json { ignoreUnknownKeys = true }

    /** Null si la réponse est illisible, un brouillon, une préversion ou un tag hors semver. */
    fun parse(text: String): ReleaseInfo? {
        val root = runCatching { json.parseToJsonElement(text) as? JsonObject }.getOrNull() ?: return null
        if (root.bool("draft") == true || root.bool("prerelease") == true) return null
        val tag = root.string("tag_name") ?: return null
        val version = AppVersion.parseOrNull(tag) ?: return null
        val assets = (root["assets"] as? JsonArray).orEmpty().mapNotNull { asset(it as? JsonObject) }
            .filter { APK_NAME.matches(it.name) }
        // L'APK nommé d'après le tag (kalisto-vX.Y.Z.apk) en priorité, sinon le premier kalisto-v*.apk.
        val apk = assets.firstOrNull { it.name.equals("kalisto-$tag.apk", ignoreCase = true) } ?: assets.firstOrNull()
        return ReleaseInfo(tag = tag, version = version, body = root.string("body").orEmpty(), asset = apk)
    }

    private fun asset(o: JsonObject?): ReleaseAsset? {
        o ?: return null
        val name = o.string("name") ?: return null
        val url = o.string("browser_download_url")?.takeIf { it.startsWith("https://") } ?: return null
        val size = (o["size"] as? JsonPrimitive)?.longOrNull ?: 0L
        return ReleaseAsset(name, url, size)
    }

    private fun JsonObject.string(key: String): String? = (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content
    private fun JsonObject.bool(key: String): Boolean? = (this[key] as? JsonPrimitive)?.booleanOrNull
}
