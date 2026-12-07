package com.karelisio.kalisto.data.db

import android.content.Context
import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver

/**
 * Base locale. Schémas exportés dans `app/schemas` (commités) : toute évolution passe par
 * une migration testée, jamais par `fallbackToDestructiveMigration`.
 *
 * - v1 → v2 (champs de la version material-design) : colonnes ajoutées, nullables, sans
 *   valeur par défaut (`session_exos.sides`, `custom_exos.sides`, `logs.feeling`/`note`,
 *   `log_exos.reps`) ; `log_exos.actualSets`/`actualVal` deviennent nullables (table recréée
 *   par Room, lignes copiées telles quelles). Test : `KalistoMigrationTest`.
 */
@Database(
    entities = [
        SessionEntity::class,
        SessionExoEntity::class,
        CustomExoEntity::class,
        LogEntity::class,
        LogExoEntity::class,
    ],
    version = 2,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class KalistoDatabase : RoomDatabase() {

    abstract fun dao(): KalistoDao

    companion object {
        const val NAME = "kalisto.db"

        fun build(context: Context): KalistoDatabase =
            Room.databaseBuilder(context.applicationContext, KalistoDatabase::class.java, NAME)
                .setDriver(AndroidSQLiteDriver())
                .build()
    }
}
