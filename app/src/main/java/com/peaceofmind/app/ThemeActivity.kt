package com.peaceofmind.app

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast

/** Theme: the wallpaper of the Peace Of Mind home screen. */
class ThemeActivity : LockedActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.theme)
    }

    override fun onUnlockedResume() = render()

    private fun render() {
        val list = findViewById<LinearLayout>(R.id.wallpapers)
        list.removeAllViews()
        Wallpaper.values().forEach { wallpaper ->
            val row = layoutInflater.inflate(R.layout.wallpaper_row, list as ViewGroup, false)
            wallpaper.showIn(row.findViewById<ImageView>(R.id.preview))
            row.findViewById<TextView>(R.id.name).setText(wallpaper.title)
            row.findViewById<RadioButton>(R.id.selected).isChecked = Store(this).wallpaper == wallpaper
            row.setOnClickListener { pick(wallpaper) }
            list.addView(row)
        }
    }

    private fun pick(wallpaper: Wallpaper) {
        if (wallpaper == Wallpaper.PHOTO) {
            // The system picker hands over one image; no storage permission needed.
            startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), PICK_PHOTO)
        } else {
            Store(this).wallpaper = wallpaper
            render()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val uri = data?.data ?: return
        if (requestCode != PICK_PHOTO || resultCode != RESULT_OK) return
        try {
            Wallpaper.savePhoto(this, uri)
            Store(this).wallpaper = Wallpaper.PHOTO
        } catch (e: java.io.IOException) {
            Toast.makeText(this, R.string.photo_failed, Toast.LENGTH_SHORT).show()
        }
        render()
    }

    private companion object {
        const val PICK_PHOTO = 1
    }
}
