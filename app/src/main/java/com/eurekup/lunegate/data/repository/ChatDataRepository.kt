package com.eurekup.lunegate.data.repository

import com.eurekup.lunegate.data.datasource.FirebaseMessagingDatasource
import com.eurekup.lunegate.domain.model.ChatMessage
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.repository.ChatRepository
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import kotlinx.coroutines.flow.Flow

class ChatDataRepository(
    private val firebaseMessagingDatasource: FirebaseMessagingDatasource
) : ChatRepository {

    override fun sendMessage(id: UserID, message: ChatMessage): Either<Failure, Boolean> {
        return firebaseMessagingDatasource.sendMessage(id, message)
    }

    override fun getMessages(id: UserID): Flow<Either<Failure, List<ChatMessage>>> {
        return firebaseMessagingDatasource.getMessages(id)
    }
}
