package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.data.geofencing.GeofencingWrapper
import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.Location
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right

class SetGeofence(
    private val geofencingWrapper: GeofencingWrapper,
    private val setGeofenceStatus: SetGeofenceStatus,
    private val getHouseLocation: GetHouseLocation
) : BaseUseCase<Boolean, SetGeofence.Params>() {

    override fun run(params: Params?): Either<Failure, Boolean> {
        return when (params) {
            is Params -> {
                getCurrentHouseLocation(
                    {
                        geofencingWrapper.stop()
                        Left(it)
                    },
                    {
                        setGeofenceStatus(SetGeofenceStatus.Params.forStatus(params.on))
                        if (params.on) {
                            geofencingWrapper.start(it)
                        } else {
                            geofencingWrapper.stop()
                        }
                        Right(true)
                    }
                )
            }
            else -> {
                Left(DomainFailure.MissingParameter("on param"))
            }
        }
    }

    private fun getCurrentHouseLocation(
        onError: (Failure) -> Either<Failure, Boolean>,
        onSuccess: (Location) -> Either<Failure, Boolean>
    ): Either<Failure, Boolean> =
        getHouseLocation().fold(
            { onError(it) },
            {
                it?.let { location ->
                    onSuccess(location)
                } ?: run {
                    Right(false)
                }
            }
        )

    class Params private constructor(val on: Boolean) {
        companion object {
            fun forStatus(on: Boolean): Params {
                return Params(on)
            }
        }
    }
}
