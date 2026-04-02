package com.aura.app.data.repo

import com.aura.app.data.dao.AuraDao
import com.aura.app.data.model.AppSession
import com.aura.app.data.model.Insight
import com.aura.app.data.model.UserEvent
import kotlinx.coroutines.flow.Flow

class AuraRepository(private val dao: AuraDao) {
    fun observeSessions(): Flow<List<AppSession>> = dao.observeSessions()
    fun observeInsights(): Flow<List<Insight>> = dao.observeInsights()

    suspend fun logEvent(event: UserEvent) = dao.insertEvent(event)
    suspend fun logSession(session: AppSession) = dao.insertSession(session)
    suspend fun logInsight(insight: Insight) = dao.insertInsight(insight)

    suspend fun getRecentSessions(limit: Int = 100) = dao.getRecentSessions(limit)
    suspend fun getSessionsSince(fromTime: Long) = dao.getSessionsSince(fromTime)
    suspend fun getRecentHabitLoops(limit: Int = 50) = dao.getRecentHabitLoops(limit)
    suspend fun getHabitLoopsSince(fromTime: Long) = dao.getHabitLoopsSince(fromTime)
    suspend fun getRecentInterruptions(limit: Int = 50) = dao.getRecentInterruptions(limit)
    suspend fun getInterruptionsSince(fromTime: Long) = dao.getInterruptionsSince(fromTime)
    suspend fun getRecentMoodCheckins(limit: Int = 50) = dao.getRecentMoodCheckins(limit)
    suspend fun getMoodCheckinsSince(fromTime: Long) = dao.getMoodCheckinsSince(fromTime)
    suspend fun getRecentEventsByType(eventType: String, limit: Int = 50) = dao.getRecentEventsByType(eventType, limit)
    suspend fun getEventsByTypeSince(eventType: String, fromTime: Long) = dao.getEventsByTypeSince(eventType, fromTime)
    suspend fun getRecentInsights(limit: Int = 50) = dao.getRecentInsights(limit)

    suspend fun clearAll() {
        dao.clearEvents()
        dao.clearSessions()
        dao.clearInsights()
    }
}
