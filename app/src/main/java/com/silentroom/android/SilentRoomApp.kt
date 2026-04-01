package com.silentroom.android

import android.app.Application
import com.silentroom.android.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class SilentRoomApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@SilentRoomApp)
            modules(appModule)
        }
    }
}
