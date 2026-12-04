package com.imposter.party

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ImposterApp : Application() {
    lateinit var container: AppContainer
        private set

    /** Lives as long as the process; for app-wide work like word seeding. */
    val appScope = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch { container.wordSeeder.ensureSeeded() }
    }
}
