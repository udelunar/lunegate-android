package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.repository.SessionRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either

class GetUuid(
    private val sessionRepository: SessionRepository
) : BaseUseCase<UserID, None>() {

    override fun run(params: None?): Either<Failure, UserID> = sessionRepository.getUuid()
}
