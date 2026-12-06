package com.kopimap.app

import android.app.Application
import com.kopimap.app.data.local.AppDatabase
import com.kopimap.app.data.local.SessionManager
import com.kopimap.app.data.repository.AuthRepository
import com.kopimap.app.data.repository.CafeRepository
import org.osmdroid.config.Configuration

class KopiMapApplication : Application() {

    lateinit var sessionManager: SessionManager
        private set

    lateinit var authRepository: AuthRepository
        private set

    lateinit var cafeRepository: CafeRepository
        private set

    override fun onCreate() {
        super.onCreate()
        sessionManager = SessionManager(this)
        sessionManager.applySavedTheme()

        // Konfigurasi OpenStreetMap (osmdroid)
        Configuration.getInstance().apply {
            userAgentValue = packageName
        }

        val database = AppDatabase.getInstance(this)
        authRepository = AuthRepository(this, database.userDao(), sessionManager)
        cafeRepository = CafeRepository(this, database.cafeDao())
    }
}
