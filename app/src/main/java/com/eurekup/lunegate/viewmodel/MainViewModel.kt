package com.eurekup.lunegate.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.eurekup.lunegate.domain.model.DayTimeZone
import com.eurekup.lunegate.domain.usecases.GetDaytimeZone
import com.rocket.android.core.viewmodel.BaseViewModel
import kotlinx.coroutines.CoroutineDispatcher

class MainViewModel(
    dispatcher: CoroutineDispatcher,
    private val getDaytimeZone: GetDaytimeZone
) : BaseViewModel(dispatcher = dispatcher) {
    val daytimeZone: LiveData<DayTimeZone>
        get() = _daytimeZone
    private val _daytimeZone = MutableLiveData<DayTimeZone>()

    init {
        loadDaytimeZone()
    }

    private fun loadDaytimeZone() {
        launch {
            getDaytimeZone().fold(
                {
                    // _daytimeZone.postValue(false)
                },
                {
                    _daytimeZone.postValue(it)
                }
            )
        }
    }
}
