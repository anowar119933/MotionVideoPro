package com.example.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Lightweight, privacy-friendly Firebase Analytics wrapper.
 * - All binder/GMS initialization and event logging run strictly on Dispatchers.IO
 *   so MainActivity cold-start and first frame rendering (SurfaceSyncGroup) never stall.
 * - Zero login / zero registration required
 * - Zero Firestore / database reads or writes (100% free Spark tier)
 */
object AppAnalyticsTracker {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var analytics: FirebaseAnalytics? = null

    fun init(context: Context) {
        val ctx = context.applicationContext
        appContext = ctx
        if (analytics != null) return
        ioScope.launch {
            getOrInit(ctx)
        }
    }

    private fun getOrInit(ctx: Context): FirebaseAnalytics? {
        analytics?.let { return it }
        return synchronized(this) {
            analytics ?: runCatching {
                FirebaseAnalytics.getInstance(ctx).also { instance ->
                    instance.setAnalyticsCollectionEnabled(true)
                    analytics = instance
                }
            }.getOrNull()
        }
    }

    private fun dispatchEvent(name: String, params: Bundle? = null) {
        val ctx = appContext ?: return
        ioScope.launch {
            runCatching {
                getOrInit(ctx)?.logEvent(name, params)
            }
        }
    }

    fun logAppOpen() {
        dispatchEvent(FirebaseAnalytics.Event.APP_OPEN)
    }

    fun logScreenView(screenName: String) {
        val params = Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            putString(FirebaseAnalytics.Param.SCREEN_CLASS, "MainActivity")
        }
        dispatchEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params)
    }

    fun logSlidesGenerated(slideCount: Int) {
        val params = Bundle().apply {
            putLong("slide_count", slideCount.toLong())
        }
        dispatchEvent("slides_generated", params)
    }

    fun logExportStarted(aspectRatio: String, quality: String, fps: Int, includesAudio: Boolean) {
        val params = Bundle().apply {
            putString("aspect_ratio", aspectRatio)
            putString("quality", quality)
            putLong("fps", fps.toLong())
            putString("mode", if (includesAudio) "video_audio" else "video_only")
        }
        dispatchEvent("video_export_started", params)
    }

    fun logExportCompleted(aspectRatio: String, codec: String, includesAudio: Boolean) {
        val params = Bundle().apply {
            putString("aspect_ratio", aspectRatio)
            putString("codec", codec)
            putString("mode", if (includesAudio) "video_audio" else "video_only")
        }
        dispatchEvent("video_export_completed", params)
    }
}
