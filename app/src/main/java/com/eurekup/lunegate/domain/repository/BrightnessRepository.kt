package com.eurekup.lunegate.domain.repository

import com.eurekup.lunegate.domain.model.HouseID
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow

interface BrightnessRepository {
    fun getBrightnessStream(id: HouseID): Flow<Either<Failure, Double?>>
    fun setBrightness(id: HouseID, brightness: Double): Either<Failure, Double>
    fun getDynamicBrightnessStream(id: HouseID): Flow<Either<Failure, Boolean?>>
    fun turnOnDynamicBrightness(id: HouseID, on: Boolean): Either<Failure, Boolean>
}
