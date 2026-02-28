package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.Blinds
import com.eurekup.lunegate.domain.repository.BlindsRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either

class GetHouseBlinds(
    private val blindsRepository: BlindsRepository,
    private val getCurrentHouse: GetCurrentHouse
) : BaseUseCase<Blinds, None>() {

    override fun run(params: None?): Either<Failure, Blinds> {
        return when (val houseID = getCurrentHouse()) {
            is Either.Left -> houseID
            is Either.Right -> blindsRepository.getBlinds(houseID.r)
        }
    }
}
