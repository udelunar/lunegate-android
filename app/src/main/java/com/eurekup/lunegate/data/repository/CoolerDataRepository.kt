package com.eurekup.lunegate.data.repository

import com.eurekup.lunegate.data.datasource.FirebaseDatabaseDatasource
import com.eurekup.lunegate.domain.model.Cooler
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.repository.CoolerRepository
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow

@ExperimentalCoroutinesApi
class CoolerDataRepository(
    private val firebaseDatabaseDatasource: FirebaseDatabaseDatasource
) : CoolerRepository {

    override fun getCooler(id: HouseID): Either<Failure, Cooler> {
        return firebaseDatabaseDatasource.getCooler(id)
    }

    override fun getCoolerStream(id: HouseID): Flow<Either<Failure, Cooler?>> {
        return firebaseDatabaseDatasource.getCoolerStream(id)
    }

    override fun updateCooler(id: HouseID, cooler: Cooler): Either<Failure, Cooler> {
        return firebaseDatabaseDatasource.updateCooler(id, cooler)
    }
}
