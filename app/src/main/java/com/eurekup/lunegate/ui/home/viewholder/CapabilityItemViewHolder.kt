package com.eurekup.lunegate.ui.home.viewholder

import android.content.Context
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.eurekup.lunegate.R
import com.eurekup.lunegate.domain.model.Capability
import com.eurekup.lunegate.domain.model.CapabilityItem
import com.eurekup.lunegate.domain.model.Status
import com.eurekup.lunegate.ui.base.extensions.capitalize
import com.gigigo.baserecycleradapter.viewholder.BaseViewHolder

class CapabilityItemViewHolder(
    private val context: Context,
    parent: ViewGroup
) : BaseViewHolder<CapabilityItem>(context, parent, R.layout.item_capability) {

    private val icon = itemView.findViewById<ImageView>(R.id.item_capability_icon)
    private val name = itemView.findViewById<TextView>(R.id.item_capability_text)

    override fun bindTo(value: CapabilityItem, position: Int) {
        transitionNames(value)

        val (image, text) = when (value.capability) {
            Capability.BLIND -> {
                val icon = when (value.status) {
                    Status.UP -> R.drawable.ic_blind_up
                    Status.MOVING_UP -> R.drawable.ic_blind_up
                    Status.DOWN -> R.drawable.ic_blind_down
                    Status.MOVING_DOWN -> R.drawable.ic_blind_down
                    Status.STOP -> R.drawable.ic_blind
                    else -> R.drawable.ic_blind_down
                }
                Pair(icon, R.string.blind)
            }
            Capability.SECURE -> {
                icon.isActivated = value.active ?: false
                Pair(R.drawable.ic_security, R.string.secure)
            }
            Capability.HEATING -> {
                icon.isActivated = value.active ?: false
                Pair(R.drawable.ic_heater, R.string.heating)
            }
            Capability.COOLER -> {
                icon.isActivated = value.active ?: false
                Pair(R.drawable.ic_cooler, R.string.cooler)
            }
            Capability.NONE -> Pair(-1, -1)
        }
        icon.setImageResource(image)
        name.text = context.resources.getString(text).capitalize()
    }

    private fun transitionNames(value: CapabilityItem) {
        val (image, text) = when (value.capability) {
            Capability.BLIND -> Pair(
                context.getString(R.string.transition_item_blind_capability_icon),
                context.getString(R.string.transition_item_blind_capability_text)
            )
            Capability.SECURE -> Pair(
                context.getString(R.string.transition_item_secure_capability_icon),
                context.getString(R.string.transition_item_secure_capability_text)
            )
            Capability.HEATING -> Pair(
                context.getString(R.string.transition_item_heater_capability_icon),
                context.getString(R.string.transition_item_heater_capability_text)
            )
            Capability.COOLER -> Pair(
                context.getString(R.string.transition_item_cooler_capability_icon),
                context.getString(R.string.transition_item_cooler_capability_text)
            )
            Capability.NONE -> Pair("", "")
        }

        icon.transitionName = image
        name.transitionName = text
    }
}
