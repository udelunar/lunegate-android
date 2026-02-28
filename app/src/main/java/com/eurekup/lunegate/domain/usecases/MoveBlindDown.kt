package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.Blind
import com.eurekup.lunegate.domain.model.Blinds
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.Status
import com.eurekup.lunegate.domain.repository.BlindsRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left

class MoveBlindDown(
    private val blindsRepository: BlindsRepository,
    private val getHouseBlinds: GetHouseBlinds,
    private val getCurrentHouse: GetCurrentHouse
) : BaseUseCase<Blinds, MoveBlindDown.Params>() {

    override fun run(params: Params?): Either<Failure, Blinds> {
        return when (params) {
            is Params -> {
                getCurrentHouseId { id ->
                    getCurrentHouseBlinds { blinds ->
                        blindsRepository.updateBlinds(
                            id,
                            blinds.copy(
                                blind = blinds.blind.map {
                                    if (it.name == params.blind.name) {
                                        it.status = Status.MOVING_DOWN
                                    }
                                    it
                                }
                            )
                        )
                    }
                }
            }
            else -> {
                Left(DomainFailure.MissingParameter("missing blind param"))
            }
        }
    }

    private fun getCurrentHouseBlinds(onSuccess: (Blinds) -> Either<Failure, Blinds>) =
        getHouseBlinds().fold(
            { Left(it) },
            { onSuccess(it) }
        )

    private fun getCurrentHouseId(onSuccess: (HouseID) -> Either<Failure, Blinds>) =
        getCurrentHouse().fold(
            { Left(it) },
            { onSuccess(it) }
        )

    class Params private constructor(val blind: Blind) {
        companion object {
            fun forBlind(blind: Blind): Params {
                return Params(blind)
            }
        }
    }
}
