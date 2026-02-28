package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.Security
import com.eurekup.lunegate.domain.repository.SecurityRepository
import com.eurekup.lunegate.domain.usecases.base.BaseFlowUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetHouseSecurityStream(
    private val securityRepository: SecurityRepository,
    private val getCurrentHouse: GetCurrentHouse
) : BaseFlowUseCase<Security?, None>() {

    override fun run(params: None?): Flow<Either<Failure, Security?>> {
        return when (val houseID = getCurrentHouse()) {
            is Either.Left -> flow { houseID }
            is Either.Right -> securityRepository.getSecurityStream(houseID.r)
        }
    }
}
