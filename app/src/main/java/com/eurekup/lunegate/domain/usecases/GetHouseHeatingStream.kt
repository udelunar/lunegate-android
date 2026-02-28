package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.Heating
import com.eurekup.lunegate.domain.repository.HeatingRepository
import com.eurekup.lunegate.domain.usecases.base.BaseFlowUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetHouseHeatingStream(
    private val heatingRepository: HeatingRepository,
    private val getCurrentHouse: GetCurrentHouse
) : BaseFlowUseCase<Heating?, None>() {

    override fun run(params: None?): Flow<Either<Failure, Heating?>> {
        return when (val houseID = getCurrentHouse()) {
            is Either.Left -> flow { houseID }
            is Either.Right -> heatingRepository.getHeatingStream(houseID.r)
        }
    }
}
