package com.eurekup.lunegate.domain.repository

import com.eurekup.lunegate.domain.model.Capability
import com.eurekup.lunegate.domain.model.Current
import com.eurekup.lunegate.domain.model.House
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.Location
import com.eurekup.lunegate.domain.model.Locations
import com.eurekup.lunegate.domain.model.Thermostat
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow

interface HouseRepository {
    fun listHouses(id: String): Either<Failure, List<House>>

    fun getHouse(id: HouseID): Either<Failure, Locations>

    fun getCapabilities(id: HouseID): Either<Failure, List<Capability>>

    fun getCapabilityItemsStream(id: HouseID): Flow<Either<Failure, List<Capability>?>>

    fun getLocation(id: HouseID): Either<Failure, Location?>

    fun getThermostat(id: HouseID): Either<Failure, Thermostat>

    fun getCurrentStatus(id: HouseID): Either<Failure, Current?>

    fun getCurrentStatusStream(id: HouseID): Flow<Either<Failure, Current?>>

    fun saveGeofenceStatus(status: Boolean): Either<Failure, Boolean>

    fun getGeofenceStatus(): Either<Failure, Boolean>
}
