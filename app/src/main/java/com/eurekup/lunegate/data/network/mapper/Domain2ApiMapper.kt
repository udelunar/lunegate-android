package com.eurekup.lunegate.data.network.mapper

import com.eurekup.lunegate.data.firebase.mapper.toApiFirebaseBlindStatus
import com.eurekup.lunegate.data.network.model.ApiRequest
import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.domain.model.AtmosphereBlinds
import com.eurekup.lunegate.domain.model.AtmosphereCooler
import com.eurekup.lunegate.domain.model.AtmosphereHeating
import com.eurekup.lunegate.domain.model.AtmosphereSecurity
import com.eurekup.lunegate.domain.model.Blind
import com.eurekup.lunegate.domain.model.Blinds
import com.eurekup.lunegate.domain.model.Day
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.TypeAction
import com.eurekup.lunegate.domain.model.UserID

fun Atmosphere.toApiRequestAtmosphere(
    uuid: UserID,
    idHouse: HouseID,
    typeAction: TypeAction
): ApiRequest.ApiAtmosphere =
    with(this) {
        return ApiRequest.ApiAtmosphere(
            uuid = uuid,
            idHouse = idHouse,
            id = this.id,
            name = this.name,
            typeAction = typeAction.type,
            active = this.active,
            days = this.days.toApiAtmosphereDays(),
            heating = this.heating?.toApiAtmosphereHeating(),
            cooler = this.cooler?.toApiAtmosphereCooler(),
            blinds = this.blinds?.toApiAtmosphereBlinds(),
            secure = this.security?.toApiAtmosphereSecure()
        )
    }

private fun List<Day>.toApiAtmosphereDays(): List<String> = with(this) {
    return this.map { it.type }
}

private fun AtmosphereHeating.toApiAtmosphereHeating(): ApiRequest.ApiAtmosphereHeating? =
    with(this) {
        return ApiRequest.ApiAtmosphereHeating(
            temp = this.temp,
            startHour = this.startHour,
            finishHour = this.finishHour
        )
    }

private fun AtmosphereCooler.toApiAtmosphereCooler(): ApiRequest.ApiAtmosphereCooler? =
    with(this) {
        return ApiRequest.ApiAtmosphereCooler(
            temp = this.temp,
            startHour = this.startHour,
            finishHour = this.finishHour
        )
    }

private fun AtmosphereBlinds.toApiAtmosphereBlinds(): ApiRequest.ApiAtmosphereBlinds? = with(this) {
    return ApiRequest.ApiAtmosphereBlinds(
        upHour = this.upHour,
        downHour = this.downHour,
        situations = this.situations.toApiAtmosphereBlinds()
    )
}

private fun Blinds.toApiAtmosphereBlinds(): ApiRequest.ApiAtmosphereBlindsSituation = with(this) {
    return ApiRequest.ApiAtmosphereBlindsSituation(
        all = this.all.toApiFirebaseBlindStatus(),
        blind = this.blind.map { it.toApiAtmosphereBlindsSituationBlind() }
    )
}

private fun Blind.toApiAtmosphereBlindsSituationBlind(): ApiRequest.ApiAtmosphereBlindsSituationBlind =
    with(this) {
        return ApiRequest.ApiAtmosphereBlindsSituationBlind(
            name = this.name,
            situation = this.situation,
            status = this.status.toApiFirebaseBlindStatus()
        )
    }

private fun AtmosphereSecurity.toApiAtmosphereSecure(): ApiRequest.ApiAtmosphereSecure =
    with(this) {
        return ApiRequest.ApiAtmosphereSecure(
            startHour = this.startHour
        )
    }
