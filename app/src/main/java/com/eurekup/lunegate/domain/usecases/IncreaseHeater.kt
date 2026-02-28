package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.Heating
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.repository.HeatingRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left

class IncreaseHeater(
    private val heatingRepository: HeatingRepository,
    private val getHouseHeating: GetHouseHeating,
    private val getCurrentHouse: GetCurrentHouse
) : BaseUseCase<Heating, None>() {
    private val quantity: Int = 1

    override fun run(params: None?): Either<Failure, Heating> {
        return getCurrentHouseId { id ->
            getCurrentHeating { heating ->
                heatingRepository.updateHeating(id, heating.copy(temp = heating.temp + quantity))
            }
        }
    }

    private fun getCurrentHeating(onSuccess: (Heating) -> Either<Failure, Heating>) =
        getHouseHeating().fold(
            { Left(it) },
            { onSuccess(it) }
        )

    private fun getCurrentHouseId(onSuccess: (HouseID) -> Either<Failure, Heating>) =
        getCurrentHouse().fold(
            { Left(it) },
            { onSuccess(it) }
        )
}
