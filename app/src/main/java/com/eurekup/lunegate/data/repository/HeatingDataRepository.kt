package com.eurekup.lunegate.data.repository

import com.eurekup.lunegate.data.datasource.FirebaseDatabaseDatasource
import com.eurekup.lunegate.domain.model.Heating
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.repository.HeatingRepository
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow

@ExperimentalCoroutinesApi
class HeatingDataRepository(
    private val firebaseDatabaseDatasource: FirebaseDatabaseDatasource
) : HeatingRepository {

    override fun getHeating(id: HouseID): Either<Failure, Heating> {
        return firebaseDatabaseDatasource.getHeating(id)
    }

    override fun getHeatingStream(id: HouseID): Flow<Either<Failure, Heating?>> {
        return firebaseDatabaseDatasource.getHeatingStream(id)
    }

    override fun updateHeating(id: HouseID, heating: Heating): Either<Failure, Heating> {
        return firebaseDatabaseDatasource.updateHeating(id, heating)
    }
}
