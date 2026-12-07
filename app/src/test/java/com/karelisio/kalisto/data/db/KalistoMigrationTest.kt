package com.karelisio.kalisto.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.karelisio.kalisto.domain.CustomExo
import com.karelisio.kalisto.domain.ExoType
import com.karelisio.kalisto.domain.Feeling
import com.karelisio.kalisto.domain.Log
import com.karelisio.kalisto.domain.LogExo
import com.karelisio.kalisto.domain.LogReview
import com.karelisio.kalisto.domain.Session
import com.karelisio.kalisto.domain.SessionExo
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Migration 1 → 2 : une base v1 remplie (créée en SQL brut depuis le schéma commité
 * `app/schemas/…/1.json`, comme l'aurait laissée la version précédente) est ouverte par la
 * base actuelle (Room v2, migration automatique, schéma validé par Room à l'ouverture) :
 * chaque ligne est relue à l'identique, les nouvelles colonnes valent « absent », puis la
 * base accepte des données au format material-design.
 */
@RunWith(RobolectricTestRunner::class)
class KalistoMigrationTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val name = "migration-test.db"

    @Before
    fun setUp() {
        context.deleteDatabase(name)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(name)
    }

    /** Base v1 : tables, index et requêtes d'installation de 1.json, puis les lignes [V1_ROWS]. */
    private fun createV1Database() {
        val schema = Json.parseToJsonElement(File(SCHEMAS, "1.json").readText()).jsonObject.getValue("database").jsonObject
        assertEquals(1, schema.getValue("version").jsonPrimitive.int)
        val file = context.getDatabasePath(name)
        file.parentFile?.mkdirs()
        val db = SQLiteDatabase.openOrCreateDatabase(file, null)
        try {
            schema.getValue("entities").jsonArray.forEach { e ->
                val entity = e.jsonObject
                val table = entity.getValue("tableName").jsonPrimitive.content
                fun sql(key: String) = key.replace("\${TABLE_NAME}", table)
                db.execSQL(sql(entity.getValue("createSql").jsonPrimitive.content))
                entity["indices"]?.jsonArray?.forEach { i -> db.execSQL(sql(i.jsonObject.getValue("createSql").jsonPrimitive.content)) }
            }
            schema.getValue("setupQueries").jsonArray.forEach { db.execSQL(it.jsonPrimitive.content) }
            V1_ROWS.forEach(db::execSQL)
            db.version = 1
        } finally {
            db.close()
        }
    }

    private fun openV2(): KalistoDatabase =
        Room.databaseBuilder(context, KalistoDatabase::class.java, name).setDriver(AndroidSQLiteDriver()).build()

    @Test
    fun `base v1 remplie ouverte en v2 - aucune donnee perdue`() = runBlocking<Unit> {
        createV1Database()
        val room = openV2()
        try {
            val dao = room.dao()
            assertEquals(EXPECTED_SESSIONS, EntityMapper.sessions(dao.sessions(), dao.sessionExos()))
            assertEquals(EXPECTED_CUSTOM, dao.customExos().map(EntityMapper::customExo))
            val logRows = dao.logs()
            assertEquals(listOf(1L, 2L, 3L, 4L), logRows.map { it.rowId })
            assertEquals(listOf(1_767_261_600_000L, 1_771_054_200_000L, null, 1_772_323_200_000L), logRows.map { it.instantMillis })
            val exoRows = dao.logExos()
            // Nouvelles colonnes : « absent » (pas de bilan, pas de clé reps) ; anciennes : intactes.
            assertEquals(listOf(null, null, null, null), logRows.map { it.note })
            assertEquals(listOf(null, null, null, null), exoRows.map { it.reps })
            assertEquals(listOf(3, 2, 0, 3), exoRows.map { it.actualSets })
            assertEquals(listOf(20, 25, 0, 20), exoRows.map { it.actualVal })
            assertEquals(EXPECTED_LOGS, EntityMapper.logs(logRows, exoRows))
        } finally {
            room.close()
        }
    }

    @Test
    fun `apres migration - donnees material-design ecrites et relues, puis reouverture`() = runBlocking<Unit> {
        createV1Database()
        val mdLog = Log(
            "log_1796634303007", "Jambes unilatérales", "2026-12-07T09:05:03.007Z",
            listOf(
                LogExo("Pistol squat", "🦵", ExoType.REPS, 3, 5, false, reps = listOf(5, 4, 0)),
                LogExo("Chevilles", "🦶", ExoType.TIME, 3, 30, true, hasReps = true),
            ),
            LogReview(Feeling.HARD, "Genou gauche sensible 🦵\nÀ refaire."),
        )
        val sessions = EXPECTED_SESSIONS + Session(
            "s_uni", "Uni", exos = listOf(SessionExo("pistol_squat", "Pistol squat", "🦵", ExoType.REPS, 3, 5, 60, sides = true)),
        )
        val custom = EXPECTED_CUSTOM + CustomExo("custom_3", "Fente bulgare", "Bas du corps", ExoType.REPS, "🦵", 3, 8, 60, sides = false)
        openV2().let { room ->
            try {
                room.dao().replaceAll(EntityMapper.sessionRows(sessions), EntityMapper.customExoRows(custom), EntityMapper.logRows(EXPECTED_LOGS + mdLog))
            } finally {
                room.close()
            }
        }
        // Réouverture (sans migration cette fois) : tout est relu à l'identique.
        val room = openV2()
        try {
            val dao = room.dao()
            assertEquals(sessions, EntityMapper.sessions(dao.sessions(), dao.sessionExos()))
            assertEquals(custom, dao.customExos().map(EntityMapper::customExo))
            assertEquals(EXPECTED_LOGS + mdLog, EntityMapper.logs(dao.logs(), dao.logExos()))
        } finally {
            room.close()
        }
    }

    private companion object {
        val SCHEMAS = File("schemas/com.karelisio.kalisto.data.db.KalistoDatabase")

        /** Lignes telles que les écrivait la version 1 (booléens 0/1, listes en JSON). */
        val V1_ROWS = listOf(
            "INSERT INTO sessions VALUES ('s_full',0,'Full Body',NULL),('s_old',1,'Ancienne',30.0),('s_x',2,'Repos 1.5',1.5)",
            "INSERT INTO session_exos VALUES ('s_full',0,'squat','Squats','🦵','reps',3,20,45),('s_full',1,'plank','Gainage','🧘','time',3,30,30)," +
                "('s_old',0,'','Étirements','⭐','time',1,120,0),('s_x',0,'custom_1','Archer','🏹','reps',3,6,90)",
            "INSERT INTO custom_exos VALUES ('custom_1',0,'Archer','Haut du corps – Push','reps','🏹',3,6,90,'pullupBar','Avancé','Élastique sous la poitrine.'," +
                "'[\"Pectoraux\",\"Triceps\"]','[\"Descends lentement.\"]'),('custom_2',1,'Chaise','Bas du corps','time','⭐',3,40,20,NULL,NULL,NULL,'[]','[]')",
            "INSERT INTO logs VALUES (1,0,'log_1','Full Body','2026-01-01T10:00:00.000Z',1767261600000),(2,1,'','Ancienne','2026-02-14T07:30:00Z',1771054200000)," +
                "(3,2,'log_1','Full Body','hier',NULL),(4,3,'log_4','Vide','2026-03-01T00:00:00.000Z',1772323200000)",
            "INSERT INTO log_exos VALUES (1,0,'Squats','🦵','reps',3,20,1,3,20),(1,1,'Gainage','🧘','time',3,30,0,2,25)," +
                "(2,0,'Étirements','⭐','time',1,120,0,0,0),(3,0,'Squats','🦵','reps',3,20,1,3,20)",
        )

        val EXPECTED_SESSIONS = listOf(
            Session(
                "s_full", "Full Body",
                exos = listOf(
                    SessionExo("squat", "Squats", "🦵", ExoType.REPS, 3, 20, 45),
                    SessionExo("plank", "Gainage", "🧘", ExoType.TIME, 3, 30, 30),
                ),
            ),
            Session("s_old", "Ancienne", 30.0, listOf(SessionExo("", "Étirements", "⭐", ExoType.TIME, 1, 120, 0))),
            Session("s_x", "Repos 1.5", 1.5, listOf(SessionExo("custom_1", "Archer", "🏹", ExoType.REPS, 3, 6, 90))),
        )

        val EXPECTED_CUSTOM = listOf(
            CustomExo(
                "custom_1", "Archer", "Haut du corps – Push", ExoType.REPS, "🏹", 3, 6, 90, "pullupBar", "Avancé",
                "Élastique sous la poitrine.", listOf("Pectoraux", "Triceps"), listOf("Descends lentement."),
            ),
            CustomExo("custom_2", "Chaise", "Bas du corps", ExoType.TIME, "⭐", 3, 40, 20),
        )

        val EXPECTED_LOGS = listOf(
            Log(
                "log_1", "Full Body", "2026-01-01T10:00:00.000Z",
                listOf(
                    LogExo("Squats", "🦵", ExoType.REPS, 3, 20, true, 3, 20),
                    LogExo("Gainage", "🧘", ExoType.TIME, 3, 30, false, 2, 25),
                ),
            ),
            Log("", "Ancienne", "2026-02-14T07:30:00Z", listOf(LogExo("Étirements", "⭐", ExoType.TIME, 1, 120, false, 0, 0))),
            Log("log_1", "Full Body", "hier", listOf(LogExo("Squats", "🦵", ExoType.REPS, 3, 20, true, 3, 20))),
            Log("log_4", "Vide", "2026-03-01T00:00:00.000Z", emptyList()),
        )
    }
}
