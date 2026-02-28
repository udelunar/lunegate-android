package com.eurekup.lunegate.ui.home.viewholder

import android.content.Context
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.eurekup.lunegate.R
import com.eurekup.lunegate.domain.model.Blind
import com.eurekup.lunegate.domain.model.Status
import com.eurekup.lunegate.ui.base.extensions.capitalize
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.gigigo.baserecycleradapter.viewholder.BaseViewHolder

class BlindItemViewHolder(
    context: Context,
    parent: ViewGroup
) : BaseViewHolder<Blind>(context, parent, R.layout.item_blind) {

    private val buttonUp = itemView.findViewById<ImageView>(R.id.blind_up_button)
    private val buttonDown = itemView.findViewById<ImageView>(R.id.blind_down_button)
    private val name = itemView.findViewById<TextView>(R.id.blind_name_text)
    private val buttonStop = itemView.findViewById<TextView>(R.id.blind_stop_button)

    override fun bindTo(value: Blind, position: Int) {
        itemView.isEnabled = false
        name.text = value.name.capitalize()
        buttonStop.text = buttonStop.text.toString().capitalize()
        when (value.status) {
            Status.MOVING_UP -> {
                buttonUp.isSelected = true
                buttonDown.isSelected = false
            }
            Status.MOVING_DOWN -> {
                buttonUp.isSelected = false
                buttonDown.isSelected = true
            }
            else -> {
                buttonUp.isSelected = false
                buttonDown.isSelected = false
            }
        }

        buttonUp.setSafeOnClickListener { onClick(buttonUp) }
        buttonDown.setSafeOnClickListener { onClick(buttonDown) }
        buttonStop.setSafeOnClickListener { onClick(buttonStop) }
    }
}
