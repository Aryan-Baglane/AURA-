package com.aura.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.aura.app.data.model.AppSession
import com.aura.app.data.model.FocusSession
import com.aura.app.data.model.HabitLoop
import com.aura.app.data.model.Insight
import com.aura.app.data.model.Interruption
import com.aura.app.data.model.UserEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface AuraDao {
    @Insert suspend fun insertEvent(event: UserEvent): Long
    @Insert suspend fun insertSession(session: AppSession): Long
    @Insert suspend fun insertInsight(insight: Insight): Long
    @Insert suspend fun insertHabitLoop(loop: HabitLoop): Long
    @Insert suspend fun insertFocusSession(session: FocusSession): Long
    @Insert suspend fun insertInterruption(interruption: Interruption): Long

    @Query("SELECT * FROM user_events ORDER BY timestamp ASC")
    fun observeEvents(): Flow<List<UserEvent>>

    @Query("SELECT * FROM app_sessions ORDER BY startTime DESC")
    fun observeSessions(): Flow<List<AppSession>>

    @Query("SELECT * FROM insights ORDER BY timestamp DESC")
    fun observeInsights(): Flow<List<Insight>>

    @Query("SELECT * FROM app_sessions ORDER BY startTime DESC LIMIT :limit")
    suspend fun getRecentSessions(limit: Int): List<AppSession>

    @Query("SELECT * FROM app_sessions WHERE startTime >= :fromTime ORDER BY startTime ASC")
    suspend fun getSessionsSince(fromTime: Long): List<AppSession>

    @Query("SELECT * FROM insights ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentInsights(limit: Int): List<Insight>

    @Query("SELECT * FROM habit_loops ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentHabitLoops(limit: Int): List<HabitLoop>

    @Query("SELECT * FROM habit_loops WHERE timestamp >= :fromTime ORDER BY timestamp DESC")
    suspend fun getHabitLoopsSince(fromTime: Long): List<HabitLoop>

    @Query("SELECT * FROM interruptions ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentInterruptions(limit: Int): List<Interruption>

    @Query("SELECT * FROM interruptions WHERE timestamp >= :fromTime ORDER BY timestamp DESC")
    suspend fun getInterruptionsSince(fromTime: Long): List<Interruption>

    @Query("SELECT * FROM user_events WHERE eventType = 'MOOD_CHECKIN' ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentMoodCheckins(limit: Int): List<UserEvent>

    @Query("SELECT * FROM user_events WHERE eventType = 'MOOD_CHECKIN' AND timestamp >= :fromTime ORDER BY timestamp ASC")
    suspend fun getMoodCheckinsSince(fromTime: Long): List<UserEvent>

    @Query("SELECT * FROM user_events WHERE eventType = :eventType ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentEventsByType(eventType: String, limit: Int): List<UserEvent>

    @Query("SELECT * FROM user_events WHERE eventType = :eventType AND timestamp >= :fromTime ORDER BY timestamp DESC")
    suspend fun getEventsByTypeSince(eventType: String, fromTime: Long): List<UserEvent>


    @Query("DELETE FROM user_events")
    suspend fun clearEvents()

    @Query("DELETE FROM app_sessions")
    suspend fun clearSessions()

    @Query("DELETE FROM insights")
    suspend fun clearInsights()
}
