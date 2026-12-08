package com.example.swimapp

import android.app.Application
import com.example.swimapp.di.dbModule
import com.example.swimapp.di.firebaseModule
import com.example.swimapp.di.repositoryModule
import com.example.swimapp.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class SwimApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@SwimApp)
            modules(
                firebaseModule,
                dbModule,
                repositoryModule,
                viewModelModule
            )
        }
    }
}