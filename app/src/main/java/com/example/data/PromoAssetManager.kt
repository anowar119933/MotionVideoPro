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
    @Volatile private var versionCounter: Int = 0

    fun currentVersion(): Int = versionCounter

    private fun assetFile(context: Context, name: String): File {
        val dir = File(context.filesDir, DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return File(dir, name)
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
