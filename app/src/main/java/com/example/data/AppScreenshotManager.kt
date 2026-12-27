package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Offline manager for user-imported app workflow screenshots (supports 10–30 images).
 * Persists images inside `filesDir/app_screenshots/` with deterministic ordering in `order.txt`.
 * Zero extra permissions required — works directly with Android Photo Picker URIs.
 */
object AppScreenshotManager {

    const val MAX_APP_SCREENSHOTS = 30
    private const val DIR_NAME = "app_screenshots"
    private const val ORDER_FILE = "order.txt"
    private const val MAX_DIM_PX = 1440

    @Volatile
    private var versionCounter: Int = 1

    private val lock = Any()
    private val orderedIds = mutableListOf<String>()
    private var initializedForPath: String? = null
    private var cacheDirRef: File? = null

    private val bitmapCache = object : LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun currentVersion(): Int = versionCounter

    private fun ensureDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun ensureInitialized(context: Context) {
        val dir = ensureDir(context)
        synchronized(lock) {
            if (initializedForPath == dir.absolutePath) return
            cacheDirRef = dir
            orderedIds.clear()
            val orderFile = File(dir, ORDER_FILE)
            if (orderFile.exists()) {
                val lines = runCatching { orderFile.readLines(Charsets.UTF_8) }.getOrDefault(emptyList())
                lines.map { it.trim() }
                    .filter { it.isNotEmpty() && File(dir, "$it.jpg").exists() }
                    .distinct()
                    .forEach { orderedIds.add(it) }
            }
            // Pick up any orphaned image files not listed in order.txt
            dir.listFiles { f -> f.isFile && f.extension.equals("jpg", true) }
                ?.sortedBy { it.name }
                ?.forEach { f ->
                    val id = f.nameWithoutExtension
                    if (!orderedIds.contains(id)) orderedIds.add(id)
                }
            persistOrderLocked(dir)
            initializedForPath = dir.absolutePath
            versionCounter++
        }
    }

    private fun persistOrderLocked(dir: File) {
        runCatching {
            val target = File(dir, ORDER_FILE)
            val tmp = File(dir, "$ORDER_FILE.tmp")
            tmp.writeText(orderedIds.joinToString("\n"), Charsets.UTF_8)
            if (target.exists()) target.delete()
            if (!tmp.renameTo(target)) {
                target.writeText(orderedIds.joinToString("\n"), Charsets.UTF_8)
                tmp.delete()
            }
        }
    }

    fun listIds(context: Context): List<String> {
        ensureInitialized(context)
        synchronized(lock) { return orderedIds.toList() }
    }

    fun count(context: Context): Int = listIds(context).size

    suspend fun addImages(context: Context, uris: List<Uri>): Int = withContext(Dispatchers.IO) {
        if (uris.isEmpty()) return@withContext 0
        ensureInitialized(context)
        val dir = ensureDir(context)
        val resolver = context.applicationContext.contentResolver
        var added = 0
        for (uri in uris) {
            val remaining = synchronized(lock) { MAX_APP_SCREENSHOTS - orderedIds.size }
            if (remaining <= 0) break
            val decoded = decodeSampledBitmap(resolver, uri, MAX_DIM_PX) ?: continue
            val id = "shot_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            val target = File(dir, "$id.jpg")
            val saved = runCatching {
                FileOutputStream(target).use { out ->
                    decoded.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                true
            }.getOrDefault(false)
            if (saved) {
                synchronized(lock) {
                    orderedIds.add(id)
                    bitmapCache.put(id, decoded)
                    persistOrderLocked(dir)
                    versionCounter++
                }
                added++
            } else {
                runCatching { decoded.recycle() }
            }
        }
        added
    }

    fun move(context: Context, id: String, delta: Int): List<String> {
        ensureInitialized(context)
        val dir = ensureDir(context)
        synchronized(lock) {
            val idx = orderedIds.indexOf(id)
            if (idx >= 0) {
                val newIdx = (idx + delta).coerceIn(0, orderedIds.lastIndex)
                if (newIdx != idx) {
                    val item = orderedIds.removeAt(idx)
                    orderedIds.add(newIdx, item)
                    persistOrderLocked(dir)
                    versionCounter++
                }
            }
            return orderedIds.toList()
        }
    }

    fun remove(context: Context, id: String): List<String> {
        ensureInitialized(context)
        val dir = ensureDir(context)
        synchronized(lock) {
            orderedIds.remove(id)
            bitmapCache.remove(id)
            runCatching { File(dir, "$id.jpg").delete() }
            persistOrderLocked(dir)
            versionCounter++
            return orderedIds.toList()
        }
    }

    fun clearAll(context: Context) {
        ensureInitialized(context)
        val dir = ensureDir(context)
        synchronized(lock) {
            orderedIds.forEach { id ->
                bitmapCache.remove(id)
                runCatching { File(dir, "$id.jpg").delete() }
            }
            orderedIds.clear()
            persistOrderLocked(dir)
            versionCounter++
        }
    }

    /**
     * Thread-safe bitmap lookup by screenshot ID (used by SlideCanvasRenderer during preview & export).
     * Requires prior call to [ensureInitialized] or accepts cached dir reference.
     */
    fun getBitmap(idOrKey: String, context: Context? = null): Bitmap? {
        if (idOrKey.isBlank()) return null
        if (context != null) ensureInitialized(context)
        val key = idOrKey.trim()
        bitmapCache.get(key)?.takeIf { !it.isRecycled }?.let { return it }
        val dir = cacheDirRef ?: context?.let { ensureDir(it) } ?: return null
        val file = File(dir, "$key.jpg").takeIf { it.exists() }
            ?: File(dir, key).takeIf { it.exists() && it.isFile }
            ?: return null
        val bmp = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull() ?: return null
        synchronized(lock) { bitmapCache.put(key, bmp) }
        return bmp
    }

    fun getBitmapAt(index: Int, context: Context? = null): Bitmap? {
        if (context != null) ensureInitialized(context)
        val id = synchronized(lock) {
            if (orderedIds.isEmpty()) return null
            val safeIdx = ((index % orderedIds.size) + orderedIds.size) % orderedIds.size
            orderedIds[safeIdx]
        }
        return getBitmap(id, context)
    }

    fun getIdAt(index: Int, context: Context? = null): String? {
        if (context != null) ensureInitialized(context)
        return synchronized(lock) {
            if (orderedIds.isEmpty()) null
            else orderedIds[((index % orderedIds.size) + orderedIds.size) % orderedIds.size]
        }
    }

    private fun decodeSampledBitmap(
        resolver: android.content.ContentResolver,
        uri: Uri,
        maxDim: Int
    ): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
            var inSample = 1
            val longest = maxOf(bounds.outWidth, bounds.outHeight)
            while (longest / (inSample * 2) >= maxDim) inSample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = inSample }
            val raw = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
                ?: return@runCatching null
            val scale = maxDim.toFloat() / maxOf(raw.width, raw.height).toFloat()
            if (scale < 0.98f) {
                val targetW = (raw.width * scale).toInt().coerceAtLeast(1)
                val targetH = (raw.height * scale).toInt().coerceAtLeast(1)
                val scaled = Bitmap.createScaledBitmap(raw, targetW, targetH, true)
                if (scaled != raw) raw.recycle()
                scaled
            } else {
                raw
            }
        }.getOrNull()
    }
}
