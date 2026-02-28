@file:Suppress("LongParameterList", "TooManyFunctions")

package com.eurekup.lunegate.data.firebase.mapper

import com.eurekup.lunegate.data.datasource.FirebaseDatabaseDatasource.DatabaseRoutes.ATMOSPHERES_PATH
import com.eurekup.lunegate.data.datasource.FirebaseDatabaseDatasource.DatabaseRoutes.BLINDS_PATH
import com.eurekup.lunegate.data.datasource.FirebaseDatabaseDatasource.DatabaseRoutes.CAPABILITIES_PATH
import com.eurekup.lunegate.data.datasource.FirebaseDatabaseDatasource.DatabaseRoutes.LOCATION_PATH
import com.eurekup.lunegate.data.datasource.FirebaseDatabaseDatasource.DatabaseRoutes.SECURITY_PATH
import com.eurekup.lunegate.data.datasource.FirebaseDatabaseDatasource.DatabaseRoutes.THERMOSTAT_PATH
import com.eurekup.lunegate.data.firebase.model.FirebaseBlind
import com.eurekup.lunegate.data.firebase.model.FirebaseBlinds
import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.domain.model.AtmosphereBlinds
import com.eurekup.lunegate.domain.model.AtmosphereCooler
import com.eurekup.lunegate.domain.model.AtmosphereHeating
import com.eurekup.lunegate.domain.model.AtmosphereSecurity
import com.eurekup.lunegate.domain.model.Blind
import com.eurekup.lunegate.domain.model.Blinds
import com.eurekup.lunegate.domain.model.Capability
import com.eurekup.lunegate.domain.model.ChatMessage
import com.eurekup.lunegate.domain.model.Cooler
import com.eurekup.lunegate.domain.model.Current
import com.eurekup.lunegate.domain.model.Day
import com.eurekup.lunegate.domain.model.Heating
import com.eurekup.lunegate.domain.model.Location
import com.eurekup.lunegate.domain.model.Locations
import com.eurekup.lunegate.domain.model.Security
import com.eurekup.lunegate.domain.model.Status
import com.eurekup.lunegate.domain.model.Thermostat
import com.google.firebase.Timestamp
import com.google.firebase.database.DataSnapshot

fun FirebaseBlinds.toDomainBlinds(): Blinds {
    return Blinds(
        all = all.toDomainBlind(),
        blind = blind.map {
            Blind(
                name = it.name,
                situation = it.situation,
                status = it.status.toDomainBlind()
            )
        }
    )
}

fun String.toDomainBlind(): Status {
    return Status.convertStringToEnum(this)
}

fun DataSnapshot.parseLocations(path: String): Locations? {
    return if (key == path && value != null) {
        Locations(
            atmospheres = parseAtmospheres(ATMOSPHERES_PATH) ?: emptyAtmospheres(),
            blinds = parseBlinds(BLINDS_PATH) ?: emptyBlinds(),
            capabilities = parseCapabilities(CAPABILITIES_PATH) ?: emptyCapabilities(),
            location = parseLocation(LOCATION_PATH) ?: emptyLocation(),
            security = parseSecurity(SECURITY_PATH) ?: emptySecurity(),
            thermostat = parseThermostat(THERMOSTAT_PATH) ?: emptyThermostat()
        )
    } else null
}

fun DataSnapshot.parseAtmospheres(path: String): List<Atmosphere> {
    return if (key == path && value != null) {
        children.map {
            it.parseAtmosphere() ?: emptyAtmosphere()
        }
    } else emptyList()
}

fun DataSnapshot.parseAtmosphere(): Atmosphere? {
    return Atmosphere(
        id = child("id").value as String?,
        image = child("image").value as String? ?: "",
        name = child("name").value as String? ?: "",
        active = child("active").value as Boolean? ?: false,
        blinds = parseAtmosphereBlinds("blinds"),
        heating = parseAtmosphereHeating("heating"),
        cooler = parseAtmosphereCooler("cooler"),
        security = parseAtmosphereSecurity("secure"),
        days = parseAtmosphereDays("days") ?: emptyAtmosphereDays()
    )
}

fun DataSnapshot.parseAtmosphereBlinds(path: String): AtmosphereBlinds? {
    return child(path).run {
        value?.let {
            AtmosphereBlinds(
                downHour = child("downHour").value as String? ?: "",
                upHour = child("upHour").value as String? ?: "",
                situations = parseAtmosphereBlindSituations("situations") ?: emptyBlinds()
            )
        }
    }
}

fun DataSnapshot.parseAtmosphereBlindSituations(path: String): Blinds? {
    return child(path).run {
        parseBlinds(path)
    }
}

fun DataSnapshot.parseAtmosphereDays(path: String): List<Day>? {
    return child(path).run {
        children.map {
            (it.value as String).toDay()
        }
    }
}

fun String?.toDay(): Day = Day.convertStringToEnum(this)

fun DataSnapshot.parseAtmosphereHeating(path: String): AtmosphereHeating? {
    return child(path).run {
        value?.let {
            AtmosphereHeating(
                finishHour = child("finishHour").value as String? ?: "",
                startHour = child("startHour").value as String? ?: "",
                temp = child("temp").value as Long? ?: 0
            )
        }
    }
}

fun DataSnapshot.parseAtmosphereCooler(path: String): AtmosphereCooler? {
    return child(path).run {
        value?.let {
            AtmosphereCooler(
                finishHour = child("finishHour").value as String? ?: "",
                startHour = child("startHour").value as String? ?: "",
                temp = child("temp").value as Long? ?: 0
            )
        }
    }
}

fun DataSnapshot.parseAtmosphereSecurity(path: String): AtmosphereSecurity? {
    return child(path).run {
        value?.let {
            AtmosphereSecurity(
                startHour = child("startHour").value as String? ?: ""
            )
        }
    }
}

fun DataSnapshot.parseBlinds(path: String): Blinds? {
    return if (key == path && value != null) {
        Blinds(
            all = parseStatus("all"),
            blind = parseBlindList("blind") ?: emptyBlindList()
        )
    } else null
}

fun DataSnapshot.parseBlindList(path: String): List<Blind>? {
    return child(path).children.map {
        it.parseBlind()
    }
}

fun DataSnapshot.parseBlind(): Blind {
    return Blind(
        name = child("name").value as String,
        situation = child("situation").value as String,
        status = parseStatus("status")
    )
}

fun DataSnapshot.parseStatus(path: String): Status {
    val status = child(path).value as String ?: ""
    return status.toStatus()
}

fun String?.toStatus(): Status = Status.convertStringToEnum(this)

fun DataSnapshot.parseCapabilities(path: String): List<Capability>? {
    return if (key == path && value != null) {
        children.map {
            (it.value as String).toCapability()
        }
    } else null
}

fun String.toCapability(): Capability = Capability.convertStringToEnum(this)

fun DataSnapshot.parseLocation(path: String): Location? {
    return if (key == path && value != null) {
        Location(
            city = child("city").value as String,
            latitude = child("latitude").value as Double,
            longitude = child("longitude").value as Double

        )
    } else null
}

fun DataSnapshot.parseSecurity(path: String): Security? {
    return if (key == path && value != null) {
        Security(
            active = child("active").value as Boolean,
            code = child("code").value as String,
            warning = child("warning").value as Boolean
        )
    } else null
}

fun DataSnapshot.parseThermostat(path: String): Thermostat? {
    return if (key == path && value != null) {
        Thermostat(
            brightnessLCD = child("brightnessLCD").value as Double,
            cooler = parseCooler("cooler") ?: emptyCooler(),
            current = parseCurrent("current") ?: emptyCurrent(),
            dynamicBrightness = child("dynamicBrightness").value as Boolean,
            heating = parseHeating("heating") ?: emptyHeating()
        )
    } else null
}

fun DataSnapshot.parseCooler(path: String): Cooler? {
    return if (key == path && value != null) {
        Cooler(
            active = child("active").value as Boolean,
            temp = child("temp").value as Long
        )
    } else null
}

fun DataSnapshot.parseBrightness(): Double {
    return parseDouble(value)
}

fun DataSnapshot.parseDynamicBrightness(): Boolean {
    return parseBoolean(value)
}

fun DataSnapshot.parseCurrent(path: String): Current? {
    return if (key == path && value != null) {
        Current(
            humidity = child("humadity").value as Long,
            temp = child("temp").value as Long
        )
    } else null
}

fun DataSnapshot.parseHeating(path: String): Heating? {
    return if (key == path && value != null) {
        Heating(
            active = child("active").value as Boolean,
            temp = child("temp").value as Long
        )
    } else null
}

private fun emptyAtmospheres(): List<Atmosphere> = emptyList()
private fun emptyBlinds(): Blinds = Blinds(all = Status.STOP, blind = emptyBlindList())
private fun emptyCapabilities(): List<Capability> = emptyList()
private fun emptyAtmosphere() =
    Atmosphere(
        id = "",
        image = "",
        name = "",
        active = false,
        blinds = null,
        heating = null,
        cooler = null,
        security = null,
        days = emptyList()
    )

private fun emptyLocation(): Location = Location(city = "", latitude = 0.0, longitude = 0.0)
private fun emptySecurity(): Security = Security(active = false, code = "", warning = false)
private fun emptyThermostat(): Thermostat = Thermostat(
    brightnessLCD = 0.0,
    cooler = emptyCooler(),
    current = emptyCurrent(),
    dynamicBrightness = false,
    heating = emptyHeating()
)

private fun emptyAtmosphereBlinds(): AtmosphereBlinds =
    AtmosphereBlinds(downHour = "", upHour = "", situations = emptyBlinds())

private fun emptyAtmosphereHeating(): AtmosphereHeating =
    AtmosphereHeating(finishHour = "", startHour = "", temp = 0)

private fun emptyAtmosphereCooler(): AtmosphereCooler =
    AtmosphereCooler(finishHour = "", startHour = "", temp = 0)

private fun emptyAtmosphereSecurity(): AtmosphereSecurity =
    AtmosphereSecurity(startHour = "")

private fun emptyAtmosphereDays(): List<Day> = emptyList()

private fun emptyBlindList(): List<Blind> = emptyList()

private fun emptyCooler(): Cooler = Cooler(active = false, temp = 0)
private fun emptyCurrent(): Current = Current(humidity = 0, temp = 0)
private fun emptyHeating(): Heating = Heating(active = false, temp = 0)

private fun parseDouble(value: Any?): Double = when (value) {
    is Int -> value.toDouble()
    is Long -> value.toDouble()
    is Double -> value
    else -> 0.0
}

private fun parseBoolean(value: Any?): Boolean = when (value) {
    is Boolean -> value
    is String -> {
        when (value) {
            "true" -> true
            "false" -> false
            else -> false
        }
    }
    else -> false
}

fun DataSnapshot.parseMessages(path: String): List<ChatMessage>? {
    return if (key == path && value != null) {
        children.mapNotNull {
            it.parseMessage()
        }
    } else null
}

fun DataSnapshot.parseMessage(): ChatMessage? {
    return ChatMessage(
        content = child("text").value as String,
        created = (child("date").value as Timestamp).toDate(),
        senderId = child("senderId").value as String,
        senderName = child("senderName").value as String
    )
}

/*
private inline fun <reified T : Any> DataSnapshot.getChild(node: String): Option<T> {
    return when (T::class) {
        String::class -> Try { child(node).value as T }.getOrDefault { "" as T }.toOption()
        Boolean::class -> Try { child(node).value as T }.getOrDefault { false as T }.toOption()
        Long::class -> Try { child(node).value as T }.getOrDefault { 0L as T }.toOption()
        Double::class -> Try { child(node).value as T }.getOrDefault { 0.0 as T }.toOption()
        Timestamp::class -> Try { child(node).value as T }.getOrDefault { Timestamp.now() as T }
            .toOption()
        else -> None
    }
}
*/
