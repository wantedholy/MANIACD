package com.maniacd.fitness

import android.app.Application
import com.maniacd.fitness.ai.AiServiceRouter
import com.maniacd.fitness.data.local.AppDatabase
import com.maniacd.fitness.data.repository.FitnessRepository
import com.maniacd.fitness.data.security.ApiKeyVault

class ManiacdApp : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var apiKeyVault: ApiKeyVault
        private set

    lateinit var fitnessRepository: FitnessRepository
        private set

    lateinit var aiServiceRouter: AiServiceRouter
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        apiKeyVault = ApiKeyVault(this)
        fitnessRepository = FitnessRepository(database)
        aiServiceRouter = AiServiceRouter(apiKeyVault)
    }
}
