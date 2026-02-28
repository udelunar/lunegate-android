package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.Heating
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.repository.HeatingRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left

class TurnOnHeater(
    private val heatingRepository: HeatingRepository,
    private val getHouseHeating: GetHouseHeating,
    private val getCurrentHouse: GetCurrentHouse
) : BaseUseCase<Heating, TurnOnHeater.Params>() {

    override fun run(params: Params?): Either<Failure, Heating> {
        return when (params) {
            is Params -> {
                getCurrentHouseId { id ->
                    getCurrentHeating { heating ->
                        heatingRepository.updateHeating(id, heating.copy(active = params.on))
                    }
                }
            }
            else -> {
                Left(DomainFailure.MissingParameter("turn on status"))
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

    class Params private constructor(val on: Boolean) {
        companion object {
            fun forStatus(on: Boolean): Params {
                return Params(on)
            }
        }
    }
}
