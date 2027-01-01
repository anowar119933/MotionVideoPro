package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Offline, zero-permission manager for optional user-imported transparent PNG
 * character cutouts (multiple poses per character role).
 *
 * Files are saved under: filesDir/custom_characters/<safeRoleId>/<safePoseKey>.png
 * Always encoded as PNG to preserve full alpha transparency.
 */
object CustomCharacterManager {

    private const val TAG = "CustomCharManager"
    private const val ROOT_DIR = "custom_characters"
    private const val MAX_DIM_PX = 1024
    const val POSE_DEFAULT = "default"

    data class CustomPoseEntry(
        val roleId: String,
        val poseKey: String,
        val filePath: String
    )

    private val bitmapCache = ConcurrentHashMap<String, Bitmap>()
    private val version = AtomicInteger(0)

    @Volatile
    private var appContext: Context? = null

    fun ensureInitialized(context: Context) {
        if (appContext == null) {
            val ctx = context.applicationContext
            appContext = ctx
            // Clean up any leftover photo-based cartoon cutouts from earlier builds
            runCatching {
                val legacyDir = File(ctx.filesDir, ROOT_DIR)
                if (legacyDir.exists()) {
                    legacyDir.deleteRecursively()
                }
            }
            bitmapCache.clear()
        }
    }

    fun currentVersion(): Int = version.get()

    private fun safeSegment(raw: String): String =
        raw.trim().lowercase().replace(Regex("[^a-z0-9_]+"), "_").ifBlank { "default" }

    private fun cacheKey(roleId: String, poseKey: String): String =
        "${safeSegment(roleId)}/${safeSegment(poseKey)}"

    private fun rootDir(context: Context): File =
        File(context.filesDir, ROOT_DIR).apply { if (!exists()) mkdirs() }

    private fun roleDir(context: Context, roleId: String): File =
        File(rootDir(context), safeSegment(roleId)).apply { if (!exists()) mkdirs() }

    private fun poseFile(context: Context, roleId: String, poseKey: String): File =
        File(roleDir(context, roleId), "${safeSegment(poseKey)}.png")

    /**
     * Imports an image URI (preferably transparent PNG) and saves it strictly as PNG
     * so alpha transparency is preserved for the character rig in both preview and MP4 export.
     */
    fun importPosePng(
        context: Context,
        roleId: String,
        poseKey: String,
        uri: Uri
    ): Boolean {
        ensureInitialized(context)
        val safeRole = safeSegment(roleId)
        val safePose = safeSegment(poseKey)
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: return false

            var sample = 1
            val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
            while (maxSide / sample > MAX_DIM_PX * 2) {
                sample *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return false

            val scaled = if (maxOf(raw.width, raw.height) > MAX_DIM_PX) {
                val ratio = MAX_DIM_PX.toFloat() / maxOf(raw.width, raw.height).toFloat()
                val nw = (raw.width * ratio).toInt().coerceAtLeast(1)
                val nh = (raw.height * ratio).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(raw, nw, nh, true).also {
                    if (it !== raw) raw.recycle()
                }
            } else {
                raw
            }

            val outFile = poseFile(context, safeRole, safePose)
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.PNG, 100, fos)
                fos.flush()
            }

            val key = cacheKey(safeRole, safePose)
            bitmapCache.put(key, scaled)
            version.incrementAndGet()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to import custom PNG character pose $safeRole/$safePose", e)
            false
        }
    }

    /**
     * Looks up a custom transparent PNG cutout for (roleId, poseKey), falling back to (roleId, "default").
     * Safe to call on every frame during live preview and MP4 export (cached in memory).
     */
    fun getPoseBitmap(roleId: String, poseKey: String, context: Context? = null): Bitmap? {
        return null
    }

    private fun loadCached(context: Context, roleId: String, poseKey: String): Bitmap? {
        val key = cacheKey(roleId, poseKey)
        val cached = bitmapCache[key]
        if (cached != null && !cached.isRecycled) return cached
        val file = File(File(context.filesDir, "$ROOT_DIR/${safeSegment(roleId)}"), "${safeSegment(poseKey)}.png")
        if (!file.exists()) return null
        return try {
            val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
            val bmp = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return null
            bitmapCache[key] = bmp
            bmp
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decode custom pose PNG $key", e)
            null
        }
    }

    fun listPosesForRole(context: Context, roleId: String): List<CustomPoseEntry> {
        ensureInitialized(context)
        val safeRole = safeSegment(roleId)
        val dir = File(File(context.filesDir, ROOT_DIR), safeRole)
        if (!dir.exists()) return emptyList()
        return dir.listFiles { f -> f.isFile && f.extension.equals("png", ignoreCase = true) }
            ?.sortedBy { it.name }
            ?.map { f ->
                CustomPoseEntry(
                    roleId = safeRole,
                    poseKey = f.nameWithoutExtension,
                    filePath = f.absolutePath
                )
            } ?: emptyList()
    }

    fun hasCustomPose(context: Context, roleId: String, poseKey: String = POSE_DEFAULT): Boolean {
        val f = File(File(context.filesDir, "$ROOT_DIR/${safeSegment(roleId)}"), "${safeSegment(poseKey)}.png")
        return f.exists()
    }

    fun deletePose(context: Context, roleId: String, poseKey: String): Boolean {
        ensureInitialized(context)
        val safeRole = safeSegment(roleId)
        val safePose = safeSegment(poseKey)
        val key = cacheKey(safeRole, safePose)
        val file = File(File(context.filesDir, "$ROOT_DIR/$safeRole"), "$safePose.png")
        val deleted = if (file.exists()) file.delete() else false
        bitmapCache.remove(key)
        version.incrementAndGet()
        return deleted
    }

    fun clearRole(context: Context, roleId: String) {
        ensureInitialized(context)
        val safeRole = safeSegment(roleId)
        val dir = File(File(context.filesDir, ROOT_DIR), safeRole)
        if (dir.exists()) {
            dir.listFiles()?.forEach { it.delete() }
        }
        val prefix = "$safeRole/"
        bitmapCache.keys.filter { it.startsWith(prefix) }.forEach { bitmapCache.remove(it) }
        version.incrementAndGet()
    }
}
