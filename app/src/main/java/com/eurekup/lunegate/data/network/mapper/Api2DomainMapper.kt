package com.eurekup.lunegate.data.network.mapper

import com.eurekup.lunegate.data.network.model.ApiResponse
import com.eurekup.lunegate.domain.model.House

fun ApiResponse.ApiHouseList?.toHouseList(): List<House> = with(this) {
    return this?.houses?.map { it.toHouse() } ?: emptyList()
}

fun ApiResponse.ApiHouse.toHouse(): House = with(this) {
    return House(
        id = this.id ?: "",
        address = this.address ?: ""
    )
}
