package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.AtmosphereID
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.repository.ThemesRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left

class ActivateAtmosphere(
    private val themesRepository: ThemesRepository,
    private val getCurrentHouse: GetCurrentHouse,
    private val getUuid: GetUuid
) : BaseUseCase<Boolean, ActivateAtmosphere.Params>() {

    override fun run(params: Params?): Either<Failure, Boolean> {
        return when (params) {
            is Params -> {
                getUserId { uuid ->
                    getCurrentHouseId { houseId ->
                        themesRepository.selectAtmosphere(
                            uuid,
                            houseId,
                            params.atmosphereId,
                            params.active
                        )
                    }
                }
            }
            else -> {
                Left(DomainFailure.MissingParameter("missing atmosphere param Important"))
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

    class Params private constructor(val atmosphereId: AtmosphereID, val active: Boolean) {
        companion object {
            fun forAtmosphere(atmosphereId: AtmosphereID, active: Boolean): Params {
                return Params(atmosphereId, active)
            }
        }
    }
}
