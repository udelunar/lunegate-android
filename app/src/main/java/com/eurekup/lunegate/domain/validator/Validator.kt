package com.eurekup.lunegate.domain.validator

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

abstract class Validator<T> {
    private val _live = MutableLiveData<Boolean>()
    val live: LiveData<Boolean>
        get() = _live

    var data: T? = null
        set(value) {
            field = value
            execute()
        }

    abstract fun validate(data: T?): Boolean

    private fun execute() {
        _live.postValue(validate(data))
    }
}
