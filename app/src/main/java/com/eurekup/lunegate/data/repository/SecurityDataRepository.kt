package com.eurekup.lunegate.data.repository

import com.eurekup.lunegate.data.datasource.FirebaseDatabaseDatasource
import com.eurekup.lunegate.data.datasource.LunegateDatasource
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.Security
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.repository.SecurityRepository
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow

@ExperimentalCoroutinesApi
class SecurityDataRepository(
    private val firebaseDatabaseDatasource: FirebaseDatabaseDatasource,
    private val lunegateDatasource: LunegateDatasource
) : SecurityRepository {
    override fun getSecurity(id: HouseID): Either<Failure, Security?> {
        return firebaseDatabaseDatasource.getSecurity(id)
    }

    override fun getSecurityStream(id: HouseID): Flow<Either<Failure, Security?>> {
        return firebaseDatabaseDatasource.getSecurityStream(id)
    }

    override fun updateSecurity(id: HouseID, security: Security): Either<Failure, Security> {
        return firebaseDatabaseDatasource.updateSecurity(id, security)
    }

    override fun updateSecurityCode(
        userId: UserID,
        houseId: HouseID,
        lastCode: String,
        newCode: String
    ): Either<Failure, Boolean> {
        return lunegateDatasource.updateSecurityCode(userId, houseId, lastCode, newCode)
    }
}
