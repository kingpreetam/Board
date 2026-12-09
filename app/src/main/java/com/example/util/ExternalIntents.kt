package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.widget.Toast

object ExternalIntents {

    const val DEVELOPER_NAME = "Preetam Badiger"
    const val INSTAGRAM_USERNAME = "king_preetam_45"
    const val INSTAGRAM_HANDLE = "@king_preetam_45"
    const val INSTAGRAM_PROFILE_URL = "https://www.instagram.com/king_preetam_45/"
    const val KSEAB_OFFICIAL_URL = "https://kseab.karnataka.gov.in/"
    const val KTBS_TEXTBOOK_URL = "https://ktbs.kar.nic.in/"
    const val DSERT_LBA_URL = "https://dsert.karnataka.gov.in/"

    /**
     * Opens @king_preetam_45 in the native Instagram Android app if installed;
     * otherwise opens https://www.instagram.com/king_preetam_45/ in the device browser.
     */
    fun openDeveloperInstagram(context: Context) {
        val appUri = Uri.parse("https://instagram.com/_u/$INSTAGRAM_USERNAME")
        val appIntent = Intent(Intent.ACTION_VIEW, appUri).apply {
            setPackage("com.instagram.android")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(appIntent)
            return
        } catch (_: ActivityNotFoundException) {
            // Instagram app is not installed; fall back to browser
        } catch (_: Throwable) {
            // Fallback to browser
        }

        openWebUrl(context, INSTAGRAM_PROFILE_URL)
    }

    fun openWebUrl(context: Context, url: String) {
        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(browserIntent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "No browser app found to open link.",
                Toast.LENGTH_SHORT
            ).show()
        } catch (_: Throwable) {
            Toast.makeText(
                context,
                "Unable to open link right now.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

object SoundFeedback {
    fun playCorrect(enabled: Boolean) {
        if (!enabled) return
        playTone(ToneGenerator.TONE_PROP_ACK, 120)
    }

    fun playIncorrect(enabled: Boolean) {
        if (!enabled) return
        playTone(ToneGenerator.TONE_PROP_NACK, 140)
    }

    private fun playTone(tone: Int, durationMs: Int) {
        try {
            val generator = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
            generator.startTone(tone, durationMs)
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                try {
                    generator.release()
                } catch (_: Throwable) {
                }
            }, (durationMs + 80).toLong())
        } catch (_: Throwable) {
            // Ignore audio hardware limitations cleanly
        }
    }
}
