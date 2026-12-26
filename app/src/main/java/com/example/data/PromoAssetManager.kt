package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Zero-permission local asset manager for user-uploaded Commercial Ad images:
 * - Custom real Product Photo (from Android Photo Picker)
 * - Custom Company / Brand Logo (from Android Photo Picker)
 *
 * Persists scaled PNG/JPEG copies inside app-private `filesDir/promo_assets/` so they
 * work 100% offline in both live Compose preview and offline MP4 video export.
 */
object PromoAssetManager {
    private const val DIR_NAME = "promo_assets"
    private const val PRODUCT_FILE = "custom_product.png"
    private const val LOGO_FILE = "custom_brand_logo.png"

    @Volatile private var cachedProduct: Bitmap? = null
    @Volatile private var cachedLogo: Bitmap? = null
    private val fbImageLock = Any()
    private val cachedFbBitmaps = LinkedHashMap<String, Bitmap>()
    @Volatile private var fbOrderIds: List<String> = emptyList()
    @Volatile private var versionCounter: Int = 0
    private const val FB_ORDER_FILE = "fb_ad_order.txt"
    private const val MAX_FB_IMAGES = 6

    fun currentVersion(): Int = versionCounter

    private fun assetFile(context: Context, name: String): File {
        val dir = File(context.filesDir, DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return File(dir, name)
    }

    private fun fbImageFileName(id: String): String {
        val safe = id.replace(Regex("[^a-zA-Z0-9_-]"), "")
        return "fb_ad_product_$safe.png"
    }

    fun getFbAdImageIds(context: Context): List<String> {
        synchronized(fbImageLock) {
            if (fbOrderIds.isNotEmpty()) {
                return fbOrderIds.filter { assetFile(context, fbImageFileName(it)).exists() }
            }
            val orderFile = assetFile(context, FB_ORDER_FILE)
            if (!orderFile.exists()) return emptyList()
            val loaded = runCatching {
                orderFile.readLines().map { it.trim() }.filter { it.isNotEmpty() }
            }.getOrDefault(emptyList())
                .filter { assetFile(context, fbImageFileName(it)).exists() }
                .take(MAX_FB_IMAGES)
            fbOrderIds = loaded
            return loaded
        }
    }

    private fun persistFbOrderLocked(context: Context) {
        runCatching {
            assetFile(context, FB_ORDER_FILE).writeText(fbOrderIds.joinToString("\n"))
        }
    }

    fun getFbAdBitmap(context: Context?, id: String): Bitmap? {
        if (id.isBlank()) return null
        synchronized(fbImageLock) {
            cachedFbBitmaps[id]?.let { if (!it.isRecycled) return it }
        }
        val ctx = context ?: return null
        val file = assetFile(ctx, fbImageFileName(id))
        if (!file.exists()) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()?.also { bmp ->
            synchronized(fbImageLock) {
                cachedFbBitmaps[id] = bmp
            }
        }
    }

    fun getProductBitmapAt(context: Context?, index: Int): Bitmap? {
        if (index < 0) return getProductBitmap(context)
        val ctx = context ?: return synchronized(fbImageLock) {
            val id = fbOrderIds.getOrNull(index) ?: return@synchronized null
            cachedFbBitmaps[id]?.takeIf { !it.isRecycled }
        }
        val id = getFbAdImageIds(ctx).getOrNull(index) ?: return getProductBitmap(ctx)
        return getFbAdBitmap(ctx, id) ?: getProductBitmap(ctx)
    }

    suspend fun addFbAdImages(context: Context, uris: List<Uri>): List<String> = withContext(Dispatchers.IO) {
        val current = getFbAdImageIds(context).toMutableList()
        val room = (MAX_FB_IMAGES - current.size).coerceAtLeast(0)
        uris.take(room).forEachIndexed { idx, uri ->
            val id = "${System.currentTimeMillis()}_${idx}_${(100..999).random()}"
            val ok = saveScaledBitmap(context, uri, fbImageFileName(id), maxDim = 900) { bmp ->
                synchronized(fbImageLock) {
                    cachedFbBitmaps[id] = bmp
                }
            }
            if (ok) {
                current.add(id)
                // Mirror first uploaded photo into default single-product cache for backward compatibility
                if (current.size == 1) {
                    synchronized(fbImageLock) { cachedProduct = cachedFbBitmaps[id] }
                }
            }
        }
        synchronized(fbImageLock) {
            fbOrderIds = current.take(MAX_FB_IMAGES)
            persistFbOrderLocked(context)
        }
        versionCounter++
        current.take(MAX_FB_IMAGES)
    }

    fun reorderFbAdImages(context: Context, newOrderIds: List<String>) {
        synchronized(fbImageLock) {
            fbOrderIds = newOrderIds
                .filter { assetFile(context, fbImageFileName(it)).exists() }
                .distinct()
                .take(MAX_FB_IMAGES)
            persistFbOrderLocked(context)
            val firstId = fbOrderIds.firstOrNull()
            if (firstId != null) {
                cachedFbBitmaps[firstId]?.takeIf { !it.isRecycled }?.let { cachedProduct = it }
            }
        }
        versionCounter++
    }

    fun removeFbAdImage(context: Context, id: String): List<String> {
        runCatching { assetFile(context, fbImageFileName(id)).delete() }
        val updated = synchronized(fbImageLock) {
            cachedFbBitmaps.remove(id)
            fbOrderIds = fbOrderIds.filterNot { it == id }
            persistFbOrderLocked(context)
            fbOrderIds
        }
        versionCounter++
        return updated
    }

    fun clearAllFbAdImages(context: Context) {
        val ids = getFbAdImageIds(context)
        ids.forEach { runCatching { assetFile(context, fbImageFileName(it)).delete() } }
        runCatching { assetFile(context, FB_ORDER_FILE).delete() }
        synchronized(fbImageLock) {
            cachedFbBitmaps.clear()
            fbOrderIds = emptyList()
        }
        versionCounter++
    }

    fun getProductBitmap(context: Context? = null): Bitmap? {
        cachedProduct?.let { if (!it.isRecycled) return it }
        val ctx = context ?: return null
        val file = assetFile(ctx, PRODUCT_FILE)
        if (!file.exists()) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()?.also {
            cachedProduct = it
        }
    }

    fun getLogoBitmap(context: Context? = null): Bitmap? {
        cachedLogo?.let { if (!it.isRecycled) return it }
        val ctx = context ?: return null
        val file = assetFile(ctx, LOGO_FILE)
        if (!file.exists()) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()?.also {
            cachedLogo = it
        }
    }

    fun hasProductImage(context: Context): Boolean = assetFile(context, PRODUCT_FILE).exists()
    fun hasBrandLogo(context: Context): Boolean = assetFile(context, LOGO_FILE).exists()

    suspend fun saveProductImage(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        saveScaledBitmap(context, uri, PRODUCT_FILE, maxDim = 900) { bmp ->
            cachedProduct = bmp
        }
    }

    suspend fun saveBrandLogo(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        saveScaledBitmap(context, uri, LOGO_FILE, maxDim = 420) { bmp ->
            cachedLogo = bmp
        }
    }

    fun clearProductImage(context: Context) {
        runCatching { assetFile(context, PRODUCT_FILE).delete() }
        cachedProduct = null
        versionCounter++
    }

    fun clearBrandLogo(context: Context) {
        runCatching { assetFile(context, LOGO_FILE).delete() }
        cachedLogo = null
        versionCounter++
    }

    private fun saveScaledBitmap(
        context: Context,
        uri: Uri,
        fileName: String,
        maxDim: Int,
        assignCache: (Bitmap) -> Unit
    ): Boolean {
        return runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return false

            val scale = minOf(
                1f,
                maxDim.toFloat() / maxOf(raw.width, raw.height).coerceAtLeast(1).toFloat()
            )
            val targetW = (raw.width * scale).toInt().coerceAtLeast(1)
            val targetH = (raw.height * scale).toInt().coerceAtLeast(1)
            val scaled = if (scale < 0.99f) {
                Bitmap.createScaledBitmap(raw, targetW, targetH, true).also {
                    if (it !== raw) raw.recycle()
                }
            } else {
                raw
            }

            val dest = assetFile(context, fileName)
            FileOutputStream(dest).use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 92, out)
            }
            assignCache(scaled)
            versionCounter++
            true
        }.getOrDefault(false)
    }
}
