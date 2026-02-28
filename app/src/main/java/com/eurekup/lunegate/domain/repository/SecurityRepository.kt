package com.eurekup.lunegate.domain.repository

import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.Security
import com.eurekup.lunegate.domain.model.UserID
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow

interface SecurityRepository {
    fun getSecurity(id: HouseID): Either<Failure, Security?>
    fun getSecurityStream(id: HouseID): Flow<Either<Failure, Security?>>
    fun updateSecurity(id: HouseID, security: Security): Either<Failure, Security>
    fun updateSecurityCode(
        userId: UserID,
        houseId: HouseID,
        lastCode: String,
        newCode: String
    ): Either<Failure, Boolean>
}
