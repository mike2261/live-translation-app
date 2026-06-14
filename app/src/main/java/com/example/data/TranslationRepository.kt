package com.example.data

import kotlinx.coroutines.flow.Flow

class TranslationRepository(private val dao: TranslationDao) {
    val allSessions: Flow<List<SavedSession>> = dao.getAllSessions()

    fun getSubtitles(sessionId: Long): Flow<List<SubtitleItem>> {
        return dao.getSubtitlesForSession(sessionId)
    }

    suspend fun createSession(title: String, langA: String, langB: String): Long {
        val session = SavedSession(title = title, langA = langA, langB = langB)
        return dao.insertSession(session)
    }

    suspend fun addSubtitle(subtitle: SubtitleItem): Long {
        return dao.insertSubtitle(subtitle)
    }

    suspend fun deleteSession(sessionId: Long) {
        dao.deleteSessionById(sessionId)
    }
}
