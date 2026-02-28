package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.repository.BrightnessRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left

class TurnOnDynamicBrightness(
    private val brightnessRepository: BrightnessRepository,
    private val getCurrentHouse: GetCurrentHouse
) : BaseUseCase<Boolean, TurnOnDynamicBrightness.Params>() {

    override fun run(params: Params?): Either<Failure, Boolean> {
        return when (params) {
            is Params -> {
                getCurrentHouseId { id ->
                    brightnessRepository.turnOnDynamicBrightness(id, params.on)
                }
            }
            else -> {
                Left(DomainFailure.MissingParameter("turn on status"))
            }
        }
    }

    private fun getCurrentHouseId(onSuccess: (HouseID) -> Either<Failure, Boolean>) =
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
