package com.eurekup.lunegate.ui.mapper

import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.domain.model.AtmosphereBlinds
import com.eurekup.lunegate.domain.model.AtmosphereCooler
import com.eurekup.lunegate.domain.model.AtmosphereHeating
import com.eurekup.lunegate.domain.model.AtmosphereSecurity
import com.eurekup.lunegate.domain.model.Blinds
import com.eurekup.lunegate.domain.model.VoiceActionItem
import com.eurekup.lunegate.domain.model.VoiceActionItemElement
import com.eurekup.lunegate.domain.model.VoiceActionType
import com.eurekup.lunegate.domain.model.VoiceRecognizeStatus
import com.eurekup.lunegate.ui.model.AtmosphereEdition
import com.eurekup.lunegate.ui.model.AtmosphereEditionBlinds
import com.eurekup.lunegate.ui.model.AtmosphereEditionCooler
import com.eurekup.lunegate.ui.model.AtmosphereEditionHeating
import com.eurekup.lunegate.ui.model.AtmosphereEditionSecurity
import com.eurekup.lunegate.ui.model.EditionBlinds
import com.eurekup.lunegate.ui.model.Time

fun Atmosphere.toAtmosphereEdition(blinds: Blinds): AtmosphereEdition = with(this) {
    blinds.all = this.blinds?.situations?.all!!
    return AtmosphereEdition(
        id = this.id,
        image = this.image,
        name = this.name,
        active = this.active,
        blinds = this.blinds.toAtmosphereEditionBlinds(blinds),
        heating = this.heating.toAtmosphereEditionHeating(),
        cooler = this.cooler.toAtmosphereEditionCooler(),
        security = this.security.toAtmosphereEditionSecurity(),
        days = this.days
    )
}

fun AtmosphereBlinds?.toAtmosphereEditionBlinds(blinds: Blinds): AtmosphereEditionBlinds? =
    with(this) {
        return AtmosphereEditionBlinds(
            enabled = this != null,
            upHour = parseTime(this?.upHour),
            downHour = parseTime(this?.downHour),
            situations = blinds.toEditionBlinds()
        )
    }

fun Blinds.toEditionBlinds(): EditionBlinds = with(this) {
    return EditionBlinds(
        all = this.all,
        blind = (this.blind as List<Any>).toMutableList().apply { add(0, all) }
    )
}

fun AtmosphereHeating?.toAtmosphereEditionHeating(): AtmosphereEditionHeating? = with(this) {
    return AtmosphereEditionHeating(
        enabled = this != null,
        startHour = parseTime(this?.startHour),
        finishHour = parseTime(this?.finishHour),
        temp = this?.temp ?: 0
    )
}

fun AtmosphereCooler?.toAtmosphereEditionCooler(): AtmosphereEditionCooler? = with(this) {
    return AtmosphereEditionCooler(
        enabled = this != null,
        startHour = parseTime(this?.startHour),
        finishHour = parseTime(this?.finishHour),
        temp = this?.temp ?: 0
    )
}

fun AtmosphereSecurity?.toAtmosphereEditionSecurity(): AtmosphereEditionSecurity? = with(this) {
    return AtmosphereEditionSecurity(
        enabled = this != null,
        startHour = parseTime(this?.startHour)
    )
}

fun parseTime(time: String?): Time? {
    return time?.let {
        try {
            val pair = it.split(":").run {
                Pair(get(0).toInt(), get(1).toInt())
            }
            Time(pair.first, pair.second)
        } catch (_: Exception) {
            null
        }
    }
}

fun List<VoiceActionItemElement>.toVoiceActionItems(): List<VoiceActionItemElement> = map {
    when (it) {
        is VoiceActionType -> {
            VoiceActionItem(action = it, status = VoiceRecognizeStatus.FINALIZED)
        }
        else -> it
    }
}
