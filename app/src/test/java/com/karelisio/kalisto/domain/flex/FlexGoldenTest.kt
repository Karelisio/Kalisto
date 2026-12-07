package com.karelisio.kalisto.domain.flex

import com.karelisio.kalisto.domain.Equipment
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.FlexKind
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionMath
import com.karelisio.kalisto.domain.Settings
import com.karelisio.kalisto.domain.WarmupMode
import com.karelisio.kalisto.exchange.ExchangeMapper
import com.karelisio.kalisto.exchange.TestSupport
import com.karelisio.kalisto.ui.sessions.exerciseIndex
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Différentiel JS ↔ Kotlin de l'échauffement / des étirements automatiques : le VRAI code de
 * la version material-design a tourné avec mulberry32 (`node tools/gen_flex_golden.mjs`) ; le
 * port Kotlin, avec le même générateur et la même graine, doit retenir les mêmes mouvements
 * dans le même ordre.
 */
class FlexGoldenTest {

    private val golden = TestSupport.resourceJson("/golden/flex_golden.json").jsonObject
    private val library = TestSupport.library
    private val catalog = library.flexCatalog
    private val byId = exerciseIndex(library.lookup(emptyList()))
    private val extra = ExchangeMapper.sessionFromJson(golden.getValue("extra").jsonObject)
    private val sessions = (library.defaultSessions + extra).associateBy { it.id }

    private fun equipment(all: Boolean) = Equipment(all, all, all, all, all)

    @Test
    fun `chaque cas du golden - memes mouvements, meme ordre, memes champs`() {
        val cases = golden.getValue("cases").jsonArray.map { it.jsonObject }
        assertEquals(7 * 2 * 2 * 2 * 3, cases.size)
        cases.forEach { c ->
            val session = sessions.getValue(c.str("session"))
            val mode = WarmupMode.fromCode(c.str("mode"))
            val eq = equipment(c.getValue("equipment").jsonPrimitive.boolean)
            val avoid = c.getValue("avoidLunges").jsonPrimitive.boolean
            val random = Mulberry32(c.getValue("seed").jsonPrimitive.long.toInt())
            val label = "${session.id}/${mode.code}/eq=${eq.bands}/lunges=$avoid/seed=${c["seed"]}"

            val weights = Flex.muscleWeights(session, byId::get)
            val expectedWeights = c.getValue("weights").jsonObject
            assertEquals("$label poids", expectedWeights.keys.toList(), weights.keys.toList())
            expectedWeights.forEach { (k, v) -> assertEquals("$label poids $k", v.jsonPrimitive.double, weights.getValue(k), 0.0) }

            val warm = Flex.warmup(session, catalog, mode, eq, avoid, byId::get, random)
            val cool = Flex.stretches(session, catalog, mode, eq, avoid, byId::get, random)
            assertExos("$label échauffement", c.getValue("warmup").jsonArray.map { it.jsonObject }, warm, FlexKind.WARMUP)
            assertExos("$label étirements", c.getValue("stretch").jsonArray.map { it.jsonObject }, cool, FlexKind.STRETCH)
        }
    }

    private fun assertExos(label: String, expected: List<JsonObject>, actual: List<com.karelisio.kalisto.domain.SessionExo>, kind: FlexKind) {
        assertEquals("$label : ids", expected.map { it.str("srcId") }, actual.map { it.libId })
        expected.zip(actual).forEach { (e, a) ->
            assertEquals(label, e.str("meta"), a.meta?.code)
            assertEquals(kind, a.meta)
            assertEquals(label, e.str("name"), a.name)
            assertEquals(label, e.str("icon"), a.icon)
            assertEquals(ExoType.TIME, a.type)
            assertEquals(label, e.getValue("sets").jsonPrimitive.int, a.sets)
            assertEquals(label, e.getValue("val").jsonPrimitive.int, a.value)
            assertEquals(label, e.getValue("rest").jsonPrimitive.int, a.rest)
            assertEquals(label, e.getValue("sides").jsonPrimitive.boolean, a.sides)
        }
    }

    @Test
    fun `withFlex - copie echauffement + seance + etirements, seance d origine intacte`() {
        val session = sessions.getValue("s_full")
        val played = Flex.withFlex(session, catalog, Settings(), Equipment(), byId::get, Mulberry32(1))
        val case = golden.getValue("cases").jsonArray.map { it.jsonObject }
            .first { it.str("session") == "s_full" && it.str("mode") == "short" && !it.bool("equipment") && !it.bool("avoidLunges") && it["seed"]!!.jsonPrimitive.int == 1 }
        val warmIds = case.getValue("warmup").jsonArray.map { it.jsonObject.str("srcId") }
        val coolIds = case.getValue("stretch").jsonArray.map { it.jsonObject.str("srcId") }
        assertEquals(warmIds + session.exos.map { it.libId } + coolIds, played.exos.map { it.libId })
        assertEquals(session.exos, played.exos.filter { it.meta == null })
        assertEquals(6, session.exos.size)
        assertTrue(session.exos.all { it.meta == null })
        // Échauffement désactivé : la séance telle quelle.
        assertSame(session, Flex.withFlex(session, catalog, Settings(warmup = false), Equipment(), byId::get, Mulberry32(1)))
    }

    @Test
    fun `estimation - estimateFlexSeconds et minutes des cartes`() {
        val est = golden.getValue("estimate").jsonObject
        assertEquals(est.getValue("off").jsonPrimitive.int, Flex.estimateSeconds(catalog, false, WarmupMode.SHORT))
        assertEquals(est.getValue("short").jsonPrimitive.int, Flex.estimateSeconds(catalog, true, WarmupMode.SHORT))
        assertEquals(est.getValue("long").jsonPrimitive.int, Flex.estimateSeconds(catalog, true, WarmupMode.LONG))
        golden.getValue("cards").jsonArray.map { it.jsonObject }.forEach { c ->
            val s: Session = sessions.getValue(c.str("session"))
            assertEquals(c.getValue("workSec").jsonPrimitive.double, SessionMath.estimatedSeconds(s), 0.0)
            listOf("off" to null, "short" to WarmupMode.SHORT, "long" to WarmupMode.LONG).forEach { (key, mode) ->
                val flexSec = Flex.estimateSeconds(catalog, mode != null, mode ?: WarmupMode.SHORT)
                val expected = c.getValue(key).jsonObject
                assertEquals("${s.id} $key", expected.getValue("estMin").jsonPrimitive.int, SessionMath.estimatedMinutes(s, flexSec))
                assertEquals("${s.id} $key", expected.getValue("flexMin").jsonPrimitive.int, SessionMath.flexMinutes(flexSec))
            }
        }
    }

    @Test
    fun `mulberry32 - premieres valeurs connues et bornes`() {
        val r = Mulberry32(1)
        val values = List(1000) { r() }
        assertTrue(values.all { it >= 0.0 && it < 1.0 })
        assertFalse(values.distinct().size < 990)
        // Valeur de référence de mulberry32(1) en JS : 0.6270739405881613.
        assertEquals(0.6270739405881613, Mulberry32(1)(), 0.0)
    }

    private fun JsonObject.str(key: String) = getValue(key).jsonPrimitive.content
    private fun JsonObject.bool(key: String) = getValue(key).jsonPrimitive.boolean
}
