package com.karelisio.kalisto.data.db

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Relation

/** Séance ; [position] garde l'ordre de la liste (comme le tableau de la PWA). */
@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val id: String,
    val position: Int,
    val name: String,
    val restBetween: Double?,
)

/** Exercice de séance ; [sides] : unilatéral (version material-design), null = clé absente. */
@Entity(
    tableName = "session_exos",
    primaryKeys = ["sessionId", "position"],
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class SessionExoEntity(
    val sessionId: String,
    val position: Int,
    val libId: String,
    val name: String,
    val icon: String,
    val type: String,
    val sets: Int,
    @ColumnInfo(name = "val") val value: Int,
    val rest: Int,
    val sides: Boolean? = null,
)

/** Exercice perso ; [muscles] et [tips] : listes JSON en texte ; [sides] comme pour une séance. */
@Entity(tableName = "custom_exos")
data class CustomExoEntity(
    @PrimaryKey val id: String,
    val position: Int,
    val name: String,
    val cat: String,
    val type: String,
    val icon: String,
    val sets: Int,
    @ColumnInfo(name = "val") val value: Int,
    val rest: Int,
    val equip: String?,
    val level: String?,
    val bandTip: String?,
    val muscles: String,
    val tips: String,
    val sides: Boolean? = null,
)

/**
 * Entrée du suivi. L'id PWA ([id]) peut être vide ou dupliqué : la clé est [rowId].
 * [dateISO] est gardé brut ; [instantMillis] en est la lecture (null si illisible).
 * Bilan material-design : [note] null = clés `feeling`/`note` absentes (format web) ;
 * [feeling] = code du ressenti ou null.
 */
@Entity(tableName = "logs", indices = [Index("position")])
data class LogEntity(
    @PrimaryKey(autoGenerate = true) val rowId: Long = 0,
    val position: Int,
    val id: String,
    val sessionName: String,
    val dateISO: String,
    val instantMillis: Long?,
    val feeling: String? = null,
    val note: String? = null,
)

/**
 * Exercice d'une entrée du suivi. [actualSets]/[actualVal] null = clés absentes (format
 * material-design) ; [reps] = valeur JSON de la clé `reps` (`null` ou liste d'entiers), SQL
 * NULL si la clé est absente (format web).
 */
@Entity(
    tableName = "log_exos",
    primaryKeys = ["logRowId", "position"],
    foreignKeys = [
        ForeignKey(
            entity = LogEntity::class,
            parentColumns = ["rowId"],
            childColumns = ["logRowId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class LogExoEntity(
    val logRowId: Long,
    val position: Int,
    val name: String,
    val icon: String,
    val type: String,
    val plannedSets: Int,
    val plannedVal: Int,
    val completed: Boolean,
    val actualSets: Int?,
    val actualVal: Int?,
    val reps: String? = null,
)

data class SessionWithExos(
    @Embedded val session: SessionEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["sessionId"])
    val exos: List<SessionExoEntity>,
)

data class LogWithExos(
    @Embedded val log: LogEntity,
    @Relation(parentColumns = ["rowId"], entityColumns = ["logRowId"])
    val exos: List<LogExoEntity>,
)
