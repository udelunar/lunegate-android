package com.eurekup.lunegate.viewmodel.chat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.eurekup.lunegate.data.error.DataFailure
import com.eurekup.lunegate.domain.model.ChatMessage
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.usecases.GetChatMessagesStream
import com.eurekup.lunegate.domain.usecases.GetUuid
import com.eurekup.lunegate.domain.usecases.SendChatMessage
import com.eurekup.lunegate.viewmodel.base.navigation.coordinator.DialogCoordinator
import com.rocket.android.core.viewmodel.BaseViewModel
import com.rocket.android.core.viewmodel.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.collect

class ChatViewModel(
    dispatcher: CoroutineDispatcher,
    private val dialogCoordinator: DialogCoordinator,
    private val getUuid: GetUuid,
    private val getChatMessages: GetChatMessagesStream,
    private val sendChatMessage: SendChatMessage
) : BaseViewModel(dispatcher = dispatcher) {

    val userId: LiveData<Result<UserID>>
        get() = _userId

    val messages: LiveData<Result<List<ChatMessage>>>
        get() = _messages

    private var _userId = MutableLiveData<Result<UserID>>()
    private var _messages = MutableLiveData<Result<List<ChatMessage>>>()

    init {
        getUserId()
    }

    fun sendMessage(message: String) {
        launch {
            _messages.postValue(Result.Loading())

            val chatMessages = ChatMessage(content = message)
            sendChatMessage(SendChatMessage.Params.forMessage(chatMessages)).fold(
                {
                    dialogCoordinator.showError(it)
                    _messages.postValue(Result.Error(DataFailure.MessageNotSent))
                },
                { }
            )
        }
    }

    private fun getUserId() {
        launch {
            _userId.postValue(Result.Loading())

            getUuid().fold(
                { _userId.postValue(Result.Error(it)) },
                {
                    _userId.postValue(Result.Success(it))
                    getMessages()
                }
            )
        }
    }

    private fun getMessages() {
        launch {
            _messages.postValue(Result.Loading())

            getChatMessages().collect { response ->
                response.fold(
                    { _messages.postValue(Result.Error(it)) },
                    { list -> _messages.postValue(Result.Success(list.sortedBy { it.created })) }
                )
            }
        }
    }
}
