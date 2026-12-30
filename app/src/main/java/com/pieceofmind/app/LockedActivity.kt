package com.pieceofmind.app

import android.app.Activity
import android.widget.Toast

/** A settings page: unavailable while PoM is on. */
abstract class LockedActivity : Activity() {

    override fun onResume() {
        super.onResume()
        if (Store(this).on) {
            Toast.makeText(this, R.string.settings_locked, Toast.LENGTH_SHORT).show()
            finish()
        } else {
            onUnlockedResume()
        }
    }

    protected open fun onUnlockedResume() = Unit
}
