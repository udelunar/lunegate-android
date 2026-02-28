package com.eurekup.lunegate.domain.repository

import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.model.UserSession
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun getUuid(): Either<Failure, UserID>

    fun getUserSession(): Either<Failure, UserSession?>
    fun getUserSessionStream(): Flow<UserSession?>
    fun saveUserSession(userSession: UserSession): Either<Failure, Boolean>
}
