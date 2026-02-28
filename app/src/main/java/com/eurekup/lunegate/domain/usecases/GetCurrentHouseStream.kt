package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.data.error.DataFailure
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.repository.SessionRepository
import com.eurekup.lunegate.domain.usecases.base.BaseFlowUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetCurrentHouseStream(
    private val sessionRepository: SessionRepository
) : BaseFlowUseCase<HouseID?, None>() {

    override fun run(params: None?): Flow<Either<Failure, HouseID?>> {
        return sessionRepository.getUserSessionStream().map {
            it?.let { session ->
                Right(session.currentHouseId)
            } ?: Left(DataFailure.NoSession)
        }
    }
}
