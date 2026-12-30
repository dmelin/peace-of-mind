package com.peaceofmind.app

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.widget.ImageView
import java.io.File

/** The backgrounds of the Peace Of Mind home screen: built-in ones, or the user's own photo. */
enum class Wallpaper(val title: Int, val drawable: Int) {
    CALM(R.string.wallpaper_calm, R.drawable.wallpaper),
    DUSK(R.string.wallpaper_dusk, R.drawable.wallpaper_dusk),
    NIGHT(R.string.wallpaper_night, R.drawable.wallpaper_night),
    PHOTO(R.string.wallpaper_photo, R.drawable.wallpaper_night);

    fun showIn(view: ImageView) {
        view.setBackgroundResource(drawable)
        val photo = photoFile(view.context)
        view.setImageBitmap(
            if (this == PHOTO && photo.exists()) BitmapFactory.decodeFile(photo.path) else null
        )
    }

    companion object {
        fun photoFile(context: Context) = File(context.filesDir, "wallpaper.jpg")

        /** Keeps a screen-sized copy, so it stays even if the original is moved or deleted. */
        fun savePhoto(context: Context, uri: Uri) {
            val screen = context.resources.displayMetrics
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val scale = maxOf(
                    screen.widthPixels.toFloat() / info.size.width,
                    screen.heightPixels.toFloat() / info.size.height
                ).coerceAtMost(1f)
                decoder.setTargetSize(
                    (info.size.width * scale).toInt().coerceAtLeast(1),
                    (info.size.height * scale).toInt().coerceAtLeast(1)
                )
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
            photoFile(context).outputStream().use {
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, it)
            }
        }
    }
}
