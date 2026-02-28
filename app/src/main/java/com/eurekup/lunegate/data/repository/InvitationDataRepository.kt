package com.eurekup.lunegate.data.repository

import com.eurekup.lunegate.data.datasource.LunegateDatasource
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.repository.InvitationRepository
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either

class InvitationDataRepository(
    private val lunegateDatasource: LunegateDatasource
) : InvitationRepository {

    override fun requestForInvitation(id: UserID, code: String): Either<Failure, HouseID?> {
        return lunegateDatasource.requestForInvitation(id, code)
    }
}
