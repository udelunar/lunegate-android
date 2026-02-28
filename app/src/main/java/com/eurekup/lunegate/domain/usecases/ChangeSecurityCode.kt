package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.repository.SecurityRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left

class ChangeSecurityCode(
    private val securityRepository: SecurityRepository,
    private val getUuid: GetUuid,
    private val getCurrentHouse: GetCurrentHouse
) : BaseUseCase<Boolean, ChangeSecurityCode.Params>() {

    override fun run(params: Params?): Either<Failure, Boolean> {
        return when (params) {
            is Params -> {
                getUserId { userId ->
                    getCurrentHouseId { houseId ->
                        if (params.oldCode != params.newCode) {
                            securityRepository.updateSecurityCode(
                                userId,
                                houseId,
                                lastCode = params.oldCode,
                                newCode = params.newCode
                            )
                        } else {
                            Left(DomainFailure.SameSecurityCode)
                        }
                    }
                }
            }
            else -> {
                Left(DomainFailure.MissingParameter("turn off code"))
            }
        }
    }

    private fun getUserId(onSuccess: (UserID) -> Either<Failure, Boolean>) =
        getUuid().fold(
            { Left(it) },
            { onSuccess(it) }
        )

    private fun getCurrentHouseId(onSuccess: (HouseID) -> Either<Failure, Boolean>) =
        getCurrentHouse().fold(
            { Left(it) },
            { onSuccess(it) }
        )

    class Params private constructor(val oldCode: String, val newCode: String) {
        companion object {
            fun forCode(oldCode: String, newCode: String): Params {
                return Params(oldCode, newCode)
            }
        }
    }
}
