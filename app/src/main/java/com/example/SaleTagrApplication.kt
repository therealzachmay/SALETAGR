package com.example

import android.app.Application
import com.example.data.local.SaleTagrDatabase
import com.example.data.repository.SaleTagrRepository

class AppContainer(application: Application) {
    private val database: SaleTagrDatabase by lazy {
        SaleTagrDatabase.getInstance(application)
    }

    val repository: SaleTagrRepository by lazy {
        SaleTagrRepository(database.dao())
    }
}

class SaleTagrApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
