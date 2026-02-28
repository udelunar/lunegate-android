package com.eurekup.lunegate.viewmodel.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import com.eurekup.lunegate.domain.model.CapabilityItem
import com.eurekup.lunegate.domain.model.Current
import com.eurekup.lunegate.domain.model.Location
import com.eurekup.lunegate.domain.usecases.GetCurrentStatusStream
import com.eurekup.lunegate.domain.usecases.GetHouseCapabilityItems
import com.eurekup.lunegate.domain.usecases.GetHouseLocation
import com.rocket.android.core.viewmodel.BaseViewModel
import com.rocket.android.core.viewmodel.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.collect

class HomeViewModel(
    dispatcher: CoroutineDispatcher,
    private val getHouseLocation: GetHouseLocation,
    private val getHouseCapabilityItems: GetHouseCapabilityItems,
    private val getCurrentStatusStream: GetCurrentStatusStream
) : BaseViewModel(dispatcher = dispatcher) {

    private var _houseLocation = MutableLiveData<Result<Location?>>()
    val houseLocation: LiveData<Result<Location?>>
        get() = _houseLocation

    private var _currentStatus = MediatorLiveData<Result<Current>>()
    val currentStatus: LiveData<Result<Current>>
        get() = _currentStatus

    private var _capabilities = MutableLiveData<Result<List<CapabilityItem>>>()
    val capabilities: LiveData<Result<List<CapabilityItem>>>
        get() = _capabilities

    init {
        getLocation()
        getHouseStatus()
        getCapabilityItems()
    }

    private fun getLocation() {
        launch {
            getHouseLocation().fold(
                { _houseLocation.postValue(Result.Error(it)) },
                { _houseLocation.postValue(Result.Success(it)) }
            )
        }
    }

    private fun getHouseStatus() {
        launch {
            getCurrentStatusStream().collect { response ->
                response.fold(
                    { _currentStatus.postValue(Result.Error(it)) },
                    { it?.let { _currentStatus.postValue(Result.Success(it)) } }
                )
            }
        }
    }

    private fun getCapabilityItems() {
        launch {
            getHouseCapabilityItems().collect { response ->
                response.fold(
                    { _capabilities.postValue(Result.Error(it)) },
                    { items ->
                        items?.let { list ->
                            _capabilities.postValue(Result.Success(list.sortedBy { it.capability }))
                        }
                    }
                )
            }
        }
    }
}
