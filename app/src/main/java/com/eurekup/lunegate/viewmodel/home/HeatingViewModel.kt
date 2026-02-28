package com.eurekup.lunegate.viewmodel.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.eurekup.lunegate.domain.model.Heating
import com.eurekup.lunegate.domain.usecases.DecreaseHeater
import com.eurekup.lunegate.domain.usecases.GetHouseHeatingStream
import com.eurekup.lunegate.domain.usecases.IncreaseHeater
import com.eurekup.lunegate.domain.usecases.TurnOnHeater
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.AppCoordinator
import com.rocket.android.core.viewmodel.BaseViewModel
import com.rocket.android.core.viewmodel.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.collect

class HeatingViewModel(
    dispatcher: CoroutineDispatcher,
    private val appCoordinator: AppCoordinator,
    private val getHouseHeatingStream: GetHouseHeatingStream,
    private val decreaseHeater: DecreaseHeater,
    private val increaseHeater: IncreaseHeater,
    private val turnOnHeater: TurnOnHeater
) : BaseViewModel(dispatcher = dispatcher) {

    private var _heating = MutableLiveData<Result<Heating>>()
    val heating: LiveData<Result<Heating>>
        get() = _heating

    init {
        getHeating()
    }

    fun onBack() = appCoordinator.goBack()

    private fun getHeating() {
        launch {
            getHouseHeatingStream().collect { response ->
                response.fold(
                    { _heating.postValue(Result.Error(it)) },
                    { it?.let { _heating.postValue(Result.Success(it)) } }
                )
            }
        }
    }

    fun decrease() {
        launch {
            decreaseHeater()
        }
    }

    fun increase() {
        launch {
            increaseHeater()
        }
    }

    fun turnOn(checked: Boolean) {
        launch {
            turnOnHeater(TurnOnHeater.Params.forStatus(checked))
        }
    }
}
