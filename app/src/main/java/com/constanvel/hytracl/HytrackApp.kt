package com.constanvel.hytracl

import android.app.Application

/** Runs before any screen, also when Android restores the app on another one: loads data pasien saved on the device. */
class HytrackApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Local.open(this)
    }
}
