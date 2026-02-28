package com.eurekup.lunegate.ui.settings.viewholder

import android.content.Context
import android.view.ViewGroup
import android.widget.TextView
import com.eurekup.lunegate.R
import com.eurekup.lunegate.domain.model.House
import com.gigigo.baserecycleradapter.viewholder.BaseViewHolder

class HouseItemViewHolder(
    val context: Context,
    parent: ViewGroup
) : BaseViewHolder<House>(context, parent, R.layout.item_house) {

    private val name = itemView.findViewById<TextView>(R.id.house_address_text)

    override fun bindTo(value: House, position: Int) {
        name.text = value.address
    }
}
