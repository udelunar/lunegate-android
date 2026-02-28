package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.model.ChatMessage
import com.eurekup.lunegate.domain.repository.ChatRepository
import com.eurekup.lunegate.domain.usecases.base.BaseFlowUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetChatMessagesStream(
    private val chatRepository: ChatRepository,
    private val getUuid: GetUuid
) : BaseFlowUseCase<List<ChatMessage>, None>() {

    override fun run(params: None?): Flow<Either<Failure, List<ChatMessage>>> {
        return when (val userID = getUuid()) {
            is Either.Left -> flow { userID }
            is Either.Right -> chatRepository.getMessages(userID.r)
        }
    }
}
