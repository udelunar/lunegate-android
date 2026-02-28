package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.Session
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.model.UserSession
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right

class ChangeCurrentHouse(
    private val getUuid: GetUuid,
    private val saveUserSession: SaveUserSession,
    private val checkUserSession: CheckUserSession
) : BaseUseCase<Boolean, ChangeCurrentHouse.Params>() {

    override fun run(params: Params?): Either<Failure, Boolean> {
        return when (params) {
            is Params -> {
                getUserId { uuid ->
                    params.id.let { houseId ->
                        val userSession = UserSession(
                            uuid = uuid,
                            currentHouseId = houseId
                        ).apply { sessions[houseId] = Session() }
                        saveSession(userSession) { saved ->
                            checkSession {
                                Right(saved)
                            }
                        }
                    }
                }
            }
            else -> {
                Left(DomainFailure.MissingParameter("missing houseId param"))
            }
        }
    }

    private fun getUserId(onSuccess: (UserID) -> Either<Failure, Boolean>) =
        getUuid().fold(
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

    class Params private constructor(val id: HouseID) {
        companion object {
            fun forHouse(id: HouseID): Params {
                return Params(id)
            }
        }
    }
}
