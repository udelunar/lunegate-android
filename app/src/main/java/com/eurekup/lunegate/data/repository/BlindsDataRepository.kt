package com.eurekup.lunegate.data.repository

import com.eurekup.lunegate.data.datasource.FirebaseDatabaseDatasource
import com.eurekup.lunegate.domain.model.Blinds
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.repository.BlindsRepository
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow

@ExperimentalCoroutinesApi
class BlindsDataRepository(
    private val firebaseDatabaseDatasource: FirebaseDatabaseDatasource
) : BlindsRepository {

    override fun getBlinds(id: HouseID): Either<Failure, Blinds> {
        return firebaseDatabaseDatasource.getBlinds(id)
    }

    override fun getBlindsStream(id: HouseID): Flow<Either<Failure, Blinds?>> {
        return firebaseDatabaseDatasource.getBlindsStream(id)
    }

    override fun updateBlinds(id: HouseID, blinds: Blinds): Either<Failure, Blinds> {
        return firebaseDatabaseDatasource.updateBlinds(id, blinds)
    }
}
