package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.UserSession
import com.eurekup.lunegate.domain.repository.SessionRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right

class SaveUserSession(
    private val sessionRepository: SessionRepository
) : BaseUseCase<Boolean, SaveUserSession.Params>() {

    override fun run(params: Params?): Either<Failure, Boolean> {
        return when (params) {
            is Params -> {
                sessionRepository.saveUserSession(params.userSession)
                Right(true)
            }
            else -> {
                Left(DomainFailure.MissingParameter("user session"))
            }
        }
    }

    class Params private constructor(val userSession: UserSession) {
        companion object {
            fun forUserSession(userSession: UserSession): Params {
                return Params(userSession)
            }
        }
    }
}
