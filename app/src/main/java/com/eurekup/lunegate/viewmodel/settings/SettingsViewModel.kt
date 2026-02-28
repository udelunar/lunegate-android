package com.eurekup.lunegate.viewmodel.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.eurekup.lunegate.domain.model.Capability
import com.eurekup.lunegate.domain.usecases.GetBrightnessStream
import com.eurekup.lunegate.domain.usecases.GetDynamicBrightnessStream
import com.eurekup.lunegate.domain.usecases.GetGeofenceStatus
import com.eurekup.lunegate.domain.usecases.GetHouseCapabilities
import com.eurekup.lunegate.domain.usecases.SetBrightness
import com.eurekup.lunegate.domain.usecases.SetGeofence
import com.eurekup.lunegate.domain.usecases.TurnOnDynamicBrightness
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.AppCoordinator
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.DialogCoordinator
import com.rocket.android.core.viewmodel.BaseViewModel
import com.rocket.android.core.viewmodel.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.collect

enum class SettingsOption {
    LOCALIZATION, BRIGHTNESS, SECURITY_CODE, VOICE_ACTION, ADD_HOUSE, CHANGE_HOUSE
}

@Suppress("LongParameterList")
class SettingsViewModel(
    dispatcher: CoroutineDispatcher,
    private val appCoordinator: AppCoordinator,
    private val dialogCoordinator: DialogCoordinator,
    private val getHouseCapabilities: GetHouseCapabilities,
    private val getBrightnessStream: GetBrightnessStream,
    private val getDynamicBrightnessStream: GetDynamicBrightnessStream,
    private val turnOnDynamicBrightness: TurnOnDynamicBrightness,
    private val setBrightness: SetBrightness,
    private val setGeofence: SetGeofence,
    private val getGeofenceStatus: GetGeofenceStatus
) : BaseViewModel(dispatcher = dispatcher) {

    val options: LiveData<List<SettingsOption>>
        get() = _options

    val brightness: LiveData<Result<Int>>
        get() = _brightness

    val dynamicBrightness: LiveData<Result<Boolean>>
        get() = _dynamicBrightness

    val geofenceStatus: LiveData<Result<Boolean>>
        get() = _geofenceStatus

    private var _options = MutableLiveData<List<SettingsOption>>()
    private var _brightness = MutableLiveData<Result<Int>>()
    private var _dynamicBrightness = MutableLiveData<Result<Boolean>>()
    private var _geofenceStatus = MutableLiveData<Result<Boolean>>()

    init {
        getOptions()
    }

    fun activateGeofencing(on: Boolean) {
        launch {
            setGeofence(SetGeofence.Params.forStatus(on))
        }
    }

    fun turnThermostatDynamicBrightness(on: Boolean) {
        launch {
            turnOnDynamicBrightness(TurnOnDynamicBrightness.Params.forStatus(on))
        }
    }

    fun setThermostatBrightness(progress: Int) {
        launch {
            setBrightness(SetBrightness.Params.forProgress(progress.toDouble()))
        }
    }

    fun editSecurityCode() {
        appCoordinator.goToEditSecurityCode()
    }

    fun createVoiceActions() {
        appCoordinator.goToCreateVoiceActions()
    }

    fun addHouse() {
        appCoordinator.goToAddHouse()
    }

    fun changeHouse() {
        appCoordinator.goToChangeHouse()
    }

    private fun getOptions() {
        launch {
            getHouseCapabilities().fold(
                {
                },
                { list ->
                    var optionsList = mutableListOf<SettingsOption>(
                        SettingsOption.VOICE_ACTION,
                        SettingsOption.ADD_HOUSE,
                        SettingsOption.CHANGE_HOUSE
                    )
                    if (list.contains(Capability.SECURE)) {
                        optionsList.add(SettingsOption.LOCALIZATION)
                        optionsList.add(SettingsOption.SECURITY_CODE)
                        getHouseGeofenceStatus()
                    }
                    if (list.contains(Capability.HEATING) || list.contains(Capability.COOLER)) {
                        optionsList.add(SettingsOption.BRIGHTNESS)
                        getBrightness()
                        getDynamicBrightness()
                    }
                    _options.postValue(optionsList)
                }
            )
        }
    }

    private fun getHouseGeofenceStatus() {
        launch {
            getGeofenceStatus().fold(
                { _geofenceStatus.postValue(Result.Success(false)) },
                { _geofenceStatus.postValue(Result.Success(it)) }
            )
        }
    }

    private fun getBrightness() {
        launch {
            getBrightnessStream().collect { response ->
                response.fold(
                    {
                        dialogCoordinator.showError(it)
                        _brightness.postValue(Result.Error(it))
                    },
                    {
                        it?.let {
                            _brightness.postValue(Result.Success(it.toInt()))
                        }
                    }
                )
            }
        }
    }

    private fun getDynamicBrightness() {
        launch {
            getDynamicBrightnessStream().collect { response ->
                response.fold(
                    {
                        dialogCoordinator.showError(it)
                        _dynamicBrightness.postValue(Result.Error(it))
                    },
                    {
                        it?.let {
                            _dynamicBrightness.postValue(Result.Success(it))
                        }
                    }
                )
            }
        }
    }
}
