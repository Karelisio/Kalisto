package com.karelisio.kalisto.player.review

import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.exchange.ExchangeMapper
import com.karelisio.kalisto.exchange.TestSupport
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

/** Entrée de suivi construite par le bilan : format identique à `saveReview` de la PWA. */
class SessionReviewTest {

    private val session = Session(
        id = "s_full",
        name = "Full Body Débutant",
        exos = listOf(
            SessionExo("squat", "Squats", "🦵", ExoType.REPS, 3, 20, 45),
            SessionExo("plank", "Gainage (Planche)", "🧘", ExoType.TIME, 3, 30, 30),
            SessionExo("pushup", "Pompes", "💪", ExoType.REPS, 3, 10, 60),
        ),
    )
    private val instant = Instant.parse("2026-12-07T09:05:03.007Z")

    @Test
    fun `reponses initiales - reussi, reel = objectif (finishSession)`() {
        assertEquals(
            listOf(ReviewAnswer(true, "3", "20"), ReviewAnswer(true, "3", "30"), ReviewAnswer(true, "3", "10")),
            SessionReview.initialAnswers(session),
        )
    }

    @Test
    fun `entree de suivi - meme JSON que saveReview, cles dans le meme ordre`() {
        val answers = listOf(
            ReviewAnswer(true, "1", "1"), // réussi : les valeurs saisies sont ignorées
            ReviewAnswer(false, "2", "25"),
            ReviewAnswer(false, "", "abc"),
        )
        val log = SessionReview.buildLog(session, answers, instant)
        val expected = """
            {"id":"log_1796634303007","sessionName":"Full Body Débutant","dateISO":"2026-12-07T09:05:03.007Z","exercises":[
             {"name":"Squats","icon":"🦵","type":"reps","plannedSets":3,"plannedVal":20,"completed":true,"actualSets":3,"actualVal":20},
             {"name":"Gainage (Planche)","icon":"🧘","type":"time","plannedSets":3,"plannedVal":30,"completed":false,"actualSets":2,"actualVal":25},
             {"name":"Pompes","icon":"💪","type":"reps","plannedSets":3,"plannedVal":10,"completed":false,"actualSets":0,"actualVal":0}
            ]}
        """.trimIndent()
        TestSupport.assertJsonEquals(Json.parseToJsonElement(expected), ExchangeMapper.logToJson(log))
    }

    @Test
    fun `entree de suivi - identique a celle du vrai saveReview de la PWA (golden node)`() {
        val golden = TestSupport.resourceJson("/golden/player_traces.json").jsonObject.getValue("review").jsonObject
        val answers = golden.getValue("answers").jsonArray.map { a ->
            val o = a.jsonObject
            ReviewAnswer(o.getValue("completed").jsonPrimitive.boolean, o.getValue("actualSets").jsonPrimitive.content, o.getValue("actualVal").jsonPrimitive.content)
        }
        val fullBody = TestSupport.library.defaultSessions.first { it.id == "s_full" }
        val log = SessionReview.buildLog(fullBody, answers, Instant.ofEpochMilli(golden.getValue("at").jsonPrimitive.long))
        TestSupport.assertJsonEquals(golden.getValue("log"), ExchangeMapper.logToJson(log))
    }

    @Test
    fun `date - toISOString, millisecondes toujours presentes`() {
        val log = SessionReview.buildLog(session, SessionReview.initialAnswers(session), Instant.parse("2026-01-02T03:04:05Z"))
        assertEquals("2026-01-02T03:04:05.000Z", log.dateISO)
        assertEquals("log_1767323045000", log.id)
        val micro = SessionReview.buildLog(session, SessionReview.initialAnswers(session), Instant.parse("2026-01-02T03:04:05.123456789Z"))
        assertEquals("2026-01-02T03:04:05.123Z", micro.dateISO)
    }

    @Test
    fun `entree de suivi - inchangee par cleanLog strict`() {
        val answers = listOf(ReviewAnswer(false, "99999", "12abc"), ReviewAnswer(true, "", ""), ReviewAnswer(false, " 7", "-3"))
        val json: JsonElement = ExchangeMapper.logToJson(SessionReview.buildLog(session, answers, instant))
        val cleaned = TestSupport.clean().cleanLog(json, strict = true)
        TestSupport.assertJsonEquals(json, cleaned)
    }

    @Test
    fun `lecture des valeurs - parseInt de la PWA, jamais negatif, plafonne a 9999`() {
        mapOf(
            "12" to 12, " 12 " to 12, "12abc" to 12, "3.7" to 3, "" to 0, "abc" to 0, "-5" to 0, "+4" to 4,
            "0x10" to 16, "1e3" to 1, "99999" to 9999, " 8" to 8, "٣" to 0,
        ).forEach { (text, expected) -> assertEquals("« $text »", expected, SessionReview.readCount(text)) }
    }

    @Test
    fun `series faites - objectif si reussi, sinon saisie`() {
        val answers = listOf(ReviewAnswer(true, "0", "0"), ReviewAnswer(false, "2", "10"), ReviewAnswer(false, "x", "1"))
        assertEquals(3 + 2 + 0, SessionReview.setsDone(session, answers))
    }
}
