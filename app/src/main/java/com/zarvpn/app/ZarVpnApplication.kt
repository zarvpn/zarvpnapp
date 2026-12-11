package com.zarvpn.app

import android.app.Application
import com.zarvpn.app.data.repository.ZarRepository
import com.zarvpn.app.worker.SubscriptionAutoUpdateWorker

class ZarVpnApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val repo = ZarRepository.getInstance(this)
        val settings = repo.state.value.settings
        SubscriptionAutoUpdateWorker.schedule(
            context = this,
            enabled = settings.autoUpdateEnabled,
            intervalHours = settings.autoUpdateIntervalHours
        )
    }
}
