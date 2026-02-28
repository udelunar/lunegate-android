package com.eurekup.lunegate

import android.app.Application
import com.eurekup.lunegate.di.Property
import com.eurekup.lunegate.di.baseModules
import com.eurekup.lunegate.ui.base.navigation.NavigatorLifecycle
import com.rocket.core.domain.di.CoreProvider
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class LunegateApplication : Application() {
    private val navigator: NavigatorLifecycle by inject()

    override fun onCreate() {
        super.onCreate()

        initDI()
        initActivityLifecycle()
    }

    private fun initDI() {
        startKoin {
            androidContext(applicationContext)
            properties(getExtraProperties())
            printLogger()

            koin.loadModules(baseModules)
            koin.createRootScope()
        }
    }

    private fun getExtraProperties(): HashMap<String, String> {
        val extraProperties = hashMapOf(
            Property.API_URL to BuildConfig.API_URL,
            Property.PRINT_LOGS to BuildConfig.DEBUG.toString()
        )
        return extraProperties
    }

    private fun initActivityLifecycle() {
        registerActivityLifecycleCallbacks(navigator.activityLifecycleCallbacks)
    }
}
