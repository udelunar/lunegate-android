package com.eurekup.lunegate.data.network.model

import com.google.gson.annotations.SerializedName
import com.rocket.android.core.data.network.model.BaseNetworkApiResponse
import com.squareup.moshi.Json
import java.util.Locale

class ApiRequest {
    class ApiInvitation(
        @Json(name = "uuid") val uuid: String,
        @Json(name = "invitationCode") val code: String?
    )

    class ApiHouseList(
        @Json(name = "uuid") val uuid: String
    )

    class ApiUpdateCode(
        @Json(name = "uuid") val uuid: String,
        @Json(name = "idHouse") val idHouse: String,
        @Json(name = "lastCode") val lastCode: String,
        @Json(name = "newCode") val newCode: String
    )

    @Suppress("LongParameterList")
    class ApiAtmosphere(
        @Json(name = "uuid") val uuid: String,
        @Json(name = "idHouse") val idHouse: String,
        @Json(name = "id") val id: String? = null,
        @Json(name = "name") val name: String,
        @Json(name = "typeAction") val typeAction: String,
        @Json(name = "active") val active: Boolean,
        @Json(name = "days") val days: List<String>,
        @Json(name = "heating") val heating: ApiAtmosphereHeating? = null,
        @Json(name = "cooler") val cooler: ApiAtmosphereCooler? = null,
        @Json(name = "blinds") val blinds: ApiAtmosphereBlinds? = null,
        @Json(name = "secure") val secure: ApiAtmosphereSecure? = null
    )

    class ApiAtmosphereHeating(
        @Json(name = "temp") val temp: Long,
        @Json(name = "startHour") val startHour: String,
        @Json(name = "finishHour") val finishHour: String
    )

    class ApiAtmosphereCooler(
        @Json(name = "temp") val temp: Long,
        @Json(name = "startHour") val startHour: String,
        @Json(name = "finishHour") val finishHour: String
    )

    class ApiAtmosphereBlinds(
        @Json(name = "upHour") val upHour: String,
        @Json(name = "downHour") val downHour: String,
        @Json(name = "situations") val situations: ApiAtmosphereBlindsSituation
    )

    class ApiAtmosphereBlindsSituation(
        @Json(name = "all") val all: String,
        @Json(name = "blind") val blind: List<ApiAtmosphereBlindsSituationBlind>
    )

    class ApiAtmosphereBlindsSituationBlind(
        @Json(name = "name") val name: String,
        @Json(name = "situation") val situation: String,
        @Json(name = "status") val status: String
    )

    class ApiAtmosphereSecure(
        @Json(name = "startHour") val startHour: String
    )

    class ApiAtmosphereStatus(
        @Json(name = "uuid") val uuid: String,
        @Json(name = "idHouse") val idHouse: String,
        @Json(name = "id") val idAtmosphere: String,
        @Json(name = "active") val active: Boolean
    )
}

class ApiResponse {
    data class ApiError(
        @Json(name = "error") val error: String?,
        @Json(name = "code") val code: Int?
    ) : BaseNetworkApiResponse() {
        override fun isSuccess(): Boolean = false
        override fun errorCode(): String? = code.toString()
        override fun errorData(): Any? = error
    }

    data class ApiInvitation(
        @Json(name = "idHouse") val locationId: String?
    ) : BaseNetworkApiResponse() {
        override fun isSuccess(): Boolean = locationId.isNullOrEmpty().not()
    }

    data class ApiHouseList(
        @Json(name = "data") val houses: List<ApiHouse>?
    ) : BaseNetworkApiResponse() {
        override fun isSuccess(): Boolean = true
    }

    data class ApiHouse(
        @Json(name = "idHouse") val id: String?,
        @Json(name = "address") val address: String?
    ) : BaseNetworkApiResponse() {
        override fun isSuccess(): Boolean = id.isNullOrEmpty().not()
    }

    data class ApiUpdateCode(
        @Json(name = "status") val status: String?
    ) : BaseNetworkApiResponse() {
        override fun isSuccess(): Boolean = status?.lowercase(Locale.getDefault()) == OK
    }

    data class ApiAtmosphereStatus(
        @Json(name = "status") val status: String?,
        @Json(name = "idAtmosphere") val id: String?
    ) : BaseNetworkApiResponse() {
        override fun isSuccess(): Boolean = status?.lowercase(Locale.getDefault()) == OK
    }

    companion object {
        const val OK = "ok"
    }
}
