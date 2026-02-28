package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.repository.BrightnessRepository
import com.eurekup.lunegate.domain.usecases.base.BaseFlowUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetDynamicBrightnessStream(
    private val brightnessRepository: BrightnessRepository,
    private val getCurrentHouse: GetCurrentHouse
) : BaseFlowUseCase<Boolean?, None>() {

    override fun run(params: None?): Flow<Either<Failure, Boolean?>> {
        return when (val houseID = getCurrentHouse()) {
            is Either.Left -> flow { houseID }
            is Either.Right -> brightnessRepository.getDynamicBrightnessStream(houseID.r)
        }
    }
}
