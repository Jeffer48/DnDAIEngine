package com.dndaiengine

import android.app.Application
import com.dndaiengine.data.local.SeedHelper
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class DnDApplication : Application() {
    @Inject
    lateinit var seedHelper: SeedHelper

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            seedHelper.seedAll(this@DnDApplication)
        }
    }
}
