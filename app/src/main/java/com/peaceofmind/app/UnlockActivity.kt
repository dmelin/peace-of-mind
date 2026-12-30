package com.peaceofmind.app

import android.app.Activity
import android.hardware.biometrics.BiometricManager.Authenticators
import android.hardware.biometrics.BiometricPrompt
import android.os.Bundle
import android.os.CancellationSignal

/** Asks for the screen lock, and switches PoM off only if it is given. */
class UnlockActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) return
        if (!hasScreenLock(this)) return done(unlocked = true)

        BiometricPrompt.Builder(this)
            .setTitle(getString(R.string.unlock_title))
            .setAllowedAuthenticators(Authenticators.BIOMETRIC_WEAK or Authenticators.DEVICE_CREDENTIAL)
            .build()
            .authenticate(CancellationSignal(), mainExecutor, object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) =
                    done(unlocked = true)

                override fun onAuthenticationError(code: Int, message: CharSequence) = done(unlocked = false)
            })
    }

    private fun done(unlocked: Boolean) {
        // Refreshing also puts the widget's switch back if unlocking was cancelled.
        if (unlocked) setPom(this, false) else ToggleWidget.refresh(this)
        finish()
    }
}
