package com.eurekup.lunegate.domain.repository

import com.eurekup.lunegate.domain.model.Cooler
import com.eurekup.lunegate.domain.model.HouseID
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow

interface CoolerRepository {
    fun getCooler(id: HouseID): Either<Failure, Cooler>
    fun getCoolerStream(id: HouseID): Flow<Either<Failure, Cooler?>>
    fun updateCooler(id: HouseID, cooler: Cooler): Either<Failure, Cooler>
}
