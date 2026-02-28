package com.eurekup.lunegate.viewmodel.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.eurekup.lunegate.domain.model.Blind
import com.eurekup.lunegate.domain.usecases.GetHouseBlindsStream
import com.eurekup.lunegate.domain.usecases.MoveAllBlindsDown
import com.eurekup.lunegate.domain.usecases.MoveAllBlindsUp
import com.eurekup.lunegate.domain.usecases.MoveBlindDown
import com.eurekup.lunegate.domain.usecases.MoveBlindUp
import com.eurekup.lunegate.domain.usecases.StopAllBlinds
import com.eurekup.lunegate.domain.usecases.StopBlind
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.AppCoordinator
import com.rocket.android.core.viewmodel.BaseViewModel
import com.rocket.android.core.viewmodel.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.collect

@Suppress("LongParameterList")
class BlindViewModel(
    dispatcher: CoroutineDispatcher,
    private val appCoordinator: AppCoordinator,
    private val getHouseBlindsStream: GetHouseBlindsStream,
    private val moveBlindUp: MoveBlindUp,
    private val moveBlindDown: MoveBlindDown,
    private val stopBlind: StopBlind,
    private val moveAllBlindsUp: MoveAllBlindsUp,
    private val moveAllBlindsDown: MoveAllBlindsDown,
    private val stopAllBlinds: StopAllBlinds
) : BaseViewModel(dispatcher = dispatcher) {

    private var _blinds = MutableLiveData<Result<List<Any>>>()
    val blinds: LiveData<Result<List<Any>>>
        get() = _blinds

    init {
        getBlinds()
    }

    fun onBack() = appCoordinator.goBack()

    private fun getBlinds() {
        launch {
            getHouseBlindsStream().collect { response ->
                response.fold(
                    { _blinds.postValue(Result.Error(it)) },
                    {
                        it?.let {
                            val list = mutableListOf<Any>()
                            list.apply {
                                add(it.all)
                                addAll(it.blind)
                            }
                            _blinds.postValue(Result.Success(list))
                        }
                    }
                )
            }
        }
    }

    fun moveUp(blind: Blind) {
        launch {
            moveBlindUp(MoveBlindUp.Params.forBlind(blind))
        }
    }

    fun moveDown(blind: Blind) {
        launch {
            moveBlindDown(MoveBlindDown.Params.forBlind(blind))
        }
    }

    fun stop(blind: Blind) {
        launch {
            stopBlind(StopBlind.Params.forBlind(blind))
        }
    }

    fun moveAllUp() {
        launch {
            moveAllBlindsUp()
        }
    }

    fun moveAllDown() {
        launch {
            moveAllBlindsDown()
        }
    }

    fun stopAll() {
        launch {
            stopAllBlinds()
        }
    }
}
