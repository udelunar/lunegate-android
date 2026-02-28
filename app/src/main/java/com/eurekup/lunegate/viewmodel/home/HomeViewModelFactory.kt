package com.eurekup.lunegate.viewmodel.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.eurekup.lunegate.domain.usecases.GetCurrentStatusStream
import com.eurekup.lunegate.domain.usecases.GetHouseCapabilityItems
import com.eurekup.lunegate.domain.usecases.GetHouseLocation
import com.rocket.core.crashreporting.logger.CrashLogger
import kotlinx.coroutines.CoroutineDispatcher
import org.koin.core.KoinComponent
import org.koin.core.inject

class HomeViewModelFactory : ViewModelProvider.Factory, KoinComponent {
    private val dispatcher: CoroutineDispatcher by inject()
    private val crashLogger: CrashLogger by inject()
    private val getHouseLocation: GetHouseLocation by inject()
    private val getHouseCapabilityItems: GetHouseCapabilityItems by inject()
    private val getCurrentStatusStream: GetCurrentStatusStream by inject()

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(
                    dispatcher = dispatcher,
                    getHouseLocation = getHouseLocation,
                    getHouseCapabilityItems = getHouseCapabilityItems,
                    getCurrentStatusStream = getCurrentStatusStream
                ) as T
            }
            else -> {
                throw IllegalArgumentException("ViewModel not found")
            }
        }
    }
}
