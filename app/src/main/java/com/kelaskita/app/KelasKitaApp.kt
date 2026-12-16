package com.kelaskita.app

import android.app.Application
import com.kelaskita.app.data.local.SessionManager
import com.kelaskita.app.data.remote.RetrofitClient
import com.kelaskita.app.data.repository.KelasKitaRepository

class KelasKitaApp : Application() {

    lateinit var repository: KelasKitaRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val session = SessionManager(this)
        val api = RetrofitClient.create(this, session)
        repository = KelasKitaRepository(this, api, session)
    }
}
