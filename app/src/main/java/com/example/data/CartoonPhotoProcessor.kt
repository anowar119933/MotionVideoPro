package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.annotation.DrawableRes
import com.example.R
import java.util.ArrayDeque
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class CartoonStyle(val key: String, val labelBn: String) {
    CARTOON_2D("cartoon_2d", "কার্টুন ২ডি"),
    COMIC_BOLD("comic_bold", "বোল্ড কমিক"),
    ORIGINAL_CUTOUT("cutout", "মূল ছবি")
}

data class CartoonProcessOptions(
    val style: CartoonStyle = CartoonStyle.CARTOON_2D,
    val removeBackground: Boolean = true,
    val bgTolerance: Int = 34,
    val inkStrength: Float = 0.72f
)

data class FamilyCartoonPreset(
    val id: String,
    val labelBn: String,
    val suggestedRoleId: String,
    @param:DrawableRes val drawableRes: Int
)

object FamilyCartoonPresets {
    val ALL: List<FamilyCartoonPreset> = listOf(
        FamilyCartoonPreset("grandpa", "দাদা (পাঞ্জাবি)", "grandfather", R.drawable.ic_family_grandpa),
        FamilyCartoonPreset("father", "বাবা (নীল শার্ট)", "father", R.drawable.ic_family_father),
        FamilyCartoonPreset("young_navy", "বড় ভাই (নেভি শার্ট)", "elder_son", R.drawable.ic_family_young_navy),
        FamilyCartoonPreset("young_green", "ভাই (সবুজ পোলো)", "businessman", R.drawable.ic_family_young_green),
        FamilyCartoonPreset("teen_hoodie", "কিশোর (হুডি)", "young_son_struggling", R.drawable.ic_family_teen_hoodie),
        FamilyCartoonPreset("boy_stripe", "ছেলে (স্ট্রাইপ পোলো)", "boy", R.drawable.ic_family_boy_stripe),
        FamilyCartoonPreset("little_boy", "ছোট ছেলে (পিংক ভেস্ট)", "baby_child", R.drawable.ic_family_little_boy)
    )
}

/**
 * 100% offline on-device photo-to-cartoon cutout processor:
 * - Decodes gallery photos respecting EXIF orientation.
 * - Smart border flood-fill background removal (white, light gray, or solid studio walls).
 * - Fast bilateral-inspired smoothing + cel-shaded color quantization + saturation boost + Sobel ink outlines.
 * - Trims transparent margins so characters stand grounded cleanly on the video canvas.
 */
object CartoonPhotoProcessor {

    fun decodeScaled(context: Context, uri: Uri, maxDimPx: Int = 896): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: return null

            var sample = 1
            val maxSide = max(bounds.outWidth, bounds.outHeight)
            while (maxSide / sample > maxDimPx * 2) {
                sample *= 2
            }

            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            } ?: return null

            val rotationDeg = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val exif = ExifInterface(stream)
                    when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                } ?: 0f
            }.getOrDefault(0f)

            val oriented = if (rotationDeg != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDeg) }
                Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else decoded

            val curMax = max(oriented.width, oriented.height)
            if (curMax > maxDimPx) {
                val scale = maxDimPx.toFloat() / curMax.toFloat()
                val nw = (oriented.width * scale).roundToInt().coerceAtLeast(1)
                val nh = (oriented.height * scale).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(oriented, nw, nh, true).also {
                    if (it !== oriented) oriented.recycle()
                }
            } else oriented
        }.getOrNull()
    }

    fun process(source: Bitmap, options: CartoonProcessOptions): Bitmap {
        val w = source.width
        val h = source.height
        val total = w * h
        if (w <= 2 || h <= 2) return source.copy(Bitmap.Config.ARGB_8888, false)

        val pixels = IntArray(total)
        source.getPixels(pixels, 0, w, 0, 0, w, h)

        val maskBg = if (options.removeBackground) {
            detectBorderBackground(pixels, w, h, options.bgTolerance.coerceIn(10, 95))
        } else {
            BooleanArray(total)
        }

        val styled = when (options.style) {
            CartoonStyle.ORIGINAL_CUTOUT -> pixels.copyOf()
            CartoonStyle.CARTOON_2D -> applyCartoonStylize(
                pixels = pixels,
                w = w,
                h = h,
                maskBg = maskBg,
                levels = 7,
                satBoost = 1.24f,
                contrast = 1.08f,
                inkThreshold = 46f,
                inkStrength = options.inkStrength
            )
            CartoonStyle.COMIC_BOLD -> applyCartoonStylize(
                pixels = pixels,
                w = w,
                h = h,
                maskBg = maskBg,
                levels = 5,
                satBoost = 1.38f,
                contrast = 1.15f,
                inkThreshold = 34f,
                inkStrength = (options.inkStrength * 1.18f).coerceAtMost(1f)
            )
        }

        // Apply transparency + subtle 1px fringe softening on edges against background
        if (options.removeBackground) {
            for (y in 0 until h) {
                val rowOff = y * w
                for (x in 0 until w) {
                    val idx = rowOff + x
                    if (maskBg[idx]) {
                        styled[idx] = Color.TRANSPARENT
                    } else {
                        val c = styled[idx]
                        val a = Color.alpha(c)
                        if (a == 0) continue
                        val nearBg = (x > 0 && maskBg[idx - 1]) ||
                            (x < w - 1 && maskBg[idx + 1]) ||
                            (y > 0 && maskBg[idx - w]) ||
                            (y < h - 1 && maskBg[idx + w])
                        if (nearBg) {
                            val r = Color.red(c)
                            val g = Color.green(c)
                            val b = Color.blue(c)
                            val spread = max(r, max(g, b)) - min(r, min(g, b))
                            if (r > 215 && g > 215 && b > 215 && spread < 28) {
                                val lum = (r + g + b) / 3f
                                val na = ((252f - lum) * 5.2f).toInt().coerceIn(0, 220)
                                styled[idx] = Color.argb(na, r, g, b)
                            }
                        }
                    }
                }
            }
        }

        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(styled, 0, w, 0, 0, w, h)
        return if (options.removeBackground) trimTransparent(out, pad = 6) else out
    }

    private fun detectBorderBackground(pixels: IntArray, w: Int, h: Int, tolerance: Int): BooleanArray {
        val total = w * h
        val bg = BooleanArray(total)

        // Collect border color seeds from corners & evenly spaced top/side edge points
        val seedSamples = ArrayList<Int>(48)
        val stepX = max(1, w / 10)
        val stepY = max(1, h / 12)
        for (x in 0 until w step stepX) {
            seedSamples.add(pixels[x])
        }
        for (y in 0 until h step stepY) {
            seedSamples.add(pixels[y * w])
            seedSamples.add(pixels[y * w + (w - 1)])
        }

        // Average seed color (using corner bias so uniform white/studio walls match cleanly)
        var sr = 0L
        var sg = 0L
        var sb = 0L
        var count = 0
        for (p in seedSamples) {
            if (Color.alpha(p) < 128) continue
            sr += Color.red(p)
            sg += Color.green(p)
            sb += Color.blue(p)
            count++
        }
        val refR = if (count > 0) (sr / count).toInt() else 255
        val refG = if (count > 0) (sg / count).toInt() else 255
        val refB = if (count > 0) (sb / count).toInt() else 255
        val tolSq = tolerance * tolerance * 3

        fun isBgPixel(c: Int): Boolean {
            if (Color.alpha(c) < 35) return true
            val dr = Color.red(c) - refR
            val dg = Color.green(c) - refG
            val db = Color.blue(c) - refB
            if (dr * dr + dg * dg + db * db <= tolSq) return true
            // Also catch clean pure-white pixels on studio portraits even if edge average is light gray
            val r = Color.red(c)
            val g = Color.green(c)
            val b = Color.blue(c)
            val spread = max(r, max(g, b)) - min(r, min(g, b))
            val refIsBright = (refR + refG + refB) > 600
            return refIsBright && r >= 235 && g >= 235 && b >= 235 && spread <= 22
        }

        val queue = ArrayDeque<Int>()
        fun tryEnqueue(idx: Int) {
            if (!bg[idx] && isBgPixel(pixels[idx])) {
                bg[idx] = true
                queue.addLast(idx)
            }
        }

        for (x in 0 until w) {
            tryEnqueue(x)
            tryEnqueue((h - 1) * w + x)
        }
        for (y in 0 until h) {
            tryEnqueue(y * w)
            tryEnqueue(y * w + (w - 1))
        }

        while (queue.isNotEmpty()) {
            val idx = queue.removeFirst()
            val x = idx % w
            val y = idx / w
            if (x > 0) tryEnqueue(idx - 1)
            if (x < w - 1) tryEnqueue(idx + 1)
            if (y > 0) tryEnqueue(idx - w)
            if (y < h - 1) tryEnqueue(idx + w)
        }

        return bg
    }

    private fun applyCartoonStylize(
        pixels: IntArray,
        w: Int,
        h: Int,
        maskBg: BooleanArray,
        levels: Int,
        satBoost: Float,
        contrast: Float,
        inkThreshold: Float,
        inkStrength: Float
    ): IntArray {
        val total = w * h
        val smoothed = IntArray(total)
        val lum = FloatArray(total)

        // Pass 1: Fast edge-preserving 3x3 cross/neighbor similarity smooth
        for (y in 0 until h) {
            val rowOff = y * w
            for (x in 0 until w) {
                val idx = rowOff + x
                val c = pixels[idx]
                if (maskBg[idx] || Color.alpha(c) < 16) {
                    smoothed[idx] = c
                    lum[idx] = 255f
                    continue
                }
                val r0 = Color.red(c)
                val g0 = Color.green(c)
                val b0 = Color.blue(c)
                var accR = r0 * 2
                var accG = g0 * 2
                var accB = b0 * 2
                var wt = 2

                val rMin = max(0, y - 2)
                val rMax = min(h - 1, y + 2)
                val cMin = max(0, x - 2)
                val cMax = min(w - 1, x + 2)
                val step = 2
                var ny = rMin
                while (ny <= rMax) {
                    var nx = cMin
                    while (nx <= cMax) {
                        val nIdx = ny * w + nx
                        if (!maskBg[nIdx]) {
                            val nc = pixels[nIdx]
                            val nr = Color.red(nc)
                            val ng = Color.green(nc)
                            val nb = Color.blue(nc)
                            val diff = abs(nr - r0) + abs(ng - g0) + abs(nb - b0)
                            if (diff < 68) {
                                val wFactor = if (diff < 26) 2 else 1
                                accR += nr * wFactor
                                accG += ng * wFactor
                                accB += nb * wFactor
                                wt += wFactor
                            }
                        }
                        nx += step
                    }
                    ny += step
                }

                val sr = accR / wt
                val sg = accG / wt
                val sb = accB / wt
                smoothed[idx] = Color.argb(Color.alpha(c), sr, sg, sb)
                lum[idx] = 0.299f * sr + 0.587f * sg + 0.114f * sb
            }
        }

        // Pass 2: Cel-shading quantization + saturation/contrast boost + Sobel ink contours
        val out = IntArray(total)
        val hsv = FloatArray(3)
        val qStep = 255f / (levels - 1).coerceAtLeast(1)

        for (y in 0 until h) {
            val rowOff = y * w
            for (x in 0 until w) {
                val idx = rowOff + x
                val c = smoothed[idx]
                if (maskBg[idx] || Color.alpha(c) < 16) {
                    out[idx] = Color.TRANSPARENT
                    continue
                }

                val r = Color.red(c)
                val g = Color.green(c)
                val b = Color.blue(c)
                Color.RGBToHSV(r, g, b, hsv)
                hsv[1] = (hsv[1] * satBoost).coerceIn(0f, 1f)
                // Soft cel-shading quantization on brightness channel only (keeps skin hues natural!)
                val qv = ((hsv[2] * 255f) / qStep).roundToInt() * qStep / 255f
                val blendedV = qv * 0.58f + hsv[2] * 0.42f
                hsv[2] = (((blendedV - 0.5f) * contrast) + 0.5f).coerceIn(0f, 1f)
                val cel = Color.HSVToColor(Color.alpha(c), hsv)

                var er = Color.red(cel)
                var eg = Color.green(cel)
                var eb = Color.blue(cel)

                if (inkStrength > 0.05f && x in 1 until (w - 1) && y in 1 until (h - 1)) {
                    val tl = lum[idx - w - 1]
                    val tc = lum[idx - w]
                    val tr = lum[idx - w + 1]
                    val ml = lum[idx - 1]
                    val mr = lum[idx + 1]
                    val bl = lum[idx + w - 1]
                    val bc = lum[idx + w]
                    val br = lum[idx + w + 1]
                    val gx = -tl + tr - 2f * ml + 2f * mr - bl + br
                    val gy = -tl - 2f * tc - tr + bl + 2f * bc + br
                    val mag = sqrt(gx * gx + gy * gy)
                    if (mag > inkThreshold) {
                        val edgeAlpha = (((mag - inkThreshold) / 140f) * inkStrength).coerceIn(0f, 0.92f)
                        val inv = 1f - edgeAlpha
                        // Warm dark ink (#1C1612)
                        er = (er * inv + 28f * edgeAlpha).toInt().coerceIn(0, 255)
                        eg = (eg * inv + 22f * edgeAlpha).toInt().coerceIn(0, 255)
                        eb = (eb * inv + 18f * edgeAlpha).toInt().coerceIn(0, 255)
                    }
                }
                out[idx] = Color.argb(Color.alpha(c), er, eg, eb)
            }
        }
        return out
    }

    private fun trimTransparent(bitmap: Bitmap, pad: Int = 6): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val row = IntArray(w)
        var minX = w
        var maxX = -1
        var minY = h
        var maxY = -1
        for (y in 0 until h) {
            bitmap.getPixels(row, 0, w, 0, y, w, 1)
            for (x in 0 until w) {
                if (Color.alpha(row[x]) > 20) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        if (maxX <= minX || maxY <= minY) return bitmap
        val left = (minX - pad).coerceAtLeast(0)
        val top = (minY - pad).coerceAtLeast(0)
        val right = (maxX + pad + 1).coerceAtMost(w)
        val bottom = (maxY + pad + 1).coerceAtMost(h)
        val cropped = Bitmap.createBitmap(bitmap, left, top, right - left, bottom - top)
        if (cropped !== bitmap) bitmap.recycle()
        return cropped
    }
}
