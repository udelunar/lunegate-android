package com.eurekup.lunegate.ui.home.viewholder

import android.content.Context
import android.view.ViewGroup
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.eurekup.lunegate.R
import com.eurekup.lunegate.domain.model.Atmosphere
import com.eurekup.lunegate.ui.base.extensions.loadImage
import com.gigigo.baserecycleradapter.viewholder.BaseViewHolder

class AtmosphereItemViewHolder(  // Las preview de los imagenes de la home
    private val context: Context,
    parent: ViewGroup
) : BaseViewHolder<Atmosphere>(context, parent, R.layout.item_atmosphere) {

    private val icon = itemView.findViewById<ImageView>(R.id.item_atmosphere_background)  // imagen preview
    private val check = itemView.findViewById<ImageView>(R.id.item_atmosphere_check)

    override fun bindTo(value: Atmosphere, position: Int) {
        check.isSelected = value.active
        loadImage(value.image)
    }

    private fun loadImage(src: String) {
        Glide.with(context)
            .loadImage(src)
            .diskCacheStrategy(DiskCacheStrategy.NONE)
            .placeholder(R.drawable.ic_item_atmosphere_placeholder)
            .error(R.drawable.ic_item_atmosphere_placeholder)
            .apply(RequestOptions.bitmapTransform(RoundedCorners(IMAGE_RADIUS)))
            .into(icon)
    }

    companion object {
        const val IMAGE_RADIUS = 40
    }
}
