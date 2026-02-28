package com.eurekup.lunegate.data.repository

import com.eurekup.lunegate.data.datasource.FirebaseAuthDatasource
import com.eurekup.lunegate.data.datasource.PreferencesDatasource
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.model.UserSession
import com.eurekup.lunegate.domain.repository.SessionRepository
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Right
import kotlinx.coroutines.flow.Flow

class SessionDataRepository(
    private val firebaseAuthDatasource: FirebaseAuthDatasource,
    private val preferencesDatasource: PreferencesDatasource
) : SessionRepository {

    override fun getUuid(): Either<Failure, UserID> {
        return firebaseAuthDatasource.getUuid()
    }

    override fun getUserSession(): Either<Failure, UserSession?> {
        return Right(preferencesDatasource.getUserSession())
    }

    override fun getUserSessionStream(): Flow<UserSession?> {
        return preferencesDatasource.getUserSessionStream()
    }

    override fun saveUserSession(userSession: UserSession): Either<Failure, Boolean> {
        preferencesDatasource.setUserSession(userSession)
        return Right(true)
    }
}
