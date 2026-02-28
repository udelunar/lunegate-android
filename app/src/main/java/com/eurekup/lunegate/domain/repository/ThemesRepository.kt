package com.eurekup.lunegate.domain.repository

import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.domain.model.AtmosphereID
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.UserID
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow

interface ThemesRepository {
    fun getAtmospheresStream(id: HouseID): Flow<Either<Failure, List<Atmosphere>?>>

    fun addAtmosphere(
        userID: UserID,
        houseId: HouseID,
        atmosphere: Atmosphere
    ): Either<Failure, AtmosphereID>

    fun updateAtmosphere(
        userID: UserID,
        houseId: HouseID,
        atmosphere: Atmosphere
    ): Either<Failure, Boolean>

    fun uploadImage(
        userID: UserID,
        houseId: HouseID,
        atmosphere: Atmosphere
    ): Either<Failure, String>

    fun selectAtmosphere(
        userID: UserID,
        houseId: HouseID,
        atmosphereId: AtmosphereID,
        active: Boolean
    ): Either<Failure, Boolean>
}
