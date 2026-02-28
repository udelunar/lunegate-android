package com.eurekup.lunegate.data.repository

import com.eurekup.lunegate.data.datasource.FirebaseDatabaseDatasource
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.repository.BrightnessRepository
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow

@ExperimentalCoroutinesApi
class BrightnessDataRepository(
    private val firebaseDatabaseDatasource: FirebaseDatabaseDatasource
) : BrightnessRepository {
    override fun getBrightnessStream(id: HouseID): Flow<Either<Failure, Double?>> {
        return firebaseDatabaseDatasource.getBrightnessStream(id)
    }

    override fun setBrightness(id: HouseID, brightness: Double): Either<Failure, Double> {
        return firebaseDatabaseDatasource.updateBrightness(id, brightness)
    }

    override fun getDynamicBrightnessStream(id: HouseID): Flow<Either<Failure, Boolean?>> {
        return firebaseDatabaseDatasource.getDynamicBrightnessStream(id)
    }

    override fun turnOnDynamicBrightness(id: HouseID, on: Boolean): Either<Failure, Boolean> {
        return firebaseDatabaseDatasource.updateDynamicBrightness(id, on)
    }
}
