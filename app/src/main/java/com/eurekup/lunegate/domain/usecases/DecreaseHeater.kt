package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.Heating
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.repository.HeatingRepository
import com.eurekup.lunegate.domain.usecases.base.BaseSuspendUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either

class DecreaseHeater(
    private val heatingRepository: HeatingRepository,
    private val getHouseHeating: GetHouseHeating,
    private val getCurrentHouse: GetCurrentHouse
) : BaseSuspendUseCase<Heating, None>() {
    private val quantity: Int = 1

    override suspend fun run(params: None?): Either<Failure, Heating> {
        return getCurrentHouseId { id ->
            getCurrentHeating { heating ->
                heatingRepository.updateHeating(id, heating.copy(temp = heating.temp - quantity))
            }
        }
    }

    private fun getCurrentHeating(onSuccess: (Heating) -> Either<Failure, Heating>) =
        getHouseHeating().fold(
            { Either.Left(it) },
            { onSuccess(it) }
        )

    private fun getCurrentHouseId(onSuccess: (HouseID) -> Either<Failure, Heating>) =
        getCurrentHouse().fold(
            { Either.Left(it) },
            { onSuccess(it) }
        )
}
