package com.eurekup.lunegate.ui.chat

import android.content.Context
import android.view.ViewGroup
import com.eurekup.lunegate.domain.model.ChatMessage
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.ui.chat.viewholder.ChatItemViewHolder
import com.gigigo.baserecycleradapter.viewholder.BaseViewHolder
import com.gigigo.baserecycleradapter.viewholder.BaseViewHolderFactory

class ChatViewHolderFactory(context: Context, private val uuid: UserID) : BaseViewHolderFactory(context) {
    override fun create(valueClass: Class<*>, parent: ViewGroup): BaseViewHolder<*> {
        return if (valueClass == ChatMessage::class.java) {
            ChatItemViewHolder(context, parent, uuid)
        } else super.create(valueClass, parent)
    }
}
