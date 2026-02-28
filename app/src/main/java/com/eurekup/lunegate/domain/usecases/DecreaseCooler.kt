package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.Cooler
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.repository.CoolerRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left

class DecreaseCooler(
    private val coolerRepository: CoolerRepository,
    private val getHouseCooler: GetHouseCooler,
    private val getCurrentHouse: GetCurrentHouse
) : BaseUseCase<Cooler, None>() {
    private val quantity: Int = 1

    override fun run(params: None?): Either<Failure, Cooler> {
        return getCurrentHouseId { id ->
            getCurrentCooler { cooler ->
                coolerRepository.updateCooler(id, cooler.copy(temp = cooler.temp - quantity))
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
}
