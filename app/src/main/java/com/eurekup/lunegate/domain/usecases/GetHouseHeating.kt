package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.Heating
import com.eurekup.lunegate.domain.repository.HeatingRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either

class GetHouseHeating(
    private val heatingRepository: HeatingRepository,
    private val getCurrentHouse: GetCurrentHouse
) : BaseUseCase<Heating, None>() {

    override fun run(params: None?): Either<Failure, Heating> {
        return when (val houseID = getCurrentHouse()) {
            is Either.Left -> houseID
            is Either.Right -> heatingRepository.getHeating(houseID.r)
        }
    }
}
