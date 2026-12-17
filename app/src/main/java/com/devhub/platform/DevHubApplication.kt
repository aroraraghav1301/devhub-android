package com.devhub.platform

import android.app.Application
import com.google.firebase.FirebaseApp

class DevHubApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
