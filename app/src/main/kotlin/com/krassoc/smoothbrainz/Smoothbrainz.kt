package com.krassoc.smoothbrainz

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.context.startKoin

import com.krassoc.smoothbrainz.di.appModule
import org.koin.android.ext.koin.androidLogger
import org.koin.core.logger.Level

class Smoothbrainz : Application()
{
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@Smoothbrainz)
            //androidLogger(Level.DEBUG)
            modules(appModule)
            workManagerFactory()
        }
    }
}
