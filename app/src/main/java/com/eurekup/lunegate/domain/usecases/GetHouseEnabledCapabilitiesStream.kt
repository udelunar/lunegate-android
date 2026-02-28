package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.Capability
import com.eurekup.lunegate.domain.repository.HouseRepository
import com.eurekup.lunegate.domain.usecases.base.BaseFlowUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetHouseEnabledCapabilitiesStream(
    private val houseRepository: HouseRepository,
    private val getCurrentHouse: GetCurrentHouse
) : BaseFlowUseCase<List<Capability>?, None>() {

    override fun run(params: None?): Flow<Either<Failure, List<Capability>?>> {
        return getCurrentHouse().fold(
            {
                flow { Left(DomainFailure.NoMoreHouses) }
            },
            { houseId ->
                houseRepository.getCapabilityItemsStream(houseId)
            }
        )
    }
}
