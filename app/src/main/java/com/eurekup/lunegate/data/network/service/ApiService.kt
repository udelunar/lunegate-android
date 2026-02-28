package com.eurekup.lunegate.data.network.service

import com.eurekup.lunegate.data.network.model.ApiRequest
import com.eurekup.lunegate.data.network.model.ApiResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST(REQUEST_INVITATION)
    fun requestForInvitation(@Body data: ApiRequest.ApiInvitation): Call<ApiResponse.ApiInvitation>

    @POST(HOUSE_LIST)
    fun houseList(@Body data: ApiRequest.ApiHouseList): Call<ApiResponse.ApiHouseList>

    @POST(UPDATE_CODE)
    fun updateCode(@Body data: ApiRequest.ApiUpdateCode): Call<ApiResponse.ApiUpdateCode>

    @POST(EDIT_ATMOSPHERE)
    fun setAtmosphere(@Body data: ApiRequest.ApiAtmosphere): Call<ApiResponse.ApiAtmosphereStatus>

    @POST(ACTIVATE_ATMOSPHERE)
    fun activateAtmosphere(@Body data: ApiRequest.ApiAtmosphereStatus): Call<ApiResponse.ApiAtmosphereStatus>

    companion object {
        const val REQUEST_INVITATION = "/invitation"
        const val HOUSE_LIST = "/HouseList"
        const val UPDATE_CODE = "/updateCode"
        const val EDIT_ATMOSPHERE = "/atmospheres"
        const val ACTIVATE_ATMOSPHERE = "/activateAtmosphere"
    }
}
