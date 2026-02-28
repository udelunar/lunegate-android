package com.eurekup.lunegate.viewmodel.invitation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import com.eurekup.lunegate.domain.usecases.ReadNfcCode
import com.eurekup.lunegate.domain.usecases.SendInvitationCode
import com.eurekup.lunegate.domain.validator.LengthValidator
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.AppCoordinator
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.DialogCoordinator
import com.rocket.android.core.viewmodel.BaseViewModel
import com.rocket.android.core.viewmodel.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay

class InvitationViewModel(
    dispatcher: CoroutineDispatcher,
    private val appCoordinator: AppCoordinator,
    private val dialogCoordinator: DialogCoordinator,
    private val sendInvitationCode: SendInvitationCode,
    private val readNfcCode: ReadNfcCode
) : BaseViewModel(dispatcher = dispatcher) {

    val checked: LiveData<Result<Boolean>>
        get() = _checked

    val codeReaded: LiveData<Result<String>>
        get() = _codeReaded

    val validation: LiveData<MutableMap<String, Boolean>>
        get() = _validation

    private val _checked = MutableLiveData<Result<Boolean>>()
    private val _codeReaded = MutableLiveData<Result<String>>()
    private val _validation = MediatorLiveData<MutableMap<String, Boolean>>()
    private val codeValidator = LengthValidator(min = 10, max = 10)

    init {
        initValidation()
    }

    fun onBack() = appCoordinator.goBack()

    fun launchNfcReader() {
        launch {
            _codeReaded.postValue(Result.Loading())
            readNfcCode().fold(
                {
                    delay(500)
                    dialogCoordinator.showError(it)
                    _codeReaded.postValue(Result.Error(it))
                },
                {
                    _codeReaded.postValue(Result.Success(it))
                    setCode(it)
                    sendCode()
                }
            )
        }
    }

    private fun initValidation() {
        launch(Dispatchers.Main) {
            _validation.value = mutableMapOf()

            _validation.removeSource(codeValidator.live)
            _validation.addSource(codeValidator.live) { value ->
                val map = _validation.value ?: mutableMapOf()
                val oldValue = map[ValidationFields.CODE]
                if (oldValue != value) {
                    map[ValidationFields.CODE] = value
                    _validation.value = map
                }
            }
        }
    }

    fun setCode(code: String) {
        codeValidator.data = code.trim()
    }

    fun sendCode() {
        launch {
            _checked.postValue(Result.Loading())

            codeValidator.data?.let { code ->
                sendInvitationCode(SendInvitationCode.Params.forCode(code)).fold(
                    {
                        _checked.postValue(Result.Error(it))
                        dialogCoordinator.showError(it)
                    },
                    {
                        _checked.postValue(Result.Success(it))
                        if (it) {
                            appCoordinator.goToStart()
                        } else {
                            dialogCoordinator.showError()
                        }
                    }
                )
            }
        }
    }

    object ValidationFields {
        const val CODE = "Code"
    }
}
