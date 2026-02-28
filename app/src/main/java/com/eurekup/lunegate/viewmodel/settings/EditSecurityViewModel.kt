package com.eurekup.lunegate.viewmodel.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.eurekup.lunegate.domain.usecases.ChangeSecurityCode
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.AppCoordinator
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.DialogCoordinator
import com.rocket.android.core.viewmodel.BaseViewModel
import com.rocket.android.core.viewmodel.Result
import kotlinx.coroutines.CoroutineDispatcher

class EditSecurityViewModel(
    dispatcher: CoroutineDispatcher,
    private val appCoordinator: AppCoordinator,
    private val dialogCoordinator: DialogCoordinator,
    private val changeSecurityCode: ChangeSecurityCode
) : BaseViewModel(dispatcher = dispatcher) {

    private var _security = MutableLiveData<Result<Boolean>>()
    val security: LiveData<Result<Boolean>>
        get() = _security

    fun onBack() = appCoordinator.goBack()

    fun editSecurityCode(oldCode: String, newCode: String) {
        launch {
            _security.postValue(Result.Loading())

            changeSecurityCode(
                ChangeSecurityCode.Params.forCode(
                    oldCode = oldCode,
                    newCode = newCode
                )
            ).fold(
                {
                    dialogCoordinator.showError(it)
                    _security.postValue(Result.Error(it))
                },
                {
                    dialogCoordinator.showSuccess {
                        appCoordinator.goBack()
                    }
                    _security.postValue(Result.Success(it))
                }
            )
        }
    }
}
