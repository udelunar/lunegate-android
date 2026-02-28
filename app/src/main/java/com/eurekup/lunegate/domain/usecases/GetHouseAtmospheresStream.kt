package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.domain.repository.ThemesRepository
import com.eurekup.lunegate.domain.usecases.base.BaseFlowUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetHouseAtmospheresStream(
    private val themesRepository: ThemesRepository,
    private val getCurrentHouse: GetCurrentHouse
) : BaseFlowUseCase<List<Atmosphere>?, None>() {

    override fun run(params: None?): Flow<Either<Failure, List<Atmosphere>?>> {
        return when (val houseID = getCurrentHouse()) {
            is Either.Left -> flow { houseID }
            is Either.Right -> themesRepository.getAtmospheresStream(houseID.r)
        }
    }
}
