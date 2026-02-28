package com.eurekup.lunegate.viewmodel.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.eurekup.lunegate.domain.model.Security
import com.eurekup.lunegate.domain.usecases.GetHouseSecurityStream
import com.eurekup.lunegate.domain.usecases.TurnOffSecurity
import com.eurekup.lunegate.domain.usecases.TurnOffWarning
import com.eurekup.lunegate.domain.usecases.TurnOnSecurity
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.AppCoordinator
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.DialogCoordinator
import com.rocket.android.core.viewmodel.BaseViewModel
import com.rocket.android.core.viewmodel.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect

class SecurityViewModel(
    dispatcher: CoroutineDispatcher,
    private val appCoordinator: AppCoordinator,
    private val dialogCoordinator: DialogCoordinator,
    private val getHouseSecurityStream: GetHouseSecurityStream,
    private val turnOnSecurity: TurnOnSecurity,
    private val turnOffSecurity: TurnOffSecurity,
    private val turnOffWarning: TurnOffWarning
) : BaseViewModel(dispatcher = dispatcher) {

    private var _security = MutableLiveData<Result<Security>>()
    val security: LiveData<Result<Security>>
        get() = _security

    fun onBack() = appCoordinator.goBack()

    fun loadSecurity() {
        launch {
            _security.postValue(Result.Loading())

            getHouseSecurityStream().collect { response ->
                response.fold(
                    {
                        dialogCoordinator.showError(it)
                        _security.postValue(Result.Error(it))
                    },
                    {
                        it?.let {
                            if (it.warning) {
                                dialogCoordinator.showSecurityAlert()
                            }
                            _security.postValue(Result.Success(it))
                        }
                    }
                )
            }
        }
    }

    fun enableSecurity() {
        launch {
            _security.postValue(Result.Loading())
            turnOnSecurity(TurnOnSecurity.Params.forStatus(true)).fold(
                {
                    dialogCoordinator.showError(it)
                    _security.postValue(Result.Error(it))
                },
                {
                    _security.postValue(Result.Success(it))
                }
            )
        }
    }

    fun disableSecurity(codeToTry: String) {
        launch {
            _security.postValue(Result.Loading())
            delay(1000)
            turnOffSecurity(TurnOffSecurity.Params.forCode(codeToTry)).fold(
                {
                    dialogCoordinator.showError(it)
                    _security.postValue(Result.Error(it))
                },
                {
                    dialogCoordinator.showSuccess()
                    _security.postValue(Result.Success(it))
                }
            )
        }
    }

    fun disableWarningSecurity(codeToTry: String) {
        launch {
            _security.postValue(Result.Loading())
            turnOffWarning(TurnOffWarning.Params.forCode(codeToTry)).fold(
                {
                    _security.postValue(Result.Error(it))
                },
                {
                    if (it.warning) {
                        dialogCoordinator.showSecurityAlert()
                    }
                    _security.postValue(Result.Success(it))
                }
            )
        }
    }
}
