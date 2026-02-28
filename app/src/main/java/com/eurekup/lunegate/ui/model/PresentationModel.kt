package com.eurekup.lunegate.ui.model

import android.icu.util.Calendar
import androidx.annotation.Size
import com.eurekup.lunegate.domain.model.AtmosphereID
import com.eurekup.lunegate.domain.model.Day
import com.eurekup.lunegate.domain.model.Status
import java.text.DecimalFormat

data class AtmosphereEdition(
    val id: AtmosphereID? = null,
    var image: String,
    var name: String,
    var active: Boolean,
    var blinds: AtmosphereEditionBlinds? = null,
    var days: List<Day>,
    var heating: AtmosphereEditionHeating? = null,
    var cooler: AtmosphereEditionCooler? = null,
    var security: AtmosphereEditionSecurity? = null
)

data class AtmosphereEditionBlinds(
    var enabled: Boolean,
    var downHour: Time?,
    var upHour: Time?,
    var situations: EditionBlinds
)

data class EditionBlinds(
    var all: Status? = null,
    var blind: List<Any>? = null
)

data class AtmosphereEditionHeating(
    var enabled: Boolean,
    var finishHour: Time?,
    var startHour: Time?,
    var temp: Long
)

data class AtmosphereEditionCooler(
    var enabled: Boolean,
    var finishHour: Time?,
    var startHour: Time?,
    var temp: Long
)

data class AtmosphereEditionSecurity(
    var enabled: Boolean,
    var startHour: Time?
)

class Time(
    @Size(min = 0, max = 23) var hour: Int,
    @Size(min = 0, max = 59) var minute: Int
) {
    companion object {
        const val DEFAULT_HOUR = 23
        const val DEFAULT_MINUTE = 59
    }
}

fun Time.print(): String = with(this) {
    val decimalFormat = DecimalFormat("00")
    "${decimalFormat.format(hour)}:${decimalFormat.format(minute)}"
}
