package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.Capability
import com.eurekup.lunegate.domain.repository.HouseRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left

class GetHouseEnabledCapabilities(
    private val houseRepository: HouseRepository,
    private val getCurrentHouse: GetCurrentHouse
) : BaseUseCase<List<Capability>?, None>() {

    override fun run(params: None?): Either<Failure, List<Capability>?> {
        return getCurrentHouse().fold(
            {
                Left(DomainFailure.NoMoreHouses)
            },
            { houseId ->
                houseRepository.getCapabilities(houseId)
            }
        )
    }
}
