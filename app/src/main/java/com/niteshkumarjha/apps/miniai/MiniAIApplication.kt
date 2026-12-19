package com.niteshkumarjha.apps.miniai

import android.app.Application
import com.niteshkumarjha.apps.miniai.data.database.AppDatabase
import com.niteshkumarjha.apps.miniai.data.repository.ExperimentRepositoryImpl
import com.niteshkumarjha.apps.miniai.data.repository.ModelRepositoryImpl
import com.niteshkumarjha.apps.miniai.domain.repositories.ExperimentRepository
import com.niteshkumarjha.apps.miniai.domain.repositories.ModelRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber

class MiniAIApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val modelRepository: ModelRepository by lazy {
        ModelRepositoryImpl(this, database.aiModelDao())
    }
    val experimentRepository: ExperimentRepository by lazy {
        ExperimentRepositoryImpl(database.experimentDao())
    }

    override fun onCreate() {
        super.onCreate()
        Timber.plant(Timber.DebugTree())

        applicationScope.launch {
            modelRepository.initializeBundledModel()
        }
    }
}
