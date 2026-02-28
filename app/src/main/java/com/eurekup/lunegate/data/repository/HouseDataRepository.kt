package com.eurekup.lunegate.data.repository

import com.eurekup.lunegate.data.datasource.FirebaseDatabaseDatasource
import com.eurekup.lunegate.data.datasource.LunegateDatasource
import com.eurekup.lunegate.data.datasource.PreferencesDatasource
import com.eurekup.lunegate.domain.model.Capability
import com.eurekup.lunegate.domain.model.Current
import com.eurekup.lunegate.domain.model.House
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.Location
import com.eurekup.lunegate.domain.model.Locations
import com.eurekup.lunegate.domain.model.Thermostat
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.repository.HouseRepository
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Right
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow

@ExperimentalCoroutinesApi
class HouseDataRepository(
    private val lunegateDatasource: LunegateDatasource,
    private val firebaseDatabaseDatasource: FirebaseDatabaseDatasource,
    private val preferencesDatasource: PreferencesDatasource
) : HouseRepository {

    override fun listHouses(id: UserID): Either<Failure, List<House>> {
        return lunegateDatasource.listHouses(id)
    }

    override fun getHouse(id: HouseID): Either<Failure, Locations> {
        return firebaseDatabaseDatasource.getLocations(id)
    }

    override fun getCapabilities(id: HouseID): Either<Failure, List<Capability>> {
        return firebaseDatabaseDatasource.getCapabilities(id)
    }

    override fun getCapabilityItemsStream(id: HouseID): Flow<Either<Failure, List<Capability>?>> {
        return firebaseDatabaseDatasource.getCapabilityItemsStream(id)
    }

    override fun getLocation(id: HouseID): Either<Failure, Location?> {
        return firebaseDatabaseDatasource.getHouseLocation(id)
    }

    override fun getThermostat(id: HouseID): Either<Failure, Thermostat> {
        return firebaseDatabaseDatasource.getThermostat(id)
    }

    override fun getCurrentStatus(id: HouseID): Either<Failure, Current?> {
        return firebaseDatabaseDatasource.getCurrentStatus(id)
    }

    override fun getCurrentStatusStream(id: HouseID): Flow<Either<Failure, Current?>> {
        return firebaseDatabaseDatasource.getCurrentStatusStream(id)
    }

    override fun saveGeofenceStatus(status: Boolean): Either<Failure, Boolean> {
        preferencesDatasource.setGeofenceStatus(status)
        return Right(true)
    }

    override fun getGeofenceStatus(): Either<Failure, Boolean> {
        return Right(preferencesDatasource.getGeofenceStatus())
    }
}
