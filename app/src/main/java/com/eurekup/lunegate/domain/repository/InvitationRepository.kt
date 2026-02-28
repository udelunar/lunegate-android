package com.eurekup.lunegate.domain.repository

import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.UserID
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either

interface InvitationRepository {
    fun requestForInvitation(id: UserID, code: String): Either<Failure, HouseID?>
}
