package com.eurekup.lunegate.ui.themes.viewholder

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.MultiTransformation
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.eurekup.lunegate.R
import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.ui.base.extensions.loadImage
import com.eurekup.lunegate.ui.base.extensions.setSafeOnClickListener
import com.gigigo.baserecycleradapter.viewholder.BaseViewHolder

class ThemeItemViewHolder(
    private val context: Context,
    parent: ViewGroup
) : BaseViewHolder<Atmosphere>(context, parent, R.layout.item_theme) {

    private val icon = itemView.findViewById<ImageView>(R.id.item_atmosphere_image)
    private val name = itemView.findViewById<TextView>(R.id.item_atmosphere_name)
    private val editButton = itemView.findViewById<TextView>(R.id.item_atmosphere_edit)
    private val inferiorView = itemView.findViewById<View>(R.id.item_inferior_view)

    override fun bindTo(value: Atmosphere, position: Int) {
        inferiorView.background.alpha = 150

        name.text = value.name
        loadImage(value.image)
        itemView.isClickable = false
        icon.isClickable = false
        editButton.setSafeOnClickListener {
            onClick(it)
        }
    }

    private fun loadImage(src: String) {
        Glide.with(context)
            .loadImage(src)
            .placeholder(R.drawable.ic_item_atmosphere_placeholder)// TODO
            .diskCacheStrategy(DiskCacheStrategy.NONE)
            .error(R.drawable.ic_item_atmosphere_placeholder)
            .transform(MultiTransformation(CenterCrop(), RoundedCorners(IMAGE_RADIUS)))
            .into(icon)
    }

    companion object {
        const val IMAGE_RADIUS = 40
    }
}
