package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.ChatMessage
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.repository.ChatRepository
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import java.util.Calendar

class SendChatMessage(
    private val chatRepository: ChatRepository,
    private val getUuid: GetUuid
) : BaseUseCase<Boolean, SendChatMessage.Params>() {

    override fun run(params: Params?): Either<Failure, Boolean> {
        return when (params) {
            is Params -> {
                getUserId { uuid ->
                    chatRepository.sendMessage(
                        uuid,
                        params.message.copy(
                            created = Calendar.getInstance().time,
                            senderId = uuid,
                            senderName = uuid
                        )
                    )
                }
            }
            else -> {
                Left(DomainFailure.MissingParameter("message"))
            }
        }
    }

    private fun getUserId(onSuccess: (UserID) -> Either<Failure, Boolean>) =
        getUuid().fold(
            { Left(it) },
            { onSuccess(it) }
        )

    class Params private constructor(val message: ChatMessage) {
        companion object {
            fun forMessage(message: ChatMessage): Params {
                return Params(message)
            }
        }
    }
}
