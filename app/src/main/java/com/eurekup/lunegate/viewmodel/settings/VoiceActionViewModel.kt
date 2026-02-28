package com.eurekup.lunegate.viewmodel.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.eurekup.lunegate.domain.model.VoiceActionHeaderItem
import com.eurekup.lunegate.domain.model.VoiceActionHeaderType
import com.eurekup.lunegate.domain.model.VoiceActionItemElement
import com.eurekup.lunegate.domain.model.VoiceActionType
import com.eurekup.lunegate.domain.model.VoiceRecognizeStatus
import com.eurekup.lunegate.domain.usecases.VoiceActionRecognize
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.AppCoordinator
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.DialogCoordinator
import com.rocket.android.core.viewmodel.BaseViewModel
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect

class VoiceActionViewModel(
    dispatcher: CoroutineDispatcher,
    private val appCoordinator: AppCoordinator,
    private val dialogCoordinator: DialogCoordinator,
    private val voiceActionRecognize: VoiceActionRecognize
) : BaseViewModel(dispatcher = dispatcher) {

    private var _voiceActions = MutableLiveData<List<VoiceActionItemElement>>()
    val voiceActions: LiveData<List<VoiceActionItemElement>>
        get() = _voiceActions

    private var _speechRecognizeStatus =
        MutableLiveData<Either<Failure, Pair<VoiceActionType, VoiceRecognizeStatus>>>()
    val speechRecognizeStatus: LiveData<Either<Failure, Pair<VoiceActionType, VoiceRecognizeStatus>>>
        get() = _speechRecognizeStatus

    init {
        voiceActions()
    }

    private fun voiceActions() {
        launch {
            val actionsList = mutableListOf<VoiceActionItemElement>(
                VoiceActionHeaderItem(VoiceActionHeaderType.HEATING),
                VoiceActionType.HEATING_ON,
                VoiceActionType.HEATING_OFF,
                VoiceActionHeaderItem(VoiceActionHeaderType.COOLER),
                VoiceActionType.COOLER_ON,
                VoiceActionType.COOLER_OFF,
                VoiceActionHeaderItem(VoiceActionHeaderType.BLINDS),
                VoiceActionType.BLINDS_UP_ALL,
                VoiceActionType.BLINDS_DOWN_ALL,
                VoiceActionHeaderItem(VoiceActionHeaderType.SECURITY),
                VoiceActionType.SECURITY_ON,
                VoiceActionType.SECURITY_OFF
            )
            _voiceActions.postValue(actionsList)
        }
    }

    fun onBack() = appCoordinator.goBack()

    fun recognizeAction(voiceAction: VoiceActionType) {
        launch(Dispatchers.Main) {
            voiceActionRecognize(VoiceActionRecognize.Params.forAction(voiceAction)).collect { either ->
                either.fold(
                    {
                        // dialogCoordinator.showError(it)
                        _speechRecognizeStatus.value = Left(it)
                    },
                    {
                        _speechRecognizeStatus.value =
                            Right(Pair(first = voiceAction, second = it))
                    }
                )
            }
        }
    }
}
