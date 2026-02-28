package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.Cooler
import com.eurekup.lunegate.domain.repository.CoolerRepository
import com.eurekup.lunegate.domain.usecases.base.BaseFlowUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetHouseCoolerStream(
    private val coolerRepository: CoolerRepository,
    private val getCurrentHouse: GetCurrentHouse
) : BaseFlowUseCase<Cooler?, None>() {

    override fun run(params: None?): Flow<Either<Failure, Cooler?>> {
        return when (val houseID = getCurrentHouse()) {
            is Either.Left -> flow { houseID }
            is Either.Right -> coolerRepository.getCoolerStream(houseID.r)
        }
    }
}
