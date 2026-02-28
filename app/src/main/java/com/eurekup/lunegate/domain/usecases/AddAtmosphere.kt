package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.data.error.DataFailure
import com.eurekup.lunegate.data.network.error.NetworkFailure
import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.repository.ThemesRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right

class AddAtmosphere(
    private val themesRepository: ThemesRepository,
    private val getCurrentHouse: GetCurrentHouse,
    private val getUuid: GetUuid,
    private val uploadAtmosphereImage: UploadAtmosphereImage
) : BaseUseCase<Boolean, AddAtmosphere.Params>() {

    override fun run(params: Params?): Either<Failure, Boolean> {
        return when (params) {
            is Params -> {
                getUserId { uuid ->
                    getCurrentHouseId { houseId ->
                        themesRepository.addAtmosphere(uuid, houseId, params.atmosphere).fold(
                            { Left(it) },
                            { atmosphereId ->
                                atmosphereAdded(params.atmosphere.copy(id = atmosphereId))
                            }
                        )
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

    private fun atmosphereAdded(atmosphere: Atmosphere): Either<Failure, Boolean> {
        return if (atmosphere.id.isNullOrEmpty())
            Left(NetworkFailure.FirebaseFailure("atmosphereId ${atmosphere.id}"))
        else {
            if (isImageValidToUpload(atmosphere.image))
                uploadImage(atmosphere)
            else
                Right(true)
        }
    }

    private fun uploadImage(atmosphere: Atmosphere): Either<Failure, Boolean> {
        return uploadAtmosphereImage(
            UploadAtmosphereImage.Params.forAtmosphere(atmosphere)
        ).fold(
            { Left(it) },
            { imageUrl ->
                if (isImageValidToUpdate(imageUrl)) {
                    Right(true)
                } else {
                    Left(DataFailure.UploadingImage("empty imageUrl"))
                }
            }
        )
    }

    private fun isImageValidToUpload(imageUrl: String): Boolean {
        return imageUrl.isNotEmpty() && imageUrl.startsWith("content:")
    }

    private fun isImageValidToUpdate(imageUrl: String): Boolean {
        return imageUrl.isNotEmpty() && imageUrl.startsWith("gs:")
    }

    class Params private constructor(val atmosphere: Atmosphere) {
        companion object {
            fun forAtmosphere(atmosphere: Atmosphere): Params {
                return Params(atmosphere)
            }
        }
    }
}
