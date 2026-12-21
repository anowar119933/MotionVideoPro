package com.example.graphics

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.max
import kotlin.math.min

/**
 * 100% Offline Studio Background Image Manager.
 * - Zero storage permissions required (reads from Android Photo Picker Uri).
 * - Scales & stores the user's chosen studio wallpaper inside `filesDir/custom_studio_bg.jpg`.
 * - Atomic version counter triggers instant live preview refresh & fresh cache bake on export.
 */
object StudioBackgroundManager {

    private const val FILE_NAME = "custom_studio_bg.jpg"
    private const val MAX_DIM_PX = 1440

    private val versionCounter = AtomicInteger(1)

    @Volatile
    private var cachedBitmap: Bitmap? = null

    @Volatile
    private var cachedVersion: Int = -1

    fun currentVersion(): Int = versionCounter.get()

    fun hasCustomBackground(context: Context): Boolean {
        val f = File(context.filesDir, FILE_NAME)
        return f.exists() && f.length() > 128L
    }

    /**
     * Non-blocking UI-thread-safe accessor returning the already-decoded background bitmap in O(1).
     */
    fun getCachedCustomBackground(): Bitmap? {
        val existing = cachedBitmap
        return if (existing != null && !existing.isRecycled) existing else null
    }

    suspend fun preloadCustomBackground(context: Context): Int = withContext(Dispatchers.IO) {
        loadCustomBackground(context.applicationContext)
        versionCounter.get()
    }

    @Synchronized
    fun loadCustomBackground(context: Context): Bitmap? {
        val curVer = versionCounter.get()
        val existing = cachedBitmap
        if (existing != null && !existing.isRecycled && cachedVersion == curVer) {
            return existing
        }
        val f = File(context.filesDir, FILE_NAME)
        if (!f.exists() || f.length() <= 128L) {
            cachedBitmap = null
            cachedVersion = curVer
            return null
        }
        val decoded = runCatching {
            val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
            BitmapFactory.decodeFile(f.absolutePath, opts)
        }.getOrNull()
        cachedBitmap = decoded
        cachedVersion = curVer
        return decoded
    }

    suspend fun saveCustomBackground(context: Context, uri: Uri): Result<Int> = withContext(Dispatchers.Default) {
        runCatching {
            val decoded = decodeSampledBitmap(context, uri, MAX_DIM_PX)
                ?: error("ব্যাকগ্রাউন্ড ইমেজ পড়া যায়নি। অন্য ছবি দিন।")

            val outFile = File(context.filesDir, FILE_NAME)
            val tmpFile = File(context.filesDir, "$FILE_NAME.tmp")
            FileOutputStream(tmpFile).use { fos ->
                decoded.compress(Bitmap.CompressFormat.JPEG, 92, fos)
                fos.flush()
            }
            if (outFile.exists()) outFile.delete()
            check(tmpFile.renameTo(outFile)) { "ব্যাকগ্রাউন্ড সংরক্ষণ করা যায়নি।" }

            val newVer = versionCounter.incrementAndGet()
            synchronized(this@StudioBackgroundManager) {
                cachedBitmap = decoded
                cachedVersion = newVer
            }
            newVer
        }
    }

    fun clearCustomBackground(context: Context): Int {
        val f = File(context.filesDir, FILE_NAME)
        if (f.exists()) f.delete()
        val newVer = versionCounter.incrementAndGet()
        synchronized(this) {
            cachedBitmap = null
            cachedVersion = newVer
        }
        return newVer
    }

    private fun decodeSampledBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        val largest = max(bounds.outWidth, bounds.outHeight)
        while (largest / sample > maxDim * 2) sample *= 2

        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val raw = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            ?: return null

        val scale = min(maxDim.toFloat() / raw.width.toFloat(), maxDim.toFloat() / raw.height.toFloat())
        return if (scale < 1f) {
            val nw = (raw.width * scale).toInt().coerceAtLeast(64)
            val nh = (raw.height * scale).toInt().coerceAtLeast(64)
            val scaled = Bitmap.createScaledBitmap(raw, nw, nh, true)
            if (scaled !== raw) raw.recycle()
            scaled
        } else {
            raw
        }
    }
}
