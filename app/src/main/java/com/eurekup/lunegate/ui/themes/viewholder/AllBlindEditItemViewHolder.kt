package com.eurekup.lunegate.ui.themes.viewholder

import android.content.Context
import android.view.ViewGroup
import android.widget.CheckBox
import com.eurekup.lunegate.R
import com.eurekup.lunegate.domain.model.Status
import com.eurekup.lunegate.ui.base.extensions.capitalize
import com.gigigo.baserecycleradapter.viewholder.BaseViewHolder

class AllBlindEditItemViewHolder(
    private val context: Context,
    parent: ViewGroup
) : BaseViewHolder<Status>(context, parent, R.layout.item_theme_blind) {
    private val checkBox = itemView.findViewById<CheckBox>(R.id.blind_item_checkbox)

    override fun bindTo(value: Status, position: Int) {
        itemView.isEnabled = false
        checkBox.text = context.resources.getString(R.string.all).capitalize()
        checkBox.setOnCheckedChangeListener { _, isChecked ->
            onClick(checkBox)
        }
    }
}
