package com.eurekup.lunegate.domain.repository

import com.eurekup.lunegate.domain.model.Heating
import com.eurekup.lunegate.domain.model.HouseID
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow

interface HeatingRepository {
    fun getHeating(id: HouseID): Either<Failure, Heating>
    fun getHeatingStream(id: HouseID): Flow<Either<Failure, Heating?>>
    fun updateHeating(id: HouseID, heating: Heating): Either<Failure, Heating>
}
