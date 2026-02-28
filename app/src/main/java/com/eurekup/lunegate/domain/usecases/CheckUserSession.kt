package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.UserSession
import com.eurekup.lunegate.domain.repository.SessionRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right

class CheckUserSession(
    private val sessionRepository: SessionRepository
) : BaseUseCase<Boolean, None>() {

    override fun run(params: None?): Either<Failure, Boolean> {
        return sessionRepository.getUserSession().fold(
            { Left(it) },
            { Right(validateSession(it)) }
        )
    }

    private fun validateSession(userSession: UserSession?): Boolean {
        return userSession?.let {
            it.uuid.isNotEmpty() &&
                (it.currentHouseId?.isNotEmpty() ?: false) &&
                it.sessions.containsKey(it.currentHouseId)
        } ?: false
    }
}
