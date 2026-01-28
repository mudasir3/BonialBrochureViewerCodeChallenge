package com.bonial.brochureviewer

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

/**
 * Application class for the Bonial Brochure Viewer.
 * Initializes Hilt for dependency injection and Timber for logging.
 */
@HiltAndroidApp
class BrochureApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Initialize Timber for logging
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        
        Timber.d("BrochureApplication initialized")
    }
}
