package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.House
import com.eurekup.lunegate.domain.repository.HouseRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either

class GetHousesForUser(
    private val houseRepository: HouseRepository,
    private val getUuid: GetUuid
) : BaseUseCase<List<House>, None>() {

    override fun run(params: None?): Either<Failure, List<House>> {
        return when (val userID = getUuid()) {
            is Either.Left -> userID
            is Either.Right -> houseRepository.listHouses(userID.r)
        }
    }
}
