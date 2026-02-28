package com.eurekup.lunegate.viewmodel

import com.eurekup.lunegate.BuildConfig
import com.eurekup.lunegate.domain.usecases.CheckUserSession
import com.eurekup.lunegate.domain.usecases.DoWait
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.AppCoordinator
import com.rocket.android.core.viewmodel.BaseViewModel
import kotlinx.coroutines.CoroutineDispatcher

class RootViewModel(
    dispatcher: CoroutineDispatcher,
    private val appCoordinator: AppCoordinator,
    private val doWait: DoWait,
    private val checkUserSession: CheckUserSession
) : BaseViewModel(dispatcher = dispatcher) {

    fun loadConfiguration() {
        launch {
            if (BuildConfig.DEBUG) {
                doWait(DoWait.Params.forTime(1L))
            } else {
                doWait(DoWait.Params.forTime(SPLASH_TIME))
            }

            checkUserSession().fold(
                {
                    appCoordinator.goToInvitation()
                },
                { hasSession ->
                    if (hasSession) {
                        appCoordinator.goToStart()
                    } else {
                        appCoordinator.goToInvitation()
                    }
                }
            )
        }
    }

    companion object {
        const val SPLASH_TIME = 7L
    }
}
