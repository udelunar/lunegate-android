package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.Cooler
import com.eurekup.lunegate.domain.repository.CoolerRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either

class GetHouseCooler(
    private val coolerRepository: CoolerRepository,
    private val getCurrentHouse: GetCurrentHouse
) : BaseUseCase<Cooler, None>() {

    override fun run(params: None?): Either<Failure, Cooler> {
        return when (val houseID = getCurrentHouse()) {
            is Either.Left -> houseID
            is Either.Right -> coolerRepository.getCooler(houseID.r)
        }
    }
}
