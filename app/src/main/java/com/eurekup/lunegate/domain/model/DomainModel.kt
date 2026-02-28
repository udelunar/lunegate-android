package com.eurekup.lunegate.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.io.Serializable
import java.util.Date

typealias UserID = String
typealias HouseID = String

data class UserSession(
    var uuid: UserID,
    var currentHouseId: HouseID? = null,
    var sessions: MutableMap<HouseID, Session> = mutableMapOf()
)

data class Session(
    var securityCode: String = "",
    var locationActive: Boolean = false
)

enum class DayTimeZone {
    MORNING,
    AFTERNOON,
    EVENING,
    NIGHT
}

class House(
    val id: HouseID,
    val address: String
)

class Locations(
    val atmospheres: List<Atmosphere>,
    val blinds: Blinds,
    val capabilities: List<Capability>,
    val location: Location,
    val security: Security,
    val thermostat: Thermostat
)

typealias AtmosphereID = String

@Parcelize
data class Atmosphere(
    val id: AtmosphereID? = null,
    var image: String,
    var name: String,
    var active: Boolean,
    var blinds: AtmosphereBlinds? = null,
    var heating: AtmosphereHeating? = null,
    var cooler: AtmosphereCooler? = null,
    var security: AtmosphereSecurity? = null,
    var days: List<Day>
) : Parcelable

@Parcelize
data class AtmosphereBlinds(
    var downHour: String,
    var upHour: String,
    var situations: Blinds
) : Parcelable

@Parcelize
data class AtmosphereHeating(
    var finishHour: String,
    var startHour: String,
    var temp: Long
) : Parcelable

@Parcelize
data class AtmosphereCooler(
    var finishHour: String,
    var startHour: String,
    var temp: Long
) : Parcelable

@Parcelize
data class AtmosphereSecurity(
    var startHour: String
) : Parcelable

data class AtmosphereCapability(
    var capability: String,
    var value: String
)

enum class Day constructor(val type: String) : Serializable {
    MONDAY("Monday"),
    TUESDAY("Tuesday"),
    WEDNESDAY("Wednesday"),
    THURSDAY("Thursday"),
    FRIDAY("Friday"),
    SATURDAY("Saturday"),
    SUNDAY("Sunday");

    companion object {
        fun convertStringToEnum(type: String?): Day {
            for (value in values()) {
                if (value.type.equals(type, true)) {
                    return value
                }
            }
            return MONDAY
        }
    }

    override fun toString(): String = type
}

enum class TypeAction constructor(val type: String) : Serializable {
    ADD("add"),
    EDIT("edit");

    companion object {
        fun convertStringToEnum(type: String?): TypeAction {
            for (value in values()) {
                if (value.type.equals(type, true)) {
                    return value
                }
            }
            return ADD
        }
    }

    override fun toString(): String = type
}

@Parcelize
data class Blinds(
    var all: Status,
    var blind: List<Blind>
) : Parcelable

@Parcelize
class Blind(
    var name: String,
    var situation: String,
    var status: Status
) : Parcelable

enum class Status constructor(val type: String) : Serializable {
    UP("up"),
    DOWN("down"),
    MOVING_UP("moving_up"),
    MOVING_DOWN("moving_down"),
    STOP("stop");

    companion object {
        fun convertStringToEnum(type: String?): Status {
            for (value in values()) {
                if (value.type.equals(type, true)) {
                    return value
                }
            }
            return STOP
        }
    }
}

enum class Capability constructor(val type: String) : Serializable {
    HEATING("heating"),
    COOLER("cooler"),
    BLIND("blind"),
    SECURE("secure"),
    NONE("none");

    companion object {
        fun convertStringToEnum(type: String?): Capability {
            for (value in values()) {
                if (value.type.equals(type, true)) {
                    return value
                }
            }
            return NONE
        }
    }
}

data class CapabilityItem(
    val capability: Capability,
    val active: Boolean? = null,
    val status: Status? = null
)

class Location(
    val city: String,
    val latitude: Double,
    val longitude: Double
)

data class Security(
    var active: Boolean,
    val code: String,
    val warning: Boolean
)

class Thermostat(
    var brightnessLCD: Double,
    var cooler: Cooler,
    var current: Current,
    var dynamicBrightness: Boolean,
    var heating: Heating
)

data class Cooler(
    var active: Boolean,
    var temp: Long
)

class Current(
    val humidity: Long,
    val temp: Long
)

data class Heating(
    var active: Boolean,
    var temp: Long
)

typealias ChannelID = String

data class ChatChannel(
    var name: ChannelID, // "$uuid_channel"
    var read: Boolean,
    var thread: List<ChatMessage>
)

data class ChatMessage(
    var content: String,
    var created: Date? = null,
    var senderId: String? = null,
    var senderName: String? = null
)

enum class VoiceActionType constructor(val type: String) : Serializable, VoiceActionItemElement {
    HEATING_ON("HEATING_ON"),
    HEATING_OFF("HEATING_OFF"),
    COOLER_ON("COOLER_ON"),
    COOLER_OFF("COOLER_OFF"),
    BLINDS_UP_ALL("BLINDS_UP_ALL"),
    BLINDS_DOWN_ALL("BLINDS_DOWN_ALL"),
    SECURITY_ON("SECURITY_ON"),
    SECURITY_OFF("SECURITY_OFF"),
    NONE("NONE");

    companion object {
        fun convertStringToEnum(type: String?): VoiceActionType {
            for (value in values()) {
                if (value.type.equals(type, true)) {
                    return value
                }
            }
            return NONE
        }
    }

    override fun toString(): String = type
}

interface VoiceActionItemElement

data class VoiceActionItem(
    val action: VoiceActionType,
    var status: VoiceRecognizeStatus
) : VoiceActionItemElement

enum class VoiceActionHeaderType { HEATING, COOLER, BLINDS, SECURITY }

data class VoiceActionHeaderItem(val title: VoiceActionHeaderType) : VoiceActionItemElement

enum class VoiceRecognizeStatus { READY_FOR_SPEECH, BEGINNING_SPEECH, END_SPEECH, FINALIZED }
