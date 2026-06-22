package com.roko.ciao

import android.app.Application
import com.roko.ciao.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class CiaoApplication: Application() {

    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@CiaoApplication)
            androidLogger()
        }
    }
}