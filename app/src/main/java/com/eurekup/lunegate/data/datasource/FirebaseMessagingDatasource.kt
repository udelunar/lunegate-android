package com.eurekup.lunegate.data.datasource

import android.content.Context
import com.eurekup.lunegate.R
import com.eurekup.lunegate.data.firebase.FirebaseFirestoreNetworkDatasource
import com.eurekup.lunegate.data.network.error.NetworkFailure
import com.eurekup.lunegate.domain.model.ChatMessage
import com.eurekup.lunegate.domain.model.UserID
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.rocket.core.crashreporting.logger.CrashLogger
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.Calendar

class FirebaseMessagingDatasource(
    private val context: Context,
    crashLogger: CrashLogger
) : FirebaseFirestoreNetworkDatasource(crashLogger) {
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    fun sendMessage(userId: UserID, message: ChatMessage): Either<Failure, Boolean> {
        val channelName = getChannel(userId)
        return channelName.fold(
            {
                Left(it)
            },
            {
                val result = it?.let { channelName ->
                    val channel = firestore.collection(COLLECTION_PATH).document(channelName)
                    channel.update(CHANNEL_READ_FIELD, false)
                    channel
                        .collection(THREAD_PATH)
                        .document().set(
                            mapOf(
                                MESSAGE_CONTENT_FIELD to message.content,
                                MESSAGE_CREATED_FIELD to message.created,
                                MESSAGE_SENDER_ID_FIELD to message.senderId,
                                MESSAGE_SENDER_NAME_FIELD to message.senderName
                            )
                        )
                    Right(true)
                } ?: Left(NetworkFailure.FirebaseFailure(""))
                result
            }
        )
    }

    fun getMessages(userId: UserID): Flow<Either<Failure, List<ChatMessage>>> =
        callbackFlow<Either<Failure, List<ChatMessage>>> {
            val channelName = getChannel(userId)
            channelName.fold(
                {
                    trySend(Left(NetworkFailure.FirebaseFailure(it.data?.toString())))
                },
                {
                    it?.let { channelName ->
                        firestore.collection(COLLECTION_PATH).document(channelName)
                            .collection(THREAD_PATH)
                            .addSnapshotListener { querySnapshot, exception ->
                                when {
                                    exception != null -> {
                                        trySend(Right(emptyList<ChatMessage>()))
                                    }
                                    querySnapshot != null && !querySnapshot.isEmpty -> {
                                        val list = querySnapshot.documents.map {
                                            ChatMessage(
                                                content = it[MESSAGE_CONTENT_FIELD] as String?
                                                    ?: "",
                                                created = (it[MESSAGE_CREATED_FIELD] as Timestamp).toDate(),
                                                senderId = it[MESSAGE_SENDER_ID_FIELD] as String?,
                                                senderName = it[MESSAGE_SENDER_NAME_FIELD] as String?
                                            )
                                        }
                                        trySend(Right(list))
                                    }
                                    else -> {
                                        val welcomeMessage = createAdminWelcomeMessage()
                                        firestore.collection(COLLECTION_PATH).document(channelName)
                                            .collection(THREAD_PATH)
                                            .document().set(
                                                mapOf(
                                                    MESSAGE_CONTENT_FIELD to welcomeMessage.content,
                                                    MESSAGE_CREATED_FIELD to welcomeMessage.created,
                                                    MESSAGE_SENDER_ID_FIELD to welcomeMessage.senderId,
                                                    MESSAGE_SENDER_NAME_FIELD to welcomeMessage.senderName
                                                )
                                            )
                                        trySend(Right(listOf(welcomeMessage)))
                                    }
                                }
                            }
                    }
                }
            )

            awaitClose { cancel() }
        }

    private fun getChannel(userId: UserID): Either<Failure, String?> {
        val userChannel = "$userId$CHANNEL_NAME_POSTFIX"
        val path = firestore.collection(COLLECTION_PATH)
        return requestChannelData(path) {
            it?.let { querySnapshot ->
                if (!querySnapshot.isEmpty) {
                    querySnapshot.documents.find {
                        it.get(CHANNEL_NAME_FIELD) == userChannel
                    }?.let {
                        Right(it.id)
                    } ?: createChat(userChannel)
                } else {
                    Right(null)
                }
            } ?: createChat(userChannel)
        }
    }

    private fun createChat(userChannel: String): Either<Failure, String?> {
        val document = firestore.collection(COLLECTION_PATH).document()
        document.set(
            mapOf(
                CHANNEL_NAME_FIELD to userChannel,
                CHANNEL_READ_FIELD to true
            )
        )
        return Right(document.id)
    }

    private fun createAdminWelcomeMessage(): ChatMessage = ChatMessage(
        content = context.resources.getString(R.string.wellcome_how_can_i_help_you),
        created = Calendar.getInstance().time,
        senderId = "00000",
        senderName = context.resources.getString(R.string.admin)
    )

    companion object DatabaseChat {
        const val COLLECTION_PATH = "channels"
        const val THREAD_PATH = "thread"
        const val CHANNEL_NAME_POSTFIX = "_channel"
        const val CHANNEL_NAME_FIELD = "name"
        const val CHANNEL_READ_FIELD = "read"
        const val MESSAGE_CONTENT_FIELD = "content"
        const val MESSAGE_CREATED_FIELD = "created"
        const val MESSAGE_SENDER_ID_FIELD = "senderID"
        const val MESSAGE_SENDER_NAME_FIELD = "senderName"
    }
}
