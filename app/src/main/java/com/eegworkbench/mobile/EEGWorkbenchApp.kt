package com.eegworkbench.mobile

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Main Application class for EEG Workbench Mobile.
 * Uses Hilt for dependency injection.
 */
@HiltAndroidApp
class EEGWorkbenchApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize any app-wide components here
    }
}
