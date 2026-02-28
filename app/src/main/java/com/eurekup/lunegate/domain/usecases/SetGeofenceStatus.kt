package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.repository.HouseRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right

class SetGeofenceStatus(
    private val houseRepository: HouseRepository
) : BaseUseCase<Boolean, SetGeofenceStatus.Params>() {

    override fun run(params: Params?): Either<Failure, Boolean> {
        return when (params) {
            is Params -> {
                houseRepository.saveGeofenceStatus(params.on)
                Right(true)
            }
            else -> {
                Left(DomainFailure.MissingParameter("on param"))
            }
        }
    }

    class Params private constructor(val on: Boolean) {
        companion object {
            fun forStatus(on: Boolean): Params {
                return Params(on)
            }
        }
    }
}
