package com.sofraplan.app

import android.app.Application
import com.sofraplan.app.data.store.AuthAndPreferencesStore

class SofraPlanApplication : Application() {
    lateinit var store: AuthAndPreferencesStore
        private set

    override fun onCreate() {
        super.onCreate()
        store = AuthAndPreferencesStore(this)
    }
}
