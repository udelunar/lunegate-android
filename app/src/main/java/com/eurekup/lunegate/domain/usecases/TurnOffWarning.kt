package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.Security
import com.eurekup.lunegate.domain.repository.SecurityRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left

class TurnOffWarning(
    private val securityRepository: SecurityRepository,
    private val getHouseSecurity: GetHouseSecurity,
    private val getCurrentHouse: GetCurrentHouse
) : BaseUseCase<Security, TurnOffWarning.Params>() {

    override fun run(params: Params?): Either<Failure, Security> {
        return when (params) {
            is Params -> {
                getCurrentHouseId { id ->
                    getCurrentSecurity {
                        it?.let { security ->
                            if (security.code == params.code) {
                                securityRepository.updateSecurity(
                                    id,
                                    security.copy(warning = false)
                                )
                            } else {
                                Left(DomainFailure.IncorrectSecurityCode)
                            }
                        } ?: run {
                            Left(DomainFailure.IncorrectSecurityCode)
                        }
                    }
                }
            }
            else -> {
                Left(DomainFailure.MissingParameter("turn off code"))
            }
        }
    }

    private fun getCurrentSecurity(onSuccess: (Security?) -> Either<Failure, Security>) =
        getHouseSecurity().fold(
            { Left(it) },
            { onSuccess(it) }
        )

    private fun getCurrentHouseId(onSuccess: (HouseID) -> Either<Failure, Security>) =
        getCurrentHouse().fold(
            { Left(it) },
            { onSuccess(it) }
        )

    class Params private constructor(val code: String) {
        companion object {
            fun forCode(code: String): Params {
                return Params(code)
            }
        }
    }
}
