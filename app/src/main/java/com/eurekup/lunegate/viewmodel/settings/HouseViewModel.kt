package com.eurekup.lunegate.viewmodel.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.House
import com.eurekup.lunegate.domain.usecases.ChangeCurrentHouse
import com.eurekup.lunegate.domain.usecases.GetHousesForUser
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.AppCoordinator
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.DialogCoordinator
import com.rocket.android.core.viewmodel.BaseViewModel
import com.rocket.android.core.viewmodel.Result
import kotlinx.coroutines.CoroutineDispatcher

class HouseViewModel(
    dispatcher: CoroutineDispatcher,
    private val appCoordinator: AppCoordinator,
    private val dialogCoordinator: DialogCoordinator,
    private val getHousesForUser: GetHousesForUser,
    private val changeCurrentHouse: ChangeCurrentHouse
) : BaseViewModel(dispatcher = dispatcher) {

    private var _houses = MutableLiveData<Result<List<House>>>()
    val houses: LiveData<Result<List<House>>>
        get() = _houses

    init {
        getHouses()
    }

    private fun getHouses() {
        launch {
            _houses.postValue(Result.Loading())

            getHousesForUser().fold(
                {
                    dialogCoordinator.showError(it)
                    _houses.postValue(Result.Error(it))
                },
                { list ->
                    if (list.isEmpty()) {
                        _houses.postValue(Result.Error(DomainFailure.NoMoreHouses))
                    } else {
                        _houses.postValue(Result.Success(list))
                    }
                }
            )
        }
    }

    fun onBack() = appCoordinator.goBack()

    fun changeToHouse(house: House) {
        launch {
            changeCurrentHouse(ChangeCurrentHouse.Params.forHouse(house.id)).fold(
                { dialogCoordinator.showError(it) },
                {
                    appCoordinator.goToHome()
                }
            )
        }
    }
}
