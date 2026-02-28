package com.eurekup.lunegate.viewmodel.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.eurekup.lunegate.domain.model.Cooler
import com.eurekup.lunegate.domain.usecases.DecreaseCooler
import com.eurekup.lunegate.domain.usecases.GetHouseCoolerStream
import com.eurekup.lunegate.domain.usecases.IncreaseCooler
import com.eurekup.lunegate.domain.usecases.TurnOnCooler
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.AppCoordinator
import com.rocket.android.core.viewmodel.BaseViewModel
import com.rocket.android.core.viewmodel.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.collect

class CoolerViewModel(
    dispatcher: CoroutineDispatcher,
    private val appCoordinator: AppCoordinator,
    private val getHouseCoolerStream: GetHouseCoolerStream,
    private val decreaseCooler: DecreaseCooler,
    private val increaseCooler: IncreaseCooler,
    private val turnOnCooler: TurnOnCooler
) : BaseViewModel(dispatcher = dispatcher) {

    private var _cooler = MutableLiveData<Result<Cooler>>()
    val cooler: LiveData<Result<Cooler>>
        get() = _cooler

    init {
        getCooler()
    }

    fun onBack() = appCoordinator.goBack()

    private fun getCooler() {
        launch {
            getHouseCoolerStream().collect { response ->
                response.fold(
                    { _cooler.postValue(Result.Error(it)) },
                    { it?.let { _cooler.postValue(Result.Success(it)) } }
                )
            }
        }
    }

    fun decrease() {
        launch {
            decreaseCooler()
        }
    }

    fun increase() {
        launch {
            increaseCooler()
        }
    }

    fun turnOn(checked: Boolean) {
        launch {
            turnOnCooler(TurnOnCooler.Params.forStatus(checked))
        }
    }
}
