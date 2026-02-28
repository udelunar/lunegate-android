package com.eurekup.lunegate.ui.mapper

import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.domain.model.AtmosphereBlinds
import com.eurekup.lunegate.domain.model.AtmosphereCooler
import com.eurekup.lunegate.domain.model.AtmosphereHeating
import com.eurekup.lunegate.domain.model.AtmosphereSecurity
import com.eurekup.lunegate.domain.model.Blind
import com.eurekup.lunegate.domain.model.Blinds
import com.eurekup.lunegate.domain.model.Status
import com.eurekup.lunegate.ui.model.AtmosphereEdition
import com.eurekup.lunegate.ui.model.AtmosphereEditionBlinds
import com.eurekup.lunegate.ui.model.AtmosphereEditionCooler
import com.eurekup.lunegate.ui.model.AtmosphereEditionHeating
import com.eurekup.lunegate.ui.model.AtmosphereEditionSecurity
import com.eurekup.lunegate.ui.model.EditionBlinds
import com.eurekup.lunegate.ui.model.print

fun AtmosphereEdition.toAtmosphere(): Atmosphere = with(this) {
    return Atmosphere(
        id = this.id,
        image = this.image,
        name = this.name,
        active = this.active,
        blinds = this.blinds.toAtmosphereBlinds(),
        heating = this.heating.toAtmosphereHeating(),
        cooler = this.cooler.toAtmosphereCooler(),
        security = this.security.toAtmosphereSecurity(),
        days = this.days
    )
}

fun AtmosphereEditionBlinds?.toAtmosphereBlinds(): AtmosphereBlinds? = with(this) {
    return this?.enabled?.let { enabled ->
        if (enabled) {
            AtmosphereBlinds(
                downHour = this.downHour?.print() ?: "",
                upHour = this.upHour?.print() ?: "",
                situations = this.situations.toBlinds()
            )
        } else null
    }
}

fun EditionBlinds.toBlinds(): Blinds = with(this) {
    return Blinds(
        all = this.all ?: Status.STOP,
        blind = this.blind?.filterIsInstance<Blind>() ?: emptyList()
    )
}

fun AtmosphereEditionHeating?.toAtmosphereHeating(): AtmosphereHeating? = with(this) {
    return this?.enabled?.let { enabled ->
        if (enabled) {
            AtmosphereHeating(
                startHour = this.startHour?.print() ?: "",
                finishHour = this.finishHour?.print() ?: "",
                temp = this.temp
            )
        } else null
    }
}

fun AtmosphereEditionCooler?.toAtmosphereCooler(): AtmosphereCooler? = with(this) {
    return this?.enabled?.let { enabled ->
        if (enabled) {
            AtmosphereCooler(
                startHour = this.startHour?.print() ?: "",
                finishHour = this.finishHour?.print() ?: "",
                temp = this.temp
            )
        } else null
    }
}

fun AtmosphereEditionSecurity?.toAtmosphereSecurity(): AtmosphereSecurity? = with(this) {
    return this?.enabled?.let { enabled ->
        if (enabled) {
            AtmosphereSecurity(
                startHour = this.startHour?.print() ?: ""
            )
        } else null
    }
}

fun emptyAtmosphereEdition(blinds: Blinds): AtmosphereEdition = AtmosphereEdition(
    image = "",
    name = "",
    active = false,
    blinds = AtmosphereEditionBlinds(
        enabled = false,
        downHour = null,
        upHour = null,
        situations = blinds.toEditionBlinds()
    ),
    heating = AtmosphereEditionHeating(
        enabled = false,
        finishHour = null,
        startHour = null,
        temp = 25
    ),
    cooler = AtmosphereEditionCooler(
        enabled = false,
        finishHour = null,
        startHour = null,
        temp = 20
    ),
    security = AtmosphereEditionSecurity(
        enabled = false,
        startHour = null
    ),
    days = emptyList()
)
