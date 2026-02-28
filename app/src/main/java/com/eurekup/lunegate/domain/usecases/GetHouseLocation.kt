package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.Location
import com.eurekup.lunegate.domain.repository.HouseRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either

class GetHouseLocation(
    private val houseRepository: HouseRepository,
    private val getCurrentHouse: GetCurrentHouse
) : BaseUseCase<Location?, None>() {

    override fun run(params: None?): Either<Failure, Location?> {
        return when (val houseID = getCurrentHouse()) {
            is Either.Left -> houseID
            is Either.Right -> houseRepository.getLocation(houseID.r)
        }
    }
}
