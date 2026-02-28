package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.Security
import com.eurekup.lunegate.domain.repository.SecurityRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either

class GetHouseSecurity(
    private val securityRepository: SecurityRepository,
    private val getCurrentHouse: GetCurrentHouse
) : BaseUseCase<Security?, None>() {

    override fun run(params: None?): Either<Failure, Security?> {
        return when (val houseID = getCurrentHouse()) {
            is Either.Left -> houseID
            is Either.Right -> securityRepository.getSecurity(houseID.r)
        }
    }
}
