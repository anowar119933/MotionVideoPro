package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.text.TextPaint
import com.example.data.EmojiIconDatabase
import com.example.data.MotionSlide
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

/**
 * Force-Visible Motion Icons & Emoji Cluster Engine.
 * Guarantees every 3–5s slide extracts keywords across all 13 Unicode emoji categories
 * and visibly renders 2 to 4 large, animated vector/emoji badges inside the Visual/Character Zone
 * with live keyframe physics (`popBounce`, `floatBob`, `pulseGlow`, `flyIn`) — NEVER empty!
 */
object MotionIconOverlay {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val emojiPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }

    private val keywordEmojiMap: List<Pair<List<String>, String>> = listOf(
        listOf("টাকা", "বিকাশ", "নগদ", "রকেট", "ব্যাংক", "ক্যাশ", "পেমেন্ট", "বেতন", "bkash", "nagad", "money", "taka", "cash", "bank", "loan") to "💸",
        listOf("ফোন", "কল", "মোবাইল", "নাম্বার", "ওটিপি", "হ্যালো", "phone", "call", "otp", "mobile", "number") to "📞",
        listOf("সতর্ক", "সাবধান", "বিপদ", "প্রতারণা", "ফাঁদ", "ভুয়া", "ভুয়া", "স্ক্যাম", "warning", "alert", "scam", "fraud", "danger") to "⚠️",
        listOf("হাসপাতাল", "ডাক্তার", "ওষুধ", "রোগী", "জ্বর", "স্বাস্থ্য", "অ্যাম্বুলেন্স", "doctor", "hospital", "health", "medicine") to "🏥",
        listOf("স্কুল", "কলেজ", "ছাত্র", "শিক্ষক", "বই", "পরীক্ষা", "school", "book", "student", "teacher", "exam") to "📚",
        listOf("ভোট", "নির্বাচন", "নেতা", "র্যালি", "মিছিল", "আইন", "vote", "election", "leader", "court", "law") to "🗳️",
        listOf("গাড়ি", "গাড়ি", "বাস", "ট্রেন", "মেট্রো", "রাস্তা", "বাইক", "রিকশা", "car", "bus", "train", "bike", "road") to "🚗",
        listOf("নদী", "নৌকা", "লঞ্চ", "বন্যা", "বৃষ্টি", "পানি", "river", "boat", "flood", "rain", "water") to "🚤",
        listOf("বিমান", "ফ্লাইট", "এয়ারপোর্ট", "বিদেশ", "ভিসা", "পাসপোর্ট", "plane", "flight", "airport", "visa", "passport") to "✈️",
        listOf("বাজার", "দোকান", "মুদি", "কেনাকাটা", "মাছ", "মাংস", "সবজি", "shop", "market", "grocery", "fish", "meat") to "🛒",
        listOf("চা", "নাস্তা", "খাবার", "ফল", "আম", "মিষ্টি", "ভাত", "tea", "food", "fruit", "mango", "sweet") to "🍵",
        listOf("মসজিদ", "নামাজ", "রমজান", "ঈদ", "আল্লাহ", "দোয়া", "mosque", "eid", "ramadan", "islam") to "🕌",
        listOf("পুলিশ", "সেনা", "র‍্যাব", "নিরাপত্তা", "গ্রেপ্তার", "মামলা", "police", "army", "security", "arrest") to "🚓",
        listOf("ক্রিকেট", "ফুটবল", "খেলা", "গোল", "স্টেডিয়াম", "cricket", "football", "sport", "match", "win") to "🏆",
        listOf("ইন্টারনেট", "ল্যাপটপ", "কম্পিউটার", "ওয়েবসাইট", "এআই", "ai", "app", "laptop", "computer", "internet", "online") to "💻",
        listOf("সঠিক", "সফল", "নিশ্চিত", "পাস", "ভালো", "অনুমোদন", "success", "verified", "approved", "right", "best") to "✅",
        listOf("ভুল", "নিষেধ", "বন্ধ", "বাতিল", "না", "প্রতারক", "wrong", "fake", "stop", "banned", "never") to "❌",
        listOf("গরু", "ছাগল", "পাখি", "কুকুর", "বিড়াল", "মাছ", "cow", "bird", "animal", "goat", "fish") to "🐄",
        listOf("ফুল", "গাছ", "ধান", "কৃষক", "পাহাড়", "সবুজ", "flower", "tree", "rice", "farmer", "nature", "green") to "🌾"
    )

    private val fallbackPool = listOf("✨", "💡", "📢", "⭐", "🎯", "🔥")

    /**
     * Resolves 2 to 4 unique, keyword-matched Unicode emojis for the slide (never empty).
     */
    fun resolveClusterItems(slide: MotionSlide, maxCount: Int = 4): List<String> {
        val result = LinkedHashSet<String>()
        if (slide.emoji.isNotBlank()) result.add(slide.emoji)
        slide.extraEmojis.forEach { if (it.isNotBlank()) result.add(it) }

        val lower = "${slide.text} ${slide.settingDetails}".lowercase()
        for ((keywords, em) in keywordEmojiMap) {
            if (result.size >= maxCount) break
            if (keywords.any { lower.contains(it) }) {
                result.add(em)
            }
        }

        if (result.size < maxCount) {
            val dbHits = EmojiIconDatabase.matchMultipleEmojis(lower, slide.emoji, limit = maxCount)
            for (em in dbHits) {
                if (result.size >= maxCount) break
                result.add(em)
            }
        }

        // Guarantee at least 3 lively visual motion icons on every slide
        var idx = slide.index.coerceAtLeast(0)
        while (result.size < 3 && result.size < maxCount) {
            result.add(fallbackPool[idx % fallbackPool.size])
            idx++
        }
        return result.take(maxCount)
    }

    /**
     * Draws 2–4 animated floating emoji/motion badges around the safe outer perimeter
     * of [zone] using continuous keyframe physics: popBounce, floatBob, pulseGlow, flyIn.
     * Avoids the center character faces and never overlaps the text panel.
     */
    fun drawAnimatedIconCluster(
        canvas: Canvas,
        zone: RectF,
        slide: MotionSlide,
        progress: Float,
        t: Float,
        beat: Float,
        skipTopLeft: Boolean = true,
        skipTopRight: Boolean = true
    ) {
        if (zone.width() < 80f || zone.height() < 80f) return
        val items = resolveClusterItems(slide, maxCount = 4)
        val minDim = min(zone.width(), zone.height())
        val baseR = (minDim * 0.082f).coerceIn(17f, 31f)

        // Perimeter anchor slots inside the Visual/Character Zone (clear of character center)
        val slots = buildList {
            add(Pair(zone.left + baseR + 10f, zone.bottom - baseR - 12f)) // bottom-left
            add(Pair(zone.right - baseR - 10f, zone.bottom - baseR - 12f)) // bottom-right
            add(Pair(zone.left + baseR + 12f, zone.centerY() - baseR * 0.3f)) // mid-left
            add(Pair(zone.right - baseR - 12f, zone.centerY() - baseR * 0.3f)) // mid-right
            if (!skipTopLeft) add(Pair(zone.left + baseR + 12f, zone.top + baseR + 12f))
            if (!skipTopRight) add(Pair(zone.right - baseR - 12f, zone.top + baseR + 12f))
        }

        val ringColors = intArrayOf(
            slide.theme.accentPrimaryHex,
            slide.theme.accentSecondaryHex,
            0xFFFACC15.toInt(),
            0xFF38BDF8.toInt()
        )

        canvas.save()
        canvas.clipRect(zone)
        items.forEachIndexed { i, emoji ->
            if (i >= slots.size) return@forEachIndexed
            val (ax, ay) = slots[i]

            // Staggered entrance physics
            val enterRaw = ((progress - i * 0.09f) / 0.24f).coerceIn(0f, 1f)
            val popBounce = easeOutBackOvershoot(enterRaw)

            // Continuous live motion physics per slot
            val mode = i % 4
            var ox = 0f
            var oy = 0f
            var scale = popBounce
            var tilt = 0f
            var showGlow = false

            when (mode) {
                0 -> { // popBounce + breathing beat pulse
                    scale = popBounce * (1f + 0.09f * abs(sin(t * 4.4f + i)) + beat * 0.08f)
                    oy = sin(t * 2.8f) * 3f
                }
                1 -> { // floatBob (vertical sine wave + gentle tilt)
                    oy = sin(t * 3.4f + 1.2f) * 7f
                    tilt = sin(t * 2.4f) * 8f
                }
                2 -> { // pulseGlow (neon halo + throb)
                    showGlow = true
                    scale = popBounce * (0.94f + 0.14f * (0.5f + 0.5f * sin(t * 5.2f + i)))
                }
                else -> { // flyIn (directional slide-in from nearest edge + drift)
                    val fromRight = ax > zone.centerX()
                    ox = (1f - enterRaw) * (if (fromRight) 52f else -52f) + sin(t * 2.6f) * 3f
                    oy = sin(t * 3.1f + 2f) * 5f
                }
            }

            canvas.save()
            canvas.translate(ax + ox, ay + oy)
            canvas.rotate(tilt)
            canvas.scale(scale.coerceAtLeast(0.05f), scale.coerceAtLeast(0.05f))

            if (showGlow) {
                val glowAlpha = (90 + 90 * abs(sin(t * 5f))).toInt()
                val rc = ringColors[i % ringColors.size]
                paint.color = Color.argb(glowAlpha, Color.red(rc), Color.green(rc), Color.blue(rc))
                canvas.drawCircle(0f, 0f, baseR * 1.38f, paint)
            }

            // Crisp translucent badge pill so emojis pop on ANY background
            paint.color = 0xCC0F172A.toInt()
            canvas.drawCircle(0f, 0f, baseR, paint)
            stroke.color = ringColors[i % ringColors.size]
            stroke.strokeWidth = 2.6f
            canvas.drawCircle(0f, 0f, baseR, stroke)

            emojiPaint.textSize = baseR * 1.12f
            canvas.drawText(emoji, 0f, baseR * 0.38f, emojiPaint)
            canvas.restore()
        }
        canvas.restore()
    }

    private fun easeOutBackOvershoot(x: Float): Float {
        if (x <= 0f) return 0f
        if (x >= 1f) return 1f
        val c1 = 1.70158f
        val c3 = c1 + 1f
        val p = x - 1f
        return 1f + c3 * p * p * p + c1 * p * p
    }
}
