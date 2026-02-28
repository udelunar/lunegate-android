package com.eurekup.lunegate.data.datasource

import com.eurekup.lunegate.data.network.mapper.toApiRequestAtmosphere
import com.eurekup.lunegate.data.network.mapper.toHouseList
import com.eurekup.lunegate.data.network.model.ApiRequest
import com.eurekup.lunegate.data.network.model.ApiResponse
import com.eurekup.lunegate.data.network.service.ApiService
import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.domain.model.AtmosphereID
import com.eurekup.lunegate.domain.model.House
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.TypeAction
import com.eurekup.lunegate.domain.model.UserID
import com.rocket.android.core.data.network.datasource.BaseNetworkDatasource
import com.rocket.android.core.data.network.model.BaseNetworkApiResponse
import com.rocket.android.core.data.network.parser.MoshiJsonParser
import com.rocket.core.crashreporting.logger.CrashLogger
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either

class LunegateDatasource(
    private val apiService: ApiService,
    crashLogger: CrashLogger
) : BaseNetworkDatasource(crashLogger) {

    fun requestForInvitation(id: UserID, code: String): Either<Failure, String?> {
        val apiRequestInvitation = ApiRequest.ApiInvitation(uuid = id, code = code)
        return requestApi(
            call = { apiService.requestForInvitation(apiRequestInvitation) },
            parserSuccess = {
                it?.locationId ?: ""
            }
        )
    }

    fun listHouses(id: HouseID): Either<Failure, List<House>> {
        val apiRequestHouseList = ApiRequest.ApiHouseList(id)
        return requestApi(
            call = { apiService.houseList(apiRequestHouseList) },
            parserSuccess = { it.toHouseList() }
        )
    }

    fun updateSecurityCode(
        userId: UserID,
        houseId: HouseID,
        lastCode: String,
        newCode: String
    ): Either<Failure, Boolean> {
        val apiRequestUpdateCode = ApiRequest.ApiUpdateCode(
            uuid = userId,
            idHouse = houseId,
            lastCode = lastCode,
            newCode = newCode
        )
        return requestApi(
            call = { apiService.updateCode(apiRequestUpdateCode) },
            parserSuccess = { true }
        )
    }

    fun addAtmosphere(
        userId: UserID,
        houseId: HouseID,
        atmosphere: Atmosphere
    ): Either<Failure, AtmosphereID> {
        val apiRequestAtmosphere =
            atmosphere.toApiRequestAtmosphere(userId, houseId, TypeAction.ADD)
        return requestApi(
            call = { apiService.setAtmosphere(apiRequestAtmosphere) },
            parserSuccess = {
                it?.id ?: ""
            }
        )
    }

    fun editAtmosphere(
        userId: UserID,
        houseId: HouseID,
        atmosphere: Atmosphere
    ): Either<Failure, Boolean> {
        val apiRequestAtmosphere =
            atmosphere.toApiRequestAtmosphere(userId, houseId, TypeAction.EDIT)
        return requestApi(
            call = { apiService.setAtmosphere(apiRequestAtmosphere) },
            parserSuccess = { true }
        )
    }

    fun activateAtmosphere(
        userId: UserID,
        houseId: HouseID,
        atmosphereId: AtmosphereID,
        active: Boolean
    ): Either<Failure, Boolean> {
        val apiRequestAtmosphereStatus = ApiRequest.ApiAtmosphereStatus(
            uuid = userId,
            idHouse = houseId,
            idAtmosphere = atmosphereId,
            active = active
        )
        return requestApi(
            call = { apiService.activateAtmosphere(apiRequestAtmosphereStatus) },
            parserSuccess = { true }
        )
    }

    override fun parseErrorType(code: Int, message: Any?, body: String?): BaseNetworkApiResponse {
        return body?.let {
            if (it.isEmpty()) ApiResponse.ApiError(
                code = code,
                error = message.toString()
            )
            else MoshiJsonParser().fromJson(body, ApiResponse.ApiError::class.java)
        } ?: ApiResponse.ApiError(code = code, error = message.toString())
    }
}
