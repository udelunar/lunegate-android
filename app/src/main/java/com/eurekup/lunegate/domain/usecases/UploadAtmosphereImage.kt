package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.data.error.DataFailure
import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.repository.ThemesRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left

class UploadAtmosphereImage(
    private val themesRepository: ThemesRepository,
    private val getCurrentHouse: GetCurrentHouse,
    private val getUuid: GetUuid
) : BaseUseCase<String, UploadAtmosphereImage.Params>() {

    override fun run(params: Params?): Either<Failure, String> {
        return when (params) {
            is Params -> {
                getUserId { uuid ->
                    getCurrentHouseId { houseId ->
                        params.atmosphere.id?.let {
                            themesRepository.uploadImage(uuid, houseId, params.atmosphere)
                        } ?: Left(DataFailure.UploadingImage("missing atmosphere id"))
                    }
                }
            }
            else -> {
                Left(DomainFailure.MissingParameter("missing atmosphere param"))
            }
        }
    }

    private fun getCurrentHouseId(onSuccess: (HouseID) -> Either<Failure, String>) =
        getCurrentHouse().fold(
            { Left(it) },
            { onSuccess(it) }
        )

    private fun getUserId(onSuccess: (UserID) -> Either<Failure, String>) =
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
