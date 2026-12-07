package com.karelisio.kalisto.data.db

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver

/**
 * Base locale. Schémas exportés dans `app/schemas` (commités) : toute évolution passe par
 * une migration testée, jamais par `fallbackToDestructiveMigration`.
 */
@Database(
    entities = [
        SessionEntity::class,
        SessionExoEntity::class,
        CustomExoEntity::class,
        LogEntity::class,
        LogExoEntity::class,
    ],
    version = 1,
    exportSchema = true,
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
