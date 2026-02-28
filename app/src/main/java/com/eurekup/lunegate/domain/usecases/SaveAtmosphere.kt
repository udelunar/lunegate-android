package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left

class SaveAtmosphere(
    private val getCurrentHouse: GetCurrentHouse,
    private val getUuid: GetUuid,
    private val addAtmosphere: AddAtmosphere,
    private val updateAtmosphere: UpdateAtmosphere
) : BaseUseCase<Boolean, SaveAtmosphere.Params>() {

    override fun run(params: Params?): Either<Failure, Boolean> {
        return when (params) {
            is Params -> {
                getUserId { uuid ->
                    getCurrentHouseId { houseId ->
                        params.atmosphere.id?.let {
                            updateAtmosphere(UpdateAtmosphere.Params.forAtmosphere(params.atmosphere))
                        } ?: addAtmosphere(AddAtmosphere.Params.forAtmosphere(params.atmosphere))
                    }
                }
            }
            else -> {
                Left(DomainFailure.MissingParameter("missing atmosphere param"))
            }
        }
    }

    private fun getCurrentHouseId(onSuccess: (HouseID) -> Either<Failure, Boolean>) =
        getCurrentHouse().fold(
            { Left(it) },
            { onSuccess(it) }
        )

    private fun getUserId(onSuccess: (UserID) -> Either<Failure, Boolean>) =
        getUuid().fold(
            { Left(it) },
            { onSuccess(it) }
        )

    class Params private constructor(val atmosphere: Atmosphere) {
        companion object {
            fun forAtmosphere(atmosphere: Atmosphere): Params {
                return Params(atmosphere)
            }
        }
    }
}
