package com.eurekup.lunegate.viewmodel.themes

import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.navigation.fragment.FragmentNavigator
import androidx.work.ListenableWorker.Result.Failure
import com.eurekup.lunegate.data.error.DataFailure
import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.domain.model.Blind
import com.eurekup.lunegate.domain.model.Blinds
import com.eurekup.lunegate.domain.model.Capability
import com.eurekup.lunegate.domain.model.Day
import com.eurekup.lunegate.domain.model.Status
import com.eurekup.lunegate.domain.usecases.ActivateAtmosphere
import com.eurekup.lunegate.domain.usecases.GetHouseAtmospheresStream
import com.eurekup.lunegate.domain.usecases.GetHouseBlinds
import com.eurekup.lunegate.domain.usecases.GetHouseCapabilities
import com.eurekup.lunegate.domain.usecases.SaveAtmosphere
import com.eurekup.lunegate.ui.mapper.emptyAtmosphereEdition
import com.eurekup.lunegate.ui.mapper.toAtmosphere
import com.eurekup.lunegate.ui.mapper.toAtmosphereEdition
import com.eurekup.lunegate.ui.model.AtmosphereEdition
import com.eurekup.lunegate.ui.model.EditionBlinds
import com.eurekup.lunegate.ui.model.Time
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.AppCoordinator
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.DialogCoordinator
import com.rocket.android.core.viewmodel.BaseViewModel
import com.rocket.android.core.viewmodel.Result
import com.rocket.core.domain.functional.Either.Right
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect

@Suppress("TooManyFunctions")
class ThemesViewModel(
    dispatcher: CoroutineDispatcher,
    private val appCoordinator: AppCoordinator,
    private val dialogCoordinator: DialogCoordinator,
    private val getHouseAtmospheresStream: GetHouseAtmospheresStream,
    private val getHouseBlinds: GetHouseBlinds,
    private val saveAtmosphere: SaveAtmosphere,
    private val activateAtmosphere: ActivateAtmosphere,
    private val getHouseCapabilities: GetHouseCapabilities
) : BaseViewModel(dispatcher = dispatcher) {

    val atmospheres: LiveData<Result<List<Atmosphere>>>
        get() = _atmospheres

    val capabilities: LiveData<Result<List<Capability>>>
        get() = _capabilities

    val atmosphere: LiveData<AtmosphereEdition?>
        get() = _atmosphere

    val loading: LiveData<Result<Unit>>
        get() = _loading

    private var _atmospheres = MutableLiveData<Result<List<Atmosphere>>>()
    private var _capabilities = MutableLiveData<Result<List<Capability>>>()
    private var _atmosphere = MutableLiveData<AtmosphereEdition?>()
    private var _loading = MutableLiveData<Result<Unit>>()

    fun getAtmospheres() {
        launch {
            _atmospheres.postValue(Result.Loading())
            getHouseAtmospheresStream().collect { response ->
                response.fold(
                    {
                        _atmospheres.postValue(Result.Error(it))
                        createTheme(true)  // En caso de error ( Esto hay que revisarlo)
                    },
                    { list ->
                        list?.let {
                            _atmospheres.postValue(Result.Success(it))
                        }
                    }
                )
            }
        }
    }

    fun loadAtmosphere(currentAtmosphere: Atmosphere? = null) {
        getCapabilities()
        launch {
            _loading.postValue(Result.Loading())
            getHouseBlinds().fold(
                {
                    _loading.postValue(Result.Error(it))
                    loadCurrentAtmosphere(
                        currentAtmosphere,
                        Blinds(all = Status.STOP, blind = emptyList())
                    )
                },
                { blinds ->
                    _loading.postValue(Result.Success(Unit))
                    loadCurrentAtmosphere(currentAtmosphere, blinds)
                }
            )
        }
    }

    fun selectCurrentAtmosphere(atmosphere: Atmosphere, selected: Boolean? = null) {
        launch {
            val isActivated = selected ?: !atmosphere.active
            atmosphere.id?.let { atmosphereId ->
                activateAtmosphere(
                    ActivateAtmosphere.Params.forAtmosphere(
                        atmosphereId,
                        isActivated
                    )
                )
            }
        }
    }

    fun saveTheme() {
        launch {
            _loading.postValue(Result.Loading())
            _atmosphere.value?.let {
                if (it.name == "" || it.name.isEmpty()) {
                    _loading.postValue(Result.Error(DataFailure.LoadingImage))
                    dialogCoordinator.showError(DataFailure.UploadingImage("El nombre es obligatorio"))
                } else {
                    if (it.image == "" || it.image.isEmpty()) {
                        _loading.postValue(Result.Error(DataFailure.LoadingImage))
                        dialogCoordinator.showError(DataFailure.UploadingImage("La imagen es obligatoria"))
                    } else {
                        if (it.days.count() == 0) {
                            _loading.postValue(Result.Error(DataFailure.LoadingImage))
                            dialogCoordinator.showError(DataFailure.UploadingImage("Debe seleccionar al menos un dia"))
                        } else {
                            saveAtmosphere(SaveAtmosphere.Params.forAtmosphere(it.toAtmosphere())).fold(
                                {
                                    _loading.postValue(Result.Error(it))
                                    dialogCoordinator.showError(it)
                                },
                                { updated ->
                                    if (updated) {
                                        _loading.postValue(Result.Success(Unit))
                                        dialogCoordinator.showSuccess()
                                        discardTheme()
                                    } else {
                                        _loading.postValue(Result.Error(DataFailure.LoadingImage))
                                        Right(DataFailure.LoadingImage)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    fun discardTheme() {
        appCoordinator.goBack()
    }

    fun editTheme(element: Atmosphere?, extras: FragmentNavigator.Extras?) {
        appCoordinator.goToEditTheme(element, extras)
    }

    fun createTheme(first: Boolean = false) {
        appCoordinator.goToCreateTheme(first)
    }

    fun editName(name: String?) {
        val current = _atmosphere.value
        _atmosphere.value = current?.copy(
            name = name ?: ""
        )
    }

    fun editImage(uri: Uri) {
        launch {
            delay(1500)
            val current = _atmosphere.value
            _atmosphere.postValue(
                current?.copy(
                    image = uri.toString()
                )
            )
        }
    }

    fun heaterEnable(checked: Boolean) {
        val current = _atmosphere.value
        _atmosphere.value = current?.copy(
            heating = current.heating?.copy(enabled = checked)
        )
    }

    fun coolerEnable(checked: Boolean) {
        val current = _atmosphere.value
        _atmosphere.value = current?.copy(
            cooler = current.cooler?.copy(enabled = checked)
        )
    }

    fun blindsEnable(checked: Boolean) {
        val current = _atmosphere.value
        _atmosphere.value = current?.copy(
            blinds = current.blinds?.copy(enabled = checked)
        )
    }

    fun securityEnable(checked: Boolean) {
        val current = _atmosphere.value
        _atmosphere.value = current?.copy(
            security = current.security?.copy(enabled = checked)
        )
    }

    fun heaterDecrease() {
        val current = _atmosphere.value
        _atmosphere.value = current?.copy(
            heating = current.heating?.copy(
                temp = current.heating?.temp?.minus(1) ?: 0
            )
        )
    }

    fun heaterIncrease() {
        val current = _atmosphere.value
        _atmosphere.value = current?.copy(
            heating = current.heating?.copy(
                temp = current.heating?.temp?.plus(1) ?: 0
            )
        )
    }

    fun heaterStartTime(time: Time) {
        val current = _atmosphere.value
        _atmosphere.value = current?.copy(
            heating = current.heating?.copy(
                startHour = time
            )
        )
    }

    fun heaterEndTime(time: Time) {
        val current = _atmosphere.value
        _atmosphere.value = current?.copy(
            heating = current.heating?.copy(
                finishHour = time
            )
        )
    }

    fun coolerDecrease() {
        val current = _atmosphere.value
        _atmosphere.value = current?.copy(
            cooler = current.cooler?.copy(
                temp = current.cooler?.temp?.minus(1) ?: 0
            )
        )
    }

    fun coolerIncrease() {
        val current = _atmosphere.value
        _atmosphere.value = current?.copy(
            cooler = current.cooler?.copy(
                temp = current.cooler?.temp?.plus(1) ?: 0
            )
        )
    }

    fun coolerStartTime(time: Time) {
        val current = _atmosphere.value
        _atmosphere.value = current?.copy(
            cooler = current.cooler?.copy(
                startHour = time
            )
        )
    }

    fun coolerEndTime(time: Time) {
        val current = _atmosphere.value
        _atmosphere.value = current?.copy(
            cooler = current.cooler?.copy(
                finishHour = time
            )
        )
    }

    fun blindsStarTime(time: Time) {
        val current = _atmosphere.value
        _atmosphere.value = current?.copy(
            blinds = current.blinds?.copy(
                upHour = time
            )
        )
    }

    fun blindsEndTime(time: Time) {
        val current = _atmosphere.value
        _atmosphere.value = current?.copy(
            blinds = current.blinds?.copy(
                downHour = time
            )
        )
    }

    fun securityStartTime(time: Time) {
        val current = _atmosphere.value
        _atmosphere.value = current?.copy(
            security = current.security?.copy(
                startHour = time
            )
        )
    }

    fun selectBlind(blindSelected: Blind, isChecked: Boolean) {
        val current = _atmosphere.value
        val blinds = current?.blinds?.situations ?: EditionBlinds(blind = listOf(blindSelected))

        _atmosphere.value = current?.copy(
            blinds = current.blinds?.copy(
                situations = blinds.apply {
                    this.blind?.map { item ->
                        if (item is Blind) {
                            if (item.name == blindSelected.name) {
                                item.status = if (isChecked) Status.MOVING_UP else Status.STOP
                            }
                        }
                        item
                    }
                }
            )
        )
    }

    fun selectAllBlinds(isChecked: Boolean) {
        val current = _atmosphere.value
        val blinds = current?.blinds?.situations ?: EditionBlinds()

        _atmosphere.value = current?.copy(
            blinds = current.blinds?.copy(
                situations = blinds.apply {
                    all = if (isChecked) Status.MOVING_UP else Status.STOP
                }
            )
        )
    }

    fun toggleDay(day: Day) {
        val current = _atmosphere.value
        val hasDay = current?.days?.find { it == day }

        var days = current?.days?.toMutableList() ?: mutableListOf()
        hasDay?.let {
            days.remove(it)
        } ?: run {
            days.add(day)
        }

        _atmosphere.value = current?.copy(
            days = days
        )
    }

    private fun getCapabilities() {
        launch {
            getHouseCapabilities().fold(
                {
                    _capabilities.postValue(Result.Error(it))
                },
                { item ->
                    _capabilities.postValue(Result.Success(item.sortedBy { it.type }))
                }
            )
        }
    }

    private fun loadCurrentAtmosphere(currentAtmosphere: Atmosphere? = null, blinds: Blinds) {
        if (currentAtmosphere != null) {  // Modo edicion
            _atmosphere.postValue(currentAtmosphere.toAtmosphereEdition(blinds = currentAtmosphere.blinds?.situations ?: blinds))
        } else { // Modo crear atmosfera
            val resetBlinds = blinds.apply {
                all = Status.STOP
                blind = blind.map { it.apply { status = Status.STOP } }
            }

            _atmosphere.postValue(emptyAtmosphereEdition(resetBlinds))
        }
    }
}
