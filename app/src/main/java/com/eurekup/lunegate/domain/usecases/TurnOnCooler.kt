package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.Cooler
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.repository.CoolerRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left

class TurnOnCooler(
    private val coolerRepository: CoolerRepository,
    private val getHouseCooler: GetHouseCooler,
    private val getCurrentHouse: GetCurrentHouse
) : BaseUseCase<Cooler, TurnOnCooler.Params>() {

    override fun run(params: Params?): Either<Failure, Cooler> {
        return when (params) {
            is Params -> {
                getCurrentHouseId { id ->
                    getCurrentCooler { cooler ->
                        coolerRepository.updateCooler(id, cooler.copy(active = params.on))
                    }
                }
            }
            else -> {
                Left(DomainFailure.MissingParameter("turn on status"))
            }
        }
    }

    private fun getCurrentCooler(onSuccess: (Cooler) -> Either<Failure, Cooler>) =
        getHouseCooler().fold(
            { Left(it) },
            { onSuccess(it) }
        )

    private fun getCurrentHouseId(onSuccess: (HouseID) -> Either<Failure, Cooler>) =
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
