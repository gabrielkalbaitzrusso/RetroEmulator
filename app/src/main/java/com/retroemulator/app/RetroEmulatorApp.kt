package com.retroemulator.app

import android.app.Application
import android.content.Context
import com.retroemulator.app.data.local.AppDatabase
import com.retroemulator.app.data.remote.RetroAchievementsApi
import com.retroemulator.app.core.save.SaveStateManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Application class - inicializa componentes globais
 */
class RetroEmulatorApp : Application() {

    // Application Scope para operações assíncronas
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // Database
    lateinit var database: AppDatabase
        private set

    // RetroAchievements API
    lateinit var retroAchievementsApi: RetroAchievementsApi
        private set

    // Save State Manager
    lateinit var saveStateManager: SaveStateManager
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        
        // Inicializar database
        database = AppDatabase.getDatabase(this)
        
        // Inicializar API do RetroAchievements
        retroAchievementsApi = RetroAchievementsApi()
        
        // Inicializar gerenciador de save states
        saveStateManager = SaveStateManager(this)
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        // Pode adicionar inicialização de Crashlytics aqui se necessário
    }

    companion object {
        lateinit var instance: RetroEmulatorApp
            private set

        val appContext: Context
            get() = instance.applicationContext
    }
}
