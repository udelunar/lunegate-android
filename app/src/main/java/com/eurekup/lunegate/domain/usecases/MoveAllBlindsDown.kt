package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.Blinds
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.Status
import com.eurekup.lunegate.domain.repository.BlindsRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left

class MoveAllBlindsDown(
    private val blindsRepository: BlindsRepository,
    private val getHouseBlinds: GetHouseBlinds,
    private val getCurrentHouse: GetCurrentHouse
) : BaseUseCase<Blinds, None>() {

    override fun run(params: None?): Either<Failure, Blinds> {
        return getCurrentHouseId { id ->
            getCurrentHouseBlinds { blinds ->
                blindsRepository.updateBlinds(
                    id,
                    blinds.copy(
                        all = Status.MOVING_DOWN,
                        blind = blinds.blind.map { it.apply { status = Status.MOVING_DOWN } }
                    )
                )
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
}
