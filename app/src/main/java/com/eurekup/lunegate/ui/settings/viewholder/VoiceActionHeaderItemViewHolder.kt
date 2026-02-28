package com.eurekup.lunegate.ui.settings.viewholder

import android.content.Context
import android.view.ViewGroup
import android.widget.TextView
import com.eurekup.lunegate.R
import com.eurekup.lunegate.domain.model.VoiceActionHeaderItem
import com.eurekup.lunegate.domain.model.VoiceActionHeaderType
import com.eurekup.lunegate.ui.base.extensions.capitalize
import com.gigigo.baserecycleradapter.viewholder.BaseViewHolder

class VoiceActionHeaderItemViewHolder(
    val context: Context,
    parent: ViewGroup
) : BaseViewHolder<VoiceActionHeaderItem>(context, parent, R.layout.item_voice_action_header) {

    private val title = itemView.findViewById<TextView>(R.id.voice_action_header_title)

    override fun bindTo(value: VoiceActionHeaderItem, position: Int) {
        title.text = when (value.title) {
            VoiceActionHeaderType.HEATING -> context.getString(R.string.heating)
            VoiceActionHeaderType.COOLER -> context.getString(R.string.cooler)
            VoiceActionHeaderType.BLINDS -> context.getString(R.string.blind)
            VoiceActionHeaderType.SECURITY -> context.getString(R.string.secure)
        }.capitalize()
    }
}
