package com.eurekup.lunegate.ui.settings.viewholder

import android.content.Context
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import com.eurekup.lunegate.R
import com.eurekup.lunegate.domain.model.VoiceActionItem
import com.eurekup.lunegate.domain.model.VoiceActionType
import com.eurekup.lunegate.domain.model.VoiceRecognizeStatus
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.gigigo.baserecycleradapter.viewholder.BaseViewHolder
import java.util.Locale

class VoiceActionItemViewHolder(
    val context: Context,
    parent: ViewGroup
) : BaseViewHolder<VoiceActionItem>(context, parent, R.layout.item_voice_action) {

    private val name = itemView.findViewById<TextView>(R.id.voice_action_title)
    private val button = itemView.findViewById<Button>(R.id.voice_action_button)

    override fun bindTo(value: VoiceActionItem, position: Int) {
        name.text = when (value.action) {
            VoiceActionType.HEATING_ON -> context.getString(R.string.heating_on)
            VoiceActionType.HEATING_OFF -> context.getString(R.string.heating_off)
            VoiceActionType.COOLER_ON -> context.getString(R.string.cooler_on)
            VoiceActionType.COOLER_OFF -> context.getString(R.string.cooler_off)
            VoiceActionType.BLINDS_UP_ALL -> context.getString(R.string.blinds_up)
            VoiceActionType.BLINDS_DOWN_ALL -> context.getString(R.string.blinds_down)
            VoiceActionType.SECURITY_ON -> context.getString(R.string.security_on)
            VoiceActionType.SECURITY_OFF -> context.getString(R.string.security_off)
            VoiceActionType.NONE -> ""
        }

        button.run {
            text = when (value.status) {
                VoiceRecognizeStatus.READY_FOR_SPEECH -> context.getString(R.string.listening)
                VoiceRecognizeStatus.BEGINNING_SPEECH -> context.getString(R.string.speaking)
                VoiceRecognizeStatus.END_SPEECH,
                VoiceRecognizeStatus.FINALIZED -> context.getString(R.string.ready)
            }.uppercase(Locale.getDefault())
            setSafeOnClickListener { onClick(button) }
        }
    }
}
