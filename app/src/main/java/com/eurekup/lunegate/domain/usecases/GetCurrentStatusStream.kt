package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.Current
import com.eurekup.lunegate.domain.repository.HouseRepository
import com.eurekup.lunegate.domain.usecases.base.BaseFlowUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetCurrentStatusStream(
    private val houseRepository: HouseRepository,
    private val getCurrentHouse: GetCurrentHouse
) : BaseFlowUseCase<Current?, None>() {

    override fun run(params: None?): Flow<Either<Failure, Current?>> {
        return when (val houseID = getCurrentHouse()) {
            is Either.Left -> flow { houseID }
            is Either.Right -> houseRepository.getCurrentStatusStream(houseID.r)
        }
    }

    /*

        getCurrentHouseStream().map { either ->
            either.fold(
                {
                    Left(it)
                },
                {
                    it?.let { houseID ->
                        houseRepository.getCurrentStatusStream(houseID).collect { either ->
                            result.value = either
                        }
                    } ?: Failure.NoSession.left()
                }
            )
        }

        return result
     */
}
