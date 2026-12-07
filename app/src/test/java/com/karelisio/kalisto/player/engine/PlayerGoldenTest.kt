package com.karelisio.kalisto.player.engine

import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.exchange.TestSupport
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Différentiel JS ↔ Kotlin : le VRAI code du lecteur de la PWA a été exécuté sur les 6 séances
 * par défaut (`node tools/gen_player_golden.mjs`) ; le moteur Kotlin rejoue les mêmes
 * scénarios et doit produire la même trace (étapes, instants, bips, vibrations). Sans
 * exercice `sides` ni échauffement (désactivé), le moteur material-design reste identique.
 */
class PlayerGoldenTest {

    private val golden = TestSupport.resourceJson("/golden/player_traces.json").jsonObject
    private val sessions = TestSupport.library.defaultSessions

    private fun goldenFor(id: String): JsonObject =
        golden.getValue("sessions").jsonArray.map { it.jsonObject }.first { it.getValue("id").jsonPrimitive.content == id }

    @Test
    fun `les 6 seances par defaut sont couvertes, dans l ordre`() {
        assertEquals(6, sessions.size)
        assertEquals(sessions.map { it.id }, golden.getValue("sessions").jsonArray.map { it.jsonObject.getValue("id").jsonPrimitive.content })
    }

    @Test
    fun `seance jouee en entier - meme trace que la PWA`() {
        sessions.forEach { s -> assertTrace(s.id, goldenFor(s.id).getValue("autoRun"), Replay(s).autoRun()) }
    }

    @Test
    fun `passer chaque etape - meme trace que la PWA`() {
        sessions.forEach { s -> assertTrace(s.id, goldenFor(s.id).getValue("skipAll"), Replay(s).skipAll()) }
    }

    @Test
    fun `reglage du premier repos - memes restes que la PWA`() {
        sessions.forEach { s -> assertTrace(s.id, goldenFor(s.id).getValue("restAdjust"), Replay(s).restAdjust()) }
    }

    private fun assertTrace(id: String, expected: JsonElement, actual: JsonArray) {
        val e = expected.jsonArray
        // Message lisible : première entrée divergente.
        val firstDiff = e.indices.firstOrNull { it >= actual.size || !same(e[it], actual[it]) }
        if (firstDiff != null || e.size != actual.size) {
            val i = firstDiff ?: minOf(e.size, actual.size)
            throw AssertionError("$id : trace différente à l'entrée $i\n attendu ${e.getOrNull(i)}\n obtenu  ${actual.getOrNull(i)}")
        }
        TestSupport.assertJsonEquals(e, actual, id)
    }

    private fun same(a: JsonElement, b: JsonElement): Boolean = try {
        TestSupport.assertJsonEquals(a, b)
        true
    } catch (_: AssertionError) {
        false
    }

    /** Rejoue un scénario de `gen_player_golden.mjs` sur le moteur, avec une horloge simulée. */
    private class Replay(session: Session) {
        var now = 0L
        val engine = PlayerEngine(session) { now }
        val trace = mutableListOf<JsonElement>()
        private var lastKey: String? = null

        fun autoRun(): JsonArray {
            emit(engine.begin())
            record()
            repeat(100_000) {
                val s = engine.state
                when {
                    s.isFinished -> return JsonArray(trace)
                    s.awaitsSetDone -> emit(engine.completeSet())
                    !s.running -> emit(engine.resume())
                    else -> {
                        now += requireNotNull(engine.millisToNextTick())
                        emit(engine.tick())
                    }
                }
                record()
            }
            error("séance sans fin")
        }

        fun skipAll(): JsonArray {
            emit(engine.begin())
            record()
            while (!engine.state.isFinished) {
                emit(engine.skip())
                record()
            }
            return JsonArray(trace)
        }

        fun restAdjust(): JsonArray {
            engine.begin()
            engine.skip()
            val out = mutableListOf<JsonElement>()
            fun step(label: String, action: () -> Unit) {
                action()
                val cd = requireNotNull(engine.state.countdown)
                out += buildJsonObject {
                    put("action", label)
                    put("t", now)
                    put("remaining", cd.shownSecond)
                    put("running", cd.running)
                }
            }
            fun advance(ms: Long) {
                now += ms
                engine.tick()
            }
            step("advance1300") { advance(1300) }
            step("minus") { engine.adjustRest(-PlayerEngine.REST_ADJUST_STEP) }
            step("advance600") { advance(600) }
            step("plus") { engine.adjustRest(PlayerEngine.REST_ADJUST_STEP) }
            repeat(4) { step("minus") { engine.adjustRest(-PlayerEngine.REST_ADJUST_STEP) } }
            step("plus") { engine.adjustRest(PlayerEngine.REST_ADJUST_STEP) }
            step("advance2400") { advance(2400) }
            step("plus") { engine.adjustRest(PlayerEngine.REST_ADJUST_STEP) }
            return JsonArray(out)
        }

        /** Sons et vibrations de la PWA correspondant à chaque événement du moteur. */
        private fun emit(events: List<PlayerEvent>) = events.forEach { e ->
            when (e) {
                is PlayerEvent.CountdownBeep -> beep(880, 120)
                PlayerEvent.CountdownEnded -> { beep(1200, 260); vibrate(120, 60, 120) }
                PlayerEvent.SetCompleted -> { beep(1200, 220); vibrate(80) }
                PlayerEvent.SessionFinished -> { beep(660, 150); beep(880, 150); beep(1100, 220); vibrate(100, 50, 100, 50, 150) }
                is PlayerEvent.ExerciseStarted, PlayerEvent.LastSet, is PlayerEvent.RestStarted -> Unit // annonces natives
                // Version material-design seulement : jamais émis par ces séances (ni `sides` ni échauffement).
                is PlayerEvent.FlexStarted, PlayerEvent.SideSwitch, is PlayerEvent.SideBreakBeep, PlayerEvent.SideBreakEnded,
                is PlayerEvent.ResumeBeep,
                -> error("événement inattendu sans sides ni échauffement : $e")
            }
        }

        private fun beep(freq: Int, dur: Int) {
            trace += buildJsonObject { put("t", now); put("kind", "beep"); put("freq", freq); put("dur", dur) }
        }

        private fun vibrate(vararg pattern: Int) {
            trace += buildJsonObject {
                put("t", now); put("kind", "vibrate")
                put("pattern", buildJsonArray { pattern.forEach { add(kotlinx.serialization.json.JsonPrimitive(it)) } })
            }
        }

        private fun record() {
            val s = engine.state
            val key = "${s.phase}:${s.stepIndex}"
            if (key == lastKey) return
            lastKey = key
            trace += if (s.isFinished) {
                buildJsonObject { put("t", now); put("kind", "enter"); put("phase", "review") }
            } else {
                buildJsonObject {
                    put("t", now)
                    put("kind", "enter")
                    put("phase", if (s.phase == PlayerPhase.WORK) "work" else "rest")
                    put("step", s.stepIndex)
                    put("exo", s.step.exoIndex)
                    put("set", s.step.setIndex)
                    val cd = s.countdown
                    if (cd != null) put("remaining", cd.shownSecond) else put("remaining", JsonNull)
                    put("running", s.running)
                }
            }
        }
    }
}
