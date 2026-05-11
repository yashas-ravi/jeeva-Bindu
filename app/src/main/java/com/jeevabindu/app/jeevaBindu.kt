package com.jeevabindu.app

import android.app.Application
import com.google.firebase.FirebaseApp

class JeevaBinduApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}