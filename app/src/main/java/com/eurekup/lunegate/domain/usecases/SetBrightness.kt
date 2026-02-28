package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.repository.BrightnessRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left

class SetBrightness(
    private val brightnessRepository: BrightnessRepository,
    private val getCurrentHouse: GetCurrentHouse
) : BaseUseCase<Double, SetBrightness.Params>() {

    override fun run(params: Params?): Either<Failure, Double> {
        return when (params) {
            is Params -> {
                getCurrentHouseId { id ->
                    brightnessRepository.setBrightness(id, params.progress)
                }
            }
            else -> {
                Left(DomainFailure.MissingParameter("turn on status"))
            }
        }
    }

    private fun getCurrentHouseId(onSuccess: (HouseID) -> Either<Failure, Double>) =
        getCurrentHouse().fold(
            { Left(it) },
            { onSuccess(it) }
        )

    class Params private constructor(val progress: Double) {
        companion object {
            fun forProgress(progress: Double): Params {
                return Params(progress)
            }
        }
    }
}
