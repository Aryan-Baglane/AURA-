package com.aura.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.aura.app.data.dao.AuraDao
import com.aura.app.data.model.AppSession
import com.aura.app.data.model.FocusSession
import com.aura.app.data.model.HabitLoop
import com.aura.app.data.model.Insight
import com.aura.app.data.model.Interruption
import com.aura.app.data.model.UserEvent

@Database(
    entities = [
        UserEvent::class, 
        AppSession::class, 
        Insight::class, 
        HabitLoop::class, 
        FocusSession::class, 
        Interruption::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AuraDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "aura.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
