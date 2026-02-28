package com.eurekup.lunegate.data.repository

import com.eurekup.lunegate.data.datasource.FirebaseDatabaseDatasource
import com.eurekup.lunegate.data.datasource.FirebaseStorageDatasource
import com.eurekup.lunegate.data.datasource.LunegateDatasource
import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.domain.model.AtmosphereID
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.repository.ThemesRepository
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow

@ExperimentalCoroutinesApi
class ThemesDataRepository(
    private val lunegateDatasource: LunegateDatasource,
    private val firebaseStorageDatasource: FirebaseStorageDatasource,
    private val firebaseDatabaseDatasource: FirebaseDatabaseDatasource
) : ThemesRepository {

    override fun getAtmospheresStream(id: HouseID): Flow<Either<Failure, List<Atmosphere>>> {
        return firebaseDatabaseDatasource.getAtmospheresStream(id)
    }

    override fun addAtmosphere(
        userID: UserID,
        houseId: HouseID,
        atmosphere: Atmosphere
    ): Either<Failure, AtmosphereID> {
        return lunegateDatasource.addAtmosphere(userID, houseId, atmosphere)
    }

    override fun updateAtmosphere(
        userID: UserID,
        houseId: HouseID,
        atmosphere: Atmosphere
    ): Either<Failure, Boolean> {
        return lunegateDatasource.editAtmosphere(userID, houseId, atmosphere)
    }

    override fun uploadImage(
        userID: UserID,
        houseId: HouseID,
        atmosphere: Atmosphere
    ): Either<Failure, String> {
        return firebaseStorageDatasource.uploadImage(houseId, atmosphere.id, atmosphere.image)
    }

    override fun selectAtmosphere(
        userID: UserID,
        houseId: HouseID,
        atmosphereId: AtmosphereID,
        active: Boolean
    ): Either<Failure, Boolean> {
        return lunegateDatasource.activateAtmosphere(userID, houseId, atmosphereId, active)
    }
}
