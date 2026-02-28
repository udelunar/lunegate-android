package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.data.error.DataFailure
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.repository.SessionRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right

class GetCurrentHouse(
    private val sessionRepository: SessionRepository
) : BaseUseCase<HouseID, None>() {

    override fun run(params: None?): Either<Failure, HouseID> {
        return sessionRepository.getUserSession().fold(
            {
                Left(it)
            },
            { session ->
                session?.currentHouseId?.let { Right(it) } ?: Left(DataFailure.NoSession)
            }
        )
    }
}
