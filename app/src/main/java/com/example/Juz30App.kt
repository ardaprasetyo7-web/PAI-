package com.example

import android.app.Application
import com.example.data.Juz30Database
import com.example.data.Juz30Repository

class Juz30App : Application() {
    lateinit var database: Juz30Database
        private set
    lateinit var repository: Juz30Repository
        private set

    override fun onCreate() {
        super.onCreate()
        database = Juz30Database.getInstance(this)
        repository = Juz30Repository(this, database.memorizationDao())
    }
}
