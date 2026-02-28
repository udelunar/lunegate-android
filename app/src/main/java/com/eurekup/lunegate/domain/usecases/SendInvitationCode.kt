package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.Session
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.model.UserSession
import com.eurekup.lunegate.domain.repository.InvitationRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right

class SendInvitationCode(
    private val invitationRepository: InvitationRepository,
    private val getUuid: GetUuid,
    private val saveUserSession: SaveUserSession,
    private val checkUserSession: CheckUserSession
) : BaseUseCase<Boolean, SendInvitationCode.Params>() {

    override fun run(params: Params?): Either<Failure, Boolean> {
        return when (params) {
            is Params -> {
                getUserId { uuid ->
                    requestInvitation(uuid, params.code) { houseId ->
                        houseId?.let {
                            val userSession = UserSession(
                                uuid = uuid,
                                currentHouseId = it
                            ).apply { sessions[it] = Session() }
                            saveSession(userSession) { saved ->
                                checkSession {
                                    Right(saved)
                                }
                            }
                        } ?: Left(DomainFailure.MissingParameter("no houseId"))
                    }
                }
            }
            else -> {
                Left(DomainFailure.MissingParameter("code"))
            }
        }
    }

    private fun getUserId(onSuccess: (UserID) -> Either<Failure, Boolean>) =
        getUuid().fold(
            { Left(it) },
            { onSuccess(it) }
        )

    private fun requestInvitation(
        id: UserID,
        code: String,
        onSuccess: (HouseID?) -> Either<Failure, Boolean>
    ) =
        invitationRepository.requestForInvitation(
            id = id,
            code = code
        ).fold(
            { Left(it) },
            { onSuccess(it) }
        )

    private fun saveSession(
        userSession: UserSession,
        onSuccess: (Boolean) -> Either<Failure, Boolean>
    ) =
        saveUserSession(SaveUserSession.Params.forUserSession(userSession)).fold(
            { Left(it) },
            { onSuccess(it) }
        )

    private fun checkSession(onSuccess: (Boolean) -> Either<Failure, Boolean>) =
        checkUserSession().fold(
            { Left(it) },
            { onSuccess(it) }
        )

    class Params private constructor(val code: String) {
        companion object {
            fun forCode(code: String): Params {
                return Params(code)
            }
        }
    }
}
