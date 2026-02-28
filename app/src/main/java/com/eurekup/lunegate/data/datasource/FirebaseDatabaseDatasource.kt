package com.eurekup.lunegate.data.datasource

import com.eurekup.lunegate.data.firebase.FirebaseDatabaseNetworkDatasource
import com.eurekup.lunegate.data.firebase.mapper.parseAtmospheres
import com.eurekup.lunegate.data.firebase.mapper.parseBlinds
import com.eurekup.lunegate.data.firebase.mapper.parseBrightness
import com.eurekup.lunegate.data.firebase.mapper.parseCapabilities
import com.eurekup.lunegate.data.firebase.mapper.parseCooler
import com.eurekup.lunegate.data.firebase.mapper.parseCurrent
import com.eurekup.lunegate.data.firebase.mapper.parseDynamicBrightness
import com.eurekup.lunegate.data.firebase.mapper.parseHeating
import com.eurekup.lunegate.data.firebase.mapper.parseLocation
import com.eurekup.lunegate.data.firebase.mapper.parseLocations
import com.eurekup.lunegate.data.firebase.mapper.parseSecurity
import com.eurekup.lunegate.data.firebase.mapper.parseThermostat
import com.eurekup.lunegate.data.firebase.mapper.toApiFirebaseBlinds
import com.eurekup.lunegate.data.firebase.mapper.toDomainBlinds
import com.eurekup.lunegate.data.network.error.NetworkFailure
import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.domain.model.Blinds
import com.eurekup.lunegate.domain.model.Capability
import com.eurekup.lunegate.domain.model.Cooler
import com.eurekup.lunegate.domain.model.Current
import com.eurekup.lunegate.domain.model.Heating
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.Location
import com.eurekup.lunegate.domain.model.Locations
import com.eurekup.lunegate.domain.model.Security
import com.eurekup.lunegate.domain.model.Thermostat
import com.eurekup.lunegate.ui.mapper.toEditionBlinds
import com.rocket.core.crashreporting.logger.CrashLogger
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

@Suppress("TooManyFunctions")
@ExperimentalCoroutinesApi
class FirebaseDatabaseDatasource(
    crashLogger: CrashLogger
) : FirebaseDatabaseNetworkDatasource(crashLogger) {

    private val houseStream = MutableStateFlow<Either<Failure, Location?>>(Right(null))
    private val atmospheresStream =
        MutableStateFlow<Either<Failure, List<Atmosphere>>>(Right(emptyList()))
    private val blindsStream = MutableStateFlow<Either<Failure, Blinds?>>(Right(null))
    private val capabilitiesStream =
        MutableStateFlow<Either<Failure, List<Capability>?>>(Right(null))
    private val securityStream = MutableStateFlow<Either<Failure, Security?>>(Right(null))
    private val heatingStream = MutableStateFlow<Either<Failure, Heating?>>(Right(null))
    private val coolerStream = MutableStateFlow<Either<Failure, Cooler?>>(Right(null))
    private val brightnessStream = MutableStateFlow<Either<Failure, Double?>>(Right(null))
    private val dynamicBrightnessStream = MutableStateFlow<Either<Failure, Boolean?>>(Right(null))
    private val currentStatusStream = MutableStateFlow<Either<Failure, Current?>>(Right(null))

    fun getLocations(id: HouseID): Either<Failure, Locations> {
        val path = "/$LOCATIONS_PATH/$id"
        return requestOneShotData(path) { dataSnapshot ->
            dataSnapshot.parseLocations(LOCATIONS_PATH)?.let {
                Right(it)
            } ?: Left(NetworkFailure.FirebaseParserError(path))
        }
    }

    fun getAtmospheresStream(id: HouseID): Flow<Either<Failure, List<Atmosphere>>> {
        val path = "/$LOCATIONS_PATH/$id/$ATMOSPHERES_PATH"
        requestForDatabaseReference(
            path,
            onCancelled = {
                atmospheresStream.value = Left(NetworkFailure.FirebaseEventCancelled(it.message))
            },
            onDataChange = { dataSnapshot ->
                val parsed = Right(dataSnapshot.parseAtmospheres(ATMOSPHERES_PATH))
                atmospheresStream.value = parsed
            }
        )
        return atmospheresStream
    }

    fun getBlinds(id: HouseID): Either<Failure, Blinds> {
        val path = "/$LOCATIONS_PATH/$id/$BLINDS_PATH"
        return requestChannelData(path) { dataSnapshot ->
            dataSnapshot.parseBlinds(BLINDS_PATH)?.let {
                Right(it)
            } ?: Left(NetworkFailure.FirebaseParserError(path))
        }
    }

    fun getBlindsStream(id: HouseID): Flow<Either<Failure, Blinds?>> {
        val path = "/$LOCATIONS_PATH/$id/$BLINDS_PATH"
        requestForDatabaseReference(
            path,
            onCancelled = {
                blindsStream.value = Left(NetworkFailure.FirebaseEventCancelled(it.message))
            },
            onDataChange = { dataSnapshot ->
                val parsed = dataSnapshot.parseBlinds(BLINDS_PATH)?.let {
                    Right(it)
                } ?: Left(NetworkFailure.FirebaseParserError(path))
                blindsStream.value = parsed
            }
        )
        return blindsStream
    }

    fun getCapabilities(id: HouseID): Either<Failure, List<Capability>> {
        val path = "/$LOCATIONS_PATH/$id/$CAPABILITIES_PATH"
        return requestChannelData(path) { dataSnapshot ->
            dataSnapshot.parseCapabilities(CAPABILITIES_PATH)?.let {
                Right(it)
            } ?: Left(NetworkFailure.FirebaseParserError(path))
        }
    }

    fun getCapabilityItemsStream(id: HouseID): Flow<Either<Failure, List<Capability>?>> {
        val path = "/$LOCATIONS_PATH/$id/$CAPABILITIES_PATH"
        requestForDatabaseReference(
            path,
            onCancelled = {
                capabilitiesStream.value = Left(NetworkFailure.FirebaseEventCancelled(it.message))
            },
            onDataChange = { dataSnapshot ->
                val parsed = dataSnapshot.parseCapabilities(CAPABILITIES_PATH)?.let {
                    Right(it)
                } ?: Left(NetworkFailure.FirebaseParserError(path))
                capabilitiesStream.value = parsed
            }
        )
        return capabilitiesStream
    }

    fun getHouseLocation(id: HouseID): Either<Failure, Location?> {
        val path = "/$LOCATIONS_PATH/$id/$LOCATION_PATH"
        return requestOneShotData(path) { dataSnapshot ->
            Right(dataSnapshot.parseLocation(LOCATION_PATH))
        }
    }

    fun getSecurity(id: HouseID): Either<Failure, Security?> {
        val path = "/$LOCATIONS_PATH/$id/$SECURITY_PATH"
        return requestChannelData(path) { dataSnapshot ->
            Right(dataSnapshot.parseSecurity(SECURITY_PATH))
        }
    }

    fun getSecurityStream(id: HouseID): Flow<Either<Failure, Security?>> {
        val path = "/$LOCATIONS_PATH/$id/$SECURITY_PATH"
        requestForDatabaseReference(
            path,
            onCancelled = {
                securityStream.value = Left(NetworkFailure.FirebaseEventCancelled(it.message))
            },
            onDataChange = { dataSnapshot ->
                val parsed = Right(dataSnapshot.parseSecurity(SECURITY_PATH))
                securityStream.value = parsed
            }
        )
        return securityStream
    }

    fun getThermostat(id: HouseID): Either<Failure, Thermostat> {
        val path = "/$LOCATIONS_PATH/$id/$THERMOSTAT_PATH"
        return requestChannelData(path) { dataSnapshot ->
            dataSnapshot.parseThermostat(THERMOSTAT_PATH)?.let {
                Right(it)
            } ?: Left(NetworkFailure.FirebaseParserError(path))
        }
    }

    fun getHeating(id: HouseID): Either<Failure, Heating> {
        val path = "/$LOCATIONS_PATH/$id/$THERMOSTAT_PATH/$HEATING_PATH"
        return requestChannelData(path) { dataSnapshot ->
            dataSnapshot.parseHeating(HEATING_PATH)?.let {
                Right(it)
            } ?: Left(NetworkFailure.FirebaseParserError(path))
        }
    }

    fun getHeatingStream(id: HouseID): Flow<Either<Failure, Heating?>> {
        val path = "/$LOCATIONS_PATH/$id/$THERMOSTAT_PATH/$HEATING_PATH"
        requestForDatabaseReference(
            path,
            onCancelled = {
                heatingStream.value = Left(NetworkFailure.FirebaseEventCancelled(it.message))
            },
            onDataChange = { dataSnapshot ->
                val parsed = dataSnapshot.parseHeating(HEATING_PATH)?.let {
                    Right(it)
                } ?: Left(NetworkFailure.FirebaseParserError(path))

                heatingStream.value = parsed
            }
        )
        return heatingStream
    }

    fun getCooler(id: HouseID): Either<Failure, Cooler> {
        val path = "/$LOCATIONS_PATH/$id/$THERMOSTAT_PATH/$COOLER_PATH"
        return requestChannelData(path) { dataSnapshot ->
            dataSnapshot.parseCooler(COOLER_PATH)?.let {
                Right(it)
            } ?: Left(NetworkFailure.FirebaseParserError(path))
        }
    }

    fun getCoolerStream(id: HouseID): Flow<Either<Failure, Cooler?>> {
        val path = "/$LOCATIONS_PATH/$id/$THERMOSTAT_PATH/$COOLER_PATH"
        requestForDatabaseReference(
            path,
            onCancelled = {
                coolerStream.value = Left(NetworkFailure.FirebaseEventCancelled(it.message))
            },
            onDataChange = { dataSnapshot ->
                val parsed = dataSnapshot.parseCooler(COOLER_PATH)?.let {
                    Right(it)
                } ?: Left(NetworkFailure.FirebaseParserError(path))

                coolerStream.value = parsed
            }
        )
        return coolerStream
    }

    fun getBrightnessStream(id: HouseID): Flow<Either<Failure, Double?>> {
        val path = "/$LOCATIONS_PATH/$id/$THERMOSTAT_PATH/$BRIGHTNESS_PATH"
        requestForDatabaseReference(
            path,
            onCancelled = {
                brightnessStream.value = Left(NetworkFailure.FirebaseEventCancelled(it.message))
            },
            onDataChange = { dataSnapshot ->
                val parsed = Right(dataSnapshot.parseBrightness())
                brightnessStream.value = parsed
            }
        )
        return brightnessStream
    }

    fun getDynamicBrightnessStream(id: HouseID): Flow<Either<Failure, Boolean?>> {
        val path = "/$LOCATIONS_PATH/$id/$THERMOSTAT_PATH/$DYNAMIC_BRIGHTNESS_PATH"
        requestForDatabaseReference(
            path,
            onCancelled = {
                dynamicBrightnessStream.value = Left(NetworkFailure.FirebaseEventCancelled(it.message))
            },
            onDataChange = { dataSnapshot ->
                val parsed = Right(dataSnapshot.parseDynamicBrightness())
                dynamicBrightnessStream.value = parsed
            }
        )
        return dynamicBrightnessStream
    }

    fun getCurrentStatus(id: HouseID): Either<Failure, Current?> {
        val path = "/$LOCATIONS_PATH/$id/$THERMOSTAT_PATH/$CURRENT_PATH"
        return requestChannelData(path) { dataSnapshot ->
            dataSnapshot.parseCurrent(CURRENT_PATH)?.let {
                Right(it)
            } ?: Left(NetworkFailure.FirebaseParserError(path))
        }
    }

    fun getCurrentStatusStream(id: HouseID): Flow<Either<Failure, Current?>> {
        val path = "/$LOCATIONS_PATH/$id/$THERMOSTAT_PATH/$CURRENT_PATH"
        requestForDatabaseReference(
            path,
            onCancelled = {
                currentStatusStream.value = Left(NetworkFailure.FirebaseEventCancelled(it.message))
            },
            onDataChange = { dataSnapshot ->
                val parsed = dataSnapshot.parseCurrent(CURRENT_PATH)?.let {
                    Right(it)
                } ?: Left(NetworkFailure.FirebaseParserError(path))

                currentStatusStream.value = parsed
            }
        )
        return currentStatusStream
    }

    fun updateSecurity(id: HouseID, security: Security): Either<Failure, Security> {
        val path = "/$LOCATIONS_PATH/$id/$SECURITY_PATH"
        return setData(
            path = path,
            value = security
        ) { response ->
            Right(response)
        }
    }

    fun updateHeating(id: HouseID, heating: Heating): Either<Failure, Heating> {
        val path = "/$LOCATIONS_PATH/$id/$THERMOSTAT_PATH/$HEATING_PATH"
        return setData(
            path = path,
            value = heating
        ) { response ->
            Right(response)
        }
    }

    fun updateCooler(id: HouseID, cooler: Cooler): Either<Failure, Cooler> {
        val path = "/$LOCATIONS_PATH/$id/$THERMOSTAT_PATH/$COOLER_PATH"
        return setData(
            path = path,
            value = cooler
        ) { response ->
            Right(response)
        }
    }

    fun updateBlinds(id: HouseID, blinds: Blinds): Either<Failure, Blinds> {
        val path = "/$LOCATIONS_PATH/$id/$BLINDS_PATH"
        val value = setData(
            path = path,
            value = blinds.toApiFirebaseBlinds()
        ) { response ->
            Right(response)
        }
        return value.map { it.toDomainBlinds() }
    }

    fun updateBrightness(id: HouseID, brightness: Double): Either<Failure, Double> {
        val path = "/$LOCATIONS_PATH/$id/$THERMOSTAT_PATH/$BRIGHTNESS_PATH"
        return setData(
            path = path,
            value = brightness
        ) { response ->
            Right(response)
        }
    }

    fun updateDynamicBrightness(id: HouseID, enabled: Boolean): Either<Failure, Boolean> {
        val path = "/$LOCATIONS_PATH/$id/$THERMOSTAT_PATH/$DYNAMIC_BRIGHTNESS_PATH"
        return setData(
            path = path,
            value = enabled
        ) { response ->
            Right(response)
        }
    }

    companion object DatabaseRoutes {
        const val LOCATIONS_PATH = "locations"
        const val ATMOSPHERES_PATH = "atmospheres"
        const val BLINDS_PATH = "blinds"
        const val CAPABILITIES_PATH = "capabilities"
        const val LOCATION_PATH = "location"
        const val SECURITY_PATH = "security"
        const val THERMOSTAT_PATH = "thermostat"
        const val HEATING_PATH = "heating"
        const val COOLER_PATH = "cooler"
        const val BRIGHTNESS_PATH = "brightnessLCD"
        const val DYNAMIC_BRIGHTNESS_PATH = "dynamicBrightness"
        const val CURRENT_PATH = "current"
    }
}
