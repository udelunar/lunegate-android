package com.eurekup.lunegate.ui.base.extensions

import android.graphics.drawable.Drawable
import android.net.Uri
import android.widget.ImageView
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.RequestManager
import com.google.firebase.storage.FirebaseStorage

fun ImageView.blackAndWhite() {
    val matrix = android.graphics.ColorMatrix()
    matrix.setSaturation(0f)

    val filter = android.graphics.ColorMatrixColorFilter(matrix)
    this.colorFilter = filter
}

fun RequestManager.loadImage(src: String): RequestBuilder<Drawable> {
    val reference = if (src.startsWith("gs:")) {
        FirebaseStorage.getInstance().getReferenceFromUrl(src)
    } else {
        Uri.parse(src)
    }
    return load(reference)
}
