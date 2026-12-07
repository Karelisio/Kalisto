package com.karelisio.kalisto.player.review

import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Feeling
import com.karelisio.kalisto.domain.FlexKind
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import com.karelisio.kalisto.exchange.ExchangeMapper
import com.karelisio.kalisto.exchange.TestSupport
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

/** Entrée de suivi construite par le bilan : format identique à `saveReview` de material-design. */
class SessionReviewTest {

    private val session = Session(
        id = "s_full",
        name = "Full Body Débutant",
        exos = listOf(
            SessionExo("squat", "Squats", "🦵", ExoType.REPS, 3, 20, 45),
            SessionExo("plank", "Gainage (Planche)", "🧘", ExoType.TIME, 3, 30, 30),
            SessionExo("pushup", "Pompes", "💪", ExoType.REPS, 1, 10, 60),
        ),
    )
    private val instant = Instant.parse("2026-12-07T09:05:03.007Z")

    @Test
    fun `reponses initiales - comme prevu, une case par serie valant l objectif (startSession)`() {
        assertEquals(
            listOf(
                ReviewAnswer(false, listOf("20", "20", "20")),
                ReviewAnswer(false, listOf("30", "30", "30")),
                ReviewAnswer(false, listOf("10")),
            ),
            SessionReview.initialAnswers(session),
        )
        assertEquals(listOf("5"), ReviewAnswer.initial(session.exos[0].copy(sets = 0, value = 5)).reps)
    }

    @Test
    fun `entree de suivi - meme JSON que saveReview, cles dans le meme ordre`() {
        val answers = listOf(
            ReviewAnswer(false, listOf("1", "1", "1")), // comme prévu : les cases sont ignorées
            ReviewAnswer(true, listOf("30", "45", "31")),
            ReviewAnswer(true, listOf("abc")),
        )
        val log = SessionReview.buildLog(session, answers, instant, Feeling.GOOD, "  Bien  ")
        val expected = """
            {"id":"log_1796634303007","sessionName":"Full Body Débutant","dateISO":"2026-12-07T09:05:03.007Z","exercises":[
             {"name":"Squats","icon":"🦵","type":"reps","plannedSets":3,"plannedVal":20,"completed":true,"reps":null},
             {"name":"Gainage (Planche)","icon":"🧘","type":"time","plannedSets":3,"plannedVal":30,"completed":true,"reps":[30,45,31]},
             {"name":"Pompes","icon":"💪","type":"reps","plannedSets":1,"plannedVal":10,"completed":false,"reps":[0]}
            ],"feeling":"good","note":"Bien"}
        """.trimIndent()
        TestSupport.assertJsonEquals(Json.parseToJsonElement(expected), ExchangeMapper.logToJson(log))
    }

    @Test
    fun `entrees de suivi - identiques a celles du vrai saveReview de material-design (golden node)`() {
        val scenarios = TestSupport.resourceJson("/golden/md_golden.json").jsonObject.getValue("review").jsonArray
        assertTrue(scenarios.size >= 5)
        assertTrue(scenarios.any { it.jsonObject.containsKey("played") })
        val fullBody = TestSupport.library.defaultSessions.first { it.id == "s_full" }
        scenarios.forEach { s ->
            val o = s.jsonObject
            val answers = o.getValue("answers").jsonArray.map { a ->
                val ans = a.jsonObject
                ReviewAnswer(ans.getValue("detailed").jsonPrimitive.boolean, ans.getValue("reps").jsonArray.map { it.jsonPrimitive.content })
            }
            // Séance jouée avec échauffement / étirements (`toFlexExo` : libId null, srcId, meta).
            val played = o["played"]?.jsonObject?.let { p ->
                fullBody.copy(
                    exos = p.getValue("exos").jsonArray.map { it.jsonObject }.map { e ->
                        val meta = e["meta"]?.jsonPrimitive?.contentOrNull
                        if (meta == null) {
                            fullBody.exos.first { it.libId == e.getValue("libId").jsonPrimitive.content }
                        } else {
                            SessionExo(
                                libId = e.getValue("srcId").jsonPrimitive.content,
                                name = e.getValue("name").jsonPrimitive.content,
                                icon = e.getValue("icon").jsonPrimitive.content,
                                type = ExoType.TIME,
                                sets = e.getValue("sets").jsonPrimitive.content.toInt(),
                                value = e.getValue("val").jsonPrimitive.content.toInt(),
                                rest = e.getValue("rest").jsonPrimitive.content.toInt(),
                                sides = e.getValue("sides").jsonPrimitive.boolean,
                                meta = FlexKind.entries.first { it.code == meta },
                            )
                        }
                    },
                )
            }
            val log = SessionReview.buildLog(
                played ?: fullBody,
                answers,
                Instant.ofEpochMilli(o.getValue("at").jsonPrimitive.long),
                Feeling.fromCode(o.getValue("feeling").jsonPrimitive.contentOrNull),
                o.getValue("note").jsonPrimitive.content,
            )
            TestSupport.assertJsonEquals(o.getValue("log"), ExchangeMapper.logToJson(log), o.getValue("name").jsonPrimitive.content)
        }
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
        val answers = listOf(
            ReviewAnswer(true, listOf("99999", "12abc", "")),
            ReviewAnswer(false, listOf("30", "30", "30")),
            ReviewAnswer(true, listOf(" 7")),
        )
        val json: JsonElement = ExchangeMapper.logToJson(
            SessionReview.buildLog(session, answers, instant, Feeling.HARD, "x".repeat(2500)),
        )
        val cleaned = TestSupport.clean().cleanLog(json, strict = true)
        TestSupport.assertJsonEquals(json, cleaned)
        // Valeur au-delà des bornes de l'import : plafonnée dès l'enregistrement, note bornée à 2000.
        assertEquals("[9999,12,0]", json.jsonObject.getValue("exercises").jsonArray[0].jsonObject.getValue("reps").toString())
        assertEquals(2000, json.jsonObject.getValue("note").jsonPrimitive.content.length)
    }

    @Test
    fun `lecture des valeurs - parseInt de la PWA, jamais negatif, plafonne a 9999`() {
        mapOf(
            "12" to 12, " 12 " to 12, "12abc" to 12, "3.7" to 3, "" to 0, "abc" to 0, "-5" to 0, "+4" to 4,
            "0x10" to 16, "1e3" to 1, "99999" to 9999, " 8" to 8, "٣" to 0,
        ).forEach { (text, expected) -> assertEquals("« $text »", expected, SessionReview.readCount(text)) }
    }

    @Test
    fun `reussite - comme prevu, ou chaque serie au moins a l objectif`() {
        val e = session.exos[0]
        assertTrue(ReviewAnswer(false, listOf("0")).completed(e))
        assertTrue(ReviewAnswer(true, listOf("20", "25", "20")).completed(e))
        assertEquals(false, ReviewAnswer(true, listOf("20", "19", "30")).completed(e))
        assertEquals(listOf(true, false, true), SessionReview.completed(session, listOf(
            ReviewAnswer(false, emptyList()), ReviewAnswer(true, listOf("30", "x", "30")), ReviewAnswer(true, listOf("10")),
        )))
    }

    @Test
    fun `echauffement et etirements - reponses preparees mais hors bilan et hors suivi`() {
        val warm = SessionExo("w_jacks", "Jumping Jacks", "✖️", ExoType.TIME, 1, 30, 12, sides = false, meta = FlexKind.WARMUP)
        val cool = SessionExo("s_quads", "Étirement quadriceps", "🦵", ExoType.TIME, 1, 30, 15, sides = true, meta = FlexKind.STRETCH)
        val played = session.copy(exos = listOf(warm) + session.exos + cool)
        val answers = SessionReview.initialAnswers(played)
        assertEquals(5, answers.size)
        val log = SessionReview.buildLog(played, answers, instant)
        assertEquals(session.exos.map { it.name }, log.exercises.map { it.name })
        assertEquals(3 + 3 + 1, SessionReview.setsDone(played, answers))
        val (main, mainAnswers) = SessionReview.withoutFlex(played, answers)
        assertEquals(session, main)
        assertEquals(SessionReview.initialAnswers(session), mainAnswers)
    }

    @Test
    fun `series faites - toutes si comme prevu, sinon series non nulles`() {
        val answers = listOf(ReviewAnswer(false, listOf("0", "0", "0")), ReviewAnswer(true, listOf("30", "0", "abc")), ReviewAnswer(true, listOf("4")))
        assertEquals(3 + 1 + 1, SessionReview.setsDone(session, answers))
    }
}
