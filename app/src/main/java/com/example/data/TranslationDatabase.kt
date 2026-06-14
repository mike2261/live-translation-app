package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_sessions")
data class SavedSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val langA: String,
    val langB: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "subtitle_items",
    foreignKeys = [
        ForeignKey(
            entity = SavedSession::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["sessionId"])]
)
data class SubtitleItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val sender: String, // "A" or "B"
    val originalText: String,
    val translatedText: String,
    val originalLang: String,
    val targetLang: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface TranslationDao {
    @Query("SELECT * FROM saved_sessions ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<SavedSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SavedSession): Long

    @Query("DELETE FROM saved_sessions WHERE id = :sessionId")
    suspend fun deleteSessionById(sessionId: Long)

    @Query("SELECT * FROM subtitle_items WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getSubtitlesForSession(sessionId: Long): Flow<List<SubtitleItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubtitle(subtitle: SubtitleItem): Long

    @Query("DELETE FROM subtitle_items WHERE sessionId = :sessionId")
    suspend fun clearSubtitlesForSession(sessionId: Long)
}

@Database(entities = [SavedSession::class, SubtitleItem::class], version = 1, exportSchema = false)
abstract class TranslationDatabase : RoomDatabase() {
    abstract fun translationDao(): TranslationDao
}
