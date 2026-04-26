package com.example.animefans

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.KoinApplication
import org.koin.core.context.startKoin
import org.koin.ksp.generated.*

@KoinApplication
@ComponentScan("com.example.animefans")
class AnimeFansApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@AnimeFansApp)
        }
    }
}
