package com.eurekup.lunegate.ui.themes.viewholder

import android.content.Context
import android.view.ViewGroup
import android.widget.TextView
import com.eurekup.lunegate.R
import com.eurekup.lunegate.domain.model.AtmosphereCapability
import com.gigigo.baserecycleradapter.viewholder.BaseViewHolder

class ThemeCapabilityItemViewHolder(
    context: Context,
    parent: ViewGroup
) : BaseViewHolder<AtmosphereCapability>(context, parent, R.layout.item_theme_capability) {

    private val capabilityTitle = itemView.findViewById<TextView>(R.id.capability_title_text)
    private val capabilityValue = itemView.findViewById<TextView>(R.id.capability_value_text)

    override fun bindTo(data: AtmosphereCapability, position: Int) {
        capabilityTitle.text = data.capability
        capabilityValue.text = data.value
    }
}
