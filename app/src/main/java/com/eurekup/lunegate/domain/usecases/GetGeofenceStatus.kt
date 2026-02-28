package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.repository.HouseRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either

class GetGeofenceStatus(
    private val houseRepository: HouseRepository
) : BaseUseCase<Boolean, None>() {

    override fun run(params: None?): Either<Failure, Boolean> {
        return houseRepository.getGeofenceStatus()
    }
}
