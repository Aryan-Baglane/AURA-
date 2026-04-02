package com.aura.app

import android.app.Application
import com.aura.app.data.db.AppDatabase
import com.aura.app.data.repo.AuraRepository
import com.aura.app.runanywhere.RunAnywhereManager

class AuraApplication : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { AuraRepository(database.dao()) }

    override fun onCreate() {
        super.onCreate()
        RunAnywhereManager.init(this)
    }
}
