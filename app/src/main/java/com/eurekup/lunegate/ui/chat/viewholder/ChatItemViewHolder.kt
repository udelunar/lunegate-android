package com.eurekup.lunegate.ui.chat.viewholder

import android.content.Context
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.Group
import com.eurekup.lunegate.R
import com.eurekup.lunegate.domain.model.ChatMessage
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.ui.base.extensions.hide
import com.eurekup.lunegate.ui.base.extensions.show
import com.gigigo.baserecycleradapter.viewholder.BaseViewHolder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatItemViewHolder(
    private val context: Context,
    parent: ViewGroup,
    private val uuid: UserID
) : BaseViewHolder<ChatMessage>(context, parent, R.layout.item_chat) {

    private val receivedGroup = itemView.findViewById<Group>(R.id.received_group)
    private val receivedMessage = itemView.findViewById<TextView>(R.id.item_chat_received_text)
    private val receivedUser = itemView.findViewById<TextView>(R.id.item_chat_user_received_text)
    private val receivedDate = itemView.findViewById<TextView>(R.id.item_chat_date_received_text)

    private val sendedGroup = itemView.findViewById<Group>(R.id.sended_group)
    private val sendedMessage = itemView.findViewById<TextView>(R.id.item_chat_sended_text)
    private val sendedUser = itemView.findViewById<TextView>(R.id.item_chat_user_sended_text)
    private val sendedDate = itemView.findViewById<TextView>(R.id.item_chat_date_sended_text)

    override fun bindTo(value: ChatMessage, position: Int) {
        if (isUser(value)) {
            receivedGroup.hide()
            sendedGroup.show()
            sendedMessage.text = value.content
            sendedDate.text = getCurrentDateTime(value.created)
            sendedUser.text = context.getString(R.string.me)
        } else {
            receivedGroup.show()
            sendedGroup.hide()
            receivedMessage.text = value.content
            receivedDate.text = getCurrentDateTime(value.created)
            receivedUser.text = value.senderName
        }
    }

    private fun isUser(value: ChatMessage) = value.senderId == uuid

    private fun getCurrentDateTime(date: Date?): String {
        return date?.let {
            SimpleDateFormat(
                "dd MMM yyyy, HH:mm",
                Locale.getDefault()
            ).format(it)
        } ?: ""
    }
}
