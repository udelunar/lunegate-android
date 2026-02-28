package com.eurekup.lunegate.domain.repository

import com.eurekup.lunegate.domain.model.Blinds
import com.eurekup.lunegate.domain.model.HouseID
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow

interface BlindsRepository {
    fun getBlinds(id: HouseID): Either<Failure, Blinds>
    fun getBlindsStream(id: HouseID): Flow<Either<Failure, Blinds?>>
    fun updateBlinds(id: HouseID, blinds: Blinds): Either<Failure, Blinds>
}
