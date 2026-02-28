package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.Blinds
import com.eurekup.lunegate.domain.repository.BlindsRepository
import com.eurekup.lunegate.domain.usecases.base.BaseFlowUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetHouseBlindsStream(
    private val blindsRepository: BlindsRepository,
    private val getCurrentHouse: GetCurrentHouse
) : BaseFlowUseCase<Blinds?, None>() {

    override fun run(params: None?): Flow<Either<Failure, Blinds?>> {
        return when (val houseID = getCurrentHouse()) {
            is Either.Left -> flow { houseID }
            is Either.Right -> blindsRepository.getBlindsStream(houseID.r)
        }
    }
}
