package com.example

import android.app.Application
import com.example.data.local.PaiAttendDatabase
import com.example.data.repository.PaiAttendRepository
import com.example.security.SessionManager

class PaiAttendApp : Application() {
    lateinit var database: PaiAttendDatabase
        private set
    lateinit var repository: PaiAttendRepository
        private set
    lateinit var sessionManager: SessionManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = PaiAttendDatabase.getInstance(this)
        repository = PaiAttendRepository(database.paiAttendDao())
        sessionManager = SessionManager(this)
    }
}
