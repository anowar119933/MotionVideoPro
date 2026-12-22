package com.example.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * Lightweight, privacy-friendly Firebase Analytics wrapper.
 * - Zero login / zero registration required
 * - Zero Firestore / database reads or writes (100% free Spark tier)
 * - Tracks live active visitors (Realtime dashboard), first_open installs,
 *   tab screen views, script-to-slide generations, and MP4 video exports.
 */
object AppAnalyticsTracker {

    @Volatile
    private var analytics: FirebaseAnalytics? = null

    fun init(context: Context) {
        if (analytics != null) return
        runCatching {
            val instance = FirebaseAnalytics.getInstance(context.applicationContext)
            instance.setAnalyticsCollectionEnabled(true)
            analytics = instance
        }
    }

    fun logAppOpen() {
        runCatching {
            analytics?.logEvent(FirebaseAnalytics.Event.APP_OPEN, null)
        }
    }

    fun logScreenView(screenName: String) {
        runCatching {
            val params = Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
                putString(FirebaseAnalytics.Param.SCREEN_CLASS, "MainActivity")
            }
            analytics?.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params)
        }
    }

    fun logSlidesGenerated(slideCount: Int) {
        runCatching {
            val params = Bundle().apply {
                putLong("slide_count", slideCount.toLong())
            }
            analytics?.logEvent("slides_generated", params)
        }
    }

    fun logExportStarted(aspectRatio: String, quality: String, fps: Int, includesAudio: Boolean) {
        runCatching {
            val params = Bundle().apply {
                putString("aspect_ratio", aspectRatio)
                putString("quality", quality)
                putLong("fps", fps.toLong())
                putString("mode", if (includesAudio) "video_audio" else "video_only")
            }
            analytics?.logEvent("video_export_started", params)
        }
    }

    fun logExportCompleted(aspectRatio: String, codec: String, includesAudio: Boolean) {
        runCatching {
            val params = Bundle().apply {
                putString("aspect_ratio", aspectRatio)
                putString("codec", codec)
                putString("mode", if (includesAudio) "video_audio" else "video_only")
            }
            analytics?.logEvent("video_export_completed", params)
        }
    }
}
