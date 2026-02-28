package com.eurekup.lunegate.ui.themes.viewholder

import android.content.Context
import android.view.ViewGroup
import android.widget.CheckBox
import com.eurekup.lunegate.R
import com.eurekup.lunegate.domain.model.Blind
import com.eurekup.lunegate.domain.model.Status
import com.eurekup.lunegate.ui.base.extensions.capitalize
import com.gigigo.baserecycleradapter.viewholder.BaseViewHolder

class BlindEditItemViewHolder(
    context: Context,
    parent: ViewGroup
) : BaseViewHolder<Blind>(context, parent, R.layout.item_theme_blind) {
    private val checkBox = itemView.findViewById<CheckBox>(R.id.blind_item_checkbox)

    override fun bindTo(value: Blind, position: Int) {
        itemView.isEnabled = false
        checkBox.run {
            text = value.name.capitalize()
            isChecked = value.status != Status.STOP
            setOnCheckedChangeListener { _, isChecked ->
                onClick(checkBox)
            }
        }
    }
}
