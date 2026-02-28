package com.eurekup.lunegate.domain.repository

import com.eurekup.lunegate.domain.model.ChatMessage
import com.eurekup.lunegate.domain.model.UserID
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun sendMessage(id: UserID, message: ChatMessage): Either<Failure, Boolean>
    fun getMessages(id: UserID): Flow<Either<Failure, List<ChatMessage>>>
}
