package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.SfxCueType
import kotlin.math.min

/**
 * Official-style high-resolution vector brand logos for all major social platforms,
 * drawn crisply on Canvas (works identically in Live Compose Preview AND offline MP4 Export).
 */
enum class SocialPlatform(
    val key: String,
    val displayName: String,
    val handle: String,
    val primaryColorHex: Int,
    val secondaryColorHex: Int,
    val keywords: List<String>
) {
    FACEBOOK(
        key = "facebook",
        displayName = "Facebook Page",
        handle = "@MotionVideoOfficial",
        primaryColorHex = 0xFF1877F2.toInt(),
        secondaryColorHex = 0xFF0C58BD.toInt(),
        keywords = listOf("ফেসবুক", "ফেইসবুক", "ফেসবুক পেজ", "পেইজ", "facebook", "fb page", "fb", "page")
    ),
    YOUTUBE(
        key = "youtube",
        displayName = "YouTube Channel",
        handle = "@MotionVideoPro",
        primaryColorHex = 0xFFFF0000.toInt(),
        secondaryColorHex = 0xFFB91C1C.toInt(),
        keywords = listOf("ইউটিউব", "চ্যানেল", "youtube", "yt", "channel", "shorts", "সাবস্ক্রাইব", "subscribe")
    ),
    TIKTOK(
        key = "tiktok",
        displayName = "TikTok Creator",
        handle = "@motionvideo.bd",
        primaryColorHex = 0xFF010101.toInt(),
        secondaryColorHex = 0xFFFE2C55.toInt(),
        keywords = listOf("টিকটক", "টিক টক", "tiktok", "tik tok", "reels", "রিলস")
    ),
    INSTAGRAM(
        key = "instagram",
        displayName = "Instagram",
        handle = "@motionvideo.pro",
        primaryColorHex = 0xFFE1306C.toInt(),
        secondaryColorHex = 0xFF833AB4.toInt(),
        keywords = listOf("ইনস্টাগ্রাম", "ইন্সটাগ্রাম", "instagram", "insta", "ig")
    ),
    WHATSAPP(
        key = "whatsapp",
        displayName = "WhatsApp",
        handle = "+880 1XXX-XXXXXX",
        primaryColorHex = 0xFF25D366.toInt(),
        secondaryColorHex = 0xFF128C7E.toInt(),
        keywords = listOf("হোয়াটসঅ্যাপ", "হোয়াটসঅ্যাপ", "ওয়াটসঅ্যাপ", "whatsapp", "wa")
    ),
    MESSENGER(
        key = "messenger",
        displayName = "Messenger",
        handle = "Inbox Chat",
        primaryColorHex = 0xFF00B2FF.toInt(),
        secondaryColorHex = 0xFF006AFF.toInt(),
        keywords = listOf("মেসেঞ্জার", "ইনবক্স", "messenger", "inbox", "dm")
    ),
    TELEGRAM(
        key = "telegram",
        displayName = "Telegram",
        handle = "t.me/motionvideopro",
        primaryColorHex = 0xFF26A5E4.toInt(),
        secondaryColorHex = 0xFF1A84BD.toInt(),
        keywords = listOf("টেলিগ্রাম", "telegram")
    ),
    IMO(
        key = "imo",
        displayName = "IMO",
        handle = "Video Call",
        primaryColorHex = 0xFF00AEEF.toInt(),
        secondaryColorHex = 0xFF0284C7.toInt(),
        keywords = listOf("ইমো", "imo")
    ),
    X_TWITTER(
        key = "x_twitter",
        displayName = "X (Twitter)",
        handle = "@motionvideopro",
        primaryColorHex = 0xFF0F172A.toInt(),
        secondaryColorHex = 0xFF334155.toInt(),
        keywords = listOf("টুইটার", "twitter", "tweet", "x.com")
    ),
    LINKEDIN(
        key = "linkedin",
        displayName = "LinkedIn",
        handle = "Official Profile",
        primaryColorHex = 0xFF0A66C2.toInt(),
        secondaryColorHex = 0xFF004182.toInt(),
        keywords = listOf("লিংকডইন", "লিঙ্কডইন", "linkedin")
    ),
    GOOGLE(
        key = "google",
        displayName = "Google / Chrome",
        handle = "Search Verified",
        primaryColorHex = 0xFF4285F4.toInt(),
        secondaryColorHex = 0xFF34A853.toInt(),
        keywords = listOf("গুগল", "ক্রোম", "ওয়েবসাইট", "ওয়েবসাইট", "ব্রাউজার", "google", "chrome", "browser", "website")
    ),
    SNAPCHAT(
        key = "snapchat",
        displayName = "Snapchat",
        handle = "Snap Story",
        primaryColorHex = 0xFFFFFC00.toInt(),
        secondaryColorHex = 0xFFEAB308.toInt(),
        keywords = listOf("স্ন্যাপচ্যাট", "snapchat", "snap")
    ),
    PINTEREST(
        key = "pinterest",
        displayName = "Pinterest",
        handle = "Pin Board",
        primaryColorHex = 0xFFE60023.toInt(),
        secondaryColorHex = 0xFF991B1B.toInt(),
        keywords = listOf("পিন্টারেস্ট", "pinterest")
    ),
    REDDIT(
        key = "reddit",
        displayName = "Reddit",
        handle = "Community",
        primaryColorHex = 0xFFFF4500.toInt(),
        secondaryColorHex = 0xFFDC2626.toInt(),
        keywords = listOf("রেডিট", "reddit")
    ),
    DISCORD(
        key = "discord",
        displayName = "Discord",
        handle = "Server Chat",
        primaryColorHex = 0xFF5865F2.toInt(),
        secondaryColorHex = 0xFF4752C4.toInt(),
        keywords = listOf("ডিসকর্ড", "discord")
    ),
    PHONE_CALL(
        key = "phone_call",
        displayName = "Phone Call",
        handle = "Voice Call",
        primaryColorHex = 0xFF22C55E.toInt(),
        secondaryColorHex = 0xFF16A34A.toInt(),
        keywords = listOf("ফোন কল", "কল করুন", "phone call", "calling", "হটলাইন")
    ),
    VIBER(
        key = "viber",
        displayName = "Viber",
        handle = "Viber Call",
        primaryColorHex = 0xFF7360F2.toInt(),
        secondaryColorHex = 0xFF5A45D6.toInt(),
        keywords = listOf("ভাইবার", "viber")
    ),
    SKYPE(
        key = "skype",
        displayName = "Skype",
        handle = "Skype Call",
        primaryColorHex = 0xFF00AFF0.toInt(),
        secondaryColorHex = 0xFF0284C7.toInt(),
        keywords = listOf("স্কাইপ", "স্কাইপি", "skype")
    ),
    ZOOM(
        key = "zoom",
        displayName = "Zoom",
        handle = "Video Meeting",
        primaryColorHex = 0xFF2D8CFF.toInt(),
        secondaryColorHex = 0xFF0B5CFF.toInt(),
        keywords = listOf("জুম মিটিং", "জুম অ্যাপ", "zoom", "জুম")
    ),
    GOOGLE_MEET(
        key = "google_meet",
        displayName = "Google Meet",
        handle = "Video Call",
        primaryColorHex = 0xFF00AC47.toInt(),
        secondaryColorHex = 0xFF2684FC.toInt(),
        keywords = listOf("গুগল মিট", "google meet", "gmeet")
    ),
    FACETIME(
        key = "facetime",
        displayName = "FaceTime",
        handle = "Video Call",
        primaryColorHex = 0xFF34C759.toInt(),
        secondaryColorHex = 0xFF15803D.toInt(),
        keywords = listOf("ফেসটাইম", "facetime", "face time")
    ),
    SIGNAL(
        key = "signal",
        displayName = "Signal",
        handle = "Secure Chat",
        primaryColorHex = 0xFF3A76F0.toInt(),
        secondaryColorHex = 0xFF1D4ED8.toInt(),
        keywords = listOf("সিগন্যাল অ্যাপ", "signal app", "signal")
    ),
    LINE(
        key = "line",
        displayName = "Line",
        handle = "Line Chat",
        primaryColorHex = 0xFF06C755.toInt(),
        secondaryColorHex = 0xFF009900.toInt(),
        keywords = listOf("লাইন অ্যাপ", "line app")
    );

    companion object {
        fun fromKey(key: String): SocialPlatform? = entries.firstOrNull { it.key.equals(key, ignoreCase = true) }

        fun detectFromText(lowerText: String): SocialPlatform? {
            if (lowerText.isBlank()) return null
            // Prefer exact multi-char non-ambiguous keywords
            for (platform in entries) {
                for (kw in platform.keywords) {
                    val isAscii = kw.all { it.code < 128 }
                    val hit = if (isAscii) {
                        Regex("""\b${Regex.escape(kw)}\b""", RegexOption.IGNORE_CASE).containsMatchIn(lowerText)
                    } else {
                        lowerText.contains(kw)
                    }
                    if (hit) return platform
                }
            }
            return null
        }
    }
}

/**
 * One-at-a-time sequential social engagement pop-up step.
 * Cycles cleanly: Follow -> Comment -> Share -> Subscribe.
 */
enum class SocialActionStep(
    val labelBn: String,
    val bgStartHex: Int,
    val bgEndHex: Int,
    val borderHex: Int,
    val sfxCue: SfxCueType,
    val platform: SocialPlatform?
) {
    FOLLOW("ফলো করুন", 0xFF1877F2.toInt(), 0xFF0D59C9.toInt(), 0xFF93C5FD.toInt(), SfxCueType.APP_OPEN_POP, SocialPlatform.FACEBOOK),
    COMMENT("কমেন্ট করুন", 0xFF059669.toInt(), 0xFF047857.toInt(), 0xFF6EE7B7.toInt(), SfxCueType.NOTIFICATION_PING, null),
    SHARE("শেয়ার করুন", 0xFF7C3AED.toInt(), 0xFF5B21B6.toInt(), 0xFFC4B5FD.toInt(), SfxCueType.FAST_AIR_WHOOSH, null),
    SUBSCRIBE("সাবস্ক্রাইব করুন", 0xFFFF0000.toInt(), 0xFFB91C1C.toInt(), 0xFFFCA5A5.toInt(), SfxCueType.SPARKLE_DING, SocialPlatform.YOUTUBE);

    companion object {
        fun detectOrRotate(lowerText: String, slideIndex: Int): SocialActionStep {
            return when {
                listOf("সাবস্ক্রাইব", "বেল আইকন", "subscribe", "bell").any { lowerText.contains(it) } -> SUBSCRIBE
                listOf("কমেন্ট", "মতামত", "লিখুন", "comment").any { lowerText.contains(it) } -> COMMENT
                listOf("শেয়ার", "শেয়ার", "ছড়িয়ে", "share").any { lowerText.contains(it) } -> SHARE
                listOf("ফলো", "লাইক", "পেইজ", "follow", "like page").any { lowerText.contains(it) } -> FOLLOW
                else -> entries[slideIndex % entries.size]
            }
        }
    }
}

object SocialBrandIcons {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val rect = RectF()
    private val path = Path()

    fun drawLogo(canvas: Canvas, platform: SocialPlatform, cx: Float, cy: Float, radius: Float) {
        when (platform) {
            SocialPlatform.FACEBOOK -> drawFacebook(canvas, cx, cy, radius)
            SocialPlatform.YOUTUBE -> drawYouTube(canvas, cx, cy, radius * 1.16f, radius * 0.84f)
            SocialPlatform.TIKTOK -> drawTikTok(canvas, cx, cy, radius)
            SocialPlatform.INSTAGRAM -> drawInstagram(canvas, cx, cy, radius)
            SocialPlatform.WHATSAPP -> drawWhatsApp(canvas, cx, cy, radius)
            SocialPlatform.MESSENGER -> drawMessenger(canvas, cx, cy, radius)
            SocialPlatform.TELEGRAM -> drawTelegram(canvas, cx, cy, radius)
            SocialPlatform.IMO -> drawImo(canvas, cx, cy, radius)
            SocialPlatform.X_TWITTER -> drawXTwitter(canvas, cx, cy, radius)
            SocialPlatform.LINKEDIN -> drawLinkedIn(canvas, cx, cy, radius)
            SocialPlatform.GOOGLE -> drawGoogle(canvas, cx, cy, radius)
            SocialPlatform.SNAPCHAT -> drawSnapchat(canvas, cx, cy, radius)
            SocialPlatform.PINTEREST -> drawPinterest(canvas, cx, cy, radius)
            SocialPlatform.REDDIT -> drawReddit(canvas, cx, cy, radius)
            SocialPlatform.DISCORD -> drawDiscord(canvas, cx, cy, radius)
            SocialPlatform.PHONE_CALL -> drawPhoneCall(canvas, cx, cy, radius)
            SocialPlatform.VIBER -> drawViber(canvas, cx, cy, radius)
            SocialPlatform.SKYPE -> drawSkype(canvas, cx, cy, radius)
            SocialPlatform.ZOOM -> drawZoom(canvas, cx, cy, radius)
            SocialPlatform.GOOGLE_MEET -> drawGoogleMeet(canvas, cx, cy, radius)
            SocialPlatform.FACETIME -> drawFaceTime(canvas, cx, cy, radius)
            SocialPlatform.SIGNAL -> drawSignal(canvas, cx, cy, radius)
            SocialPlatform.LINE -> drawLineApp(canvas, cx, cy, radius)
        }
    }

    /**
     * Draws an authentic, crisp, unclipped brand logo (1:1 aspect preserved)
     * for either a SocialPlatform key or a Bangladeshi payment/fintech brand key.
     */
    fun drawBrandLogoByKey(canvas: Canvas, key: String, cx: Float, cy: Float, radius: Float): Boolean {
        val clean = key.trim().lowercase()
        if (clean.isEmpty()) return false
        val social = SocialPlatform.fromKey(clean)
        if (social != null) {
            drawLogo(canvas, social, cx, cy, radius)
            return true
        }
        val payment = BangladeshiPaymentBadges.findByKey(clean)
        if (payment != null) {
            BangladeshiPaymentBadges.drawCleanLogoMark(canvas, payment, cx, cy, radius)
            return true
        }
        return false
    }

    fun drawFacebook(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        paint.color = 0xFF1877F2.toInt()
        canvas.drawCircle(cx, cy, r, paint)

        // Crisp geometric white lowercase 'f'
        path.reset()
        val s = r / 100f
        path.moveTo(cx + 12f * s, cy + 98f * s)
        path.lineTo(cx + 12f * s, cy + 12f * s)
        path.lineTo(cx + 42f * s, cy + 12f * s)
        path.lineTo(cx + 47f * s, cy - 16f * s)
        path.lineTo(cx + 12f * s, cy - 16f * s)
        path.lineTo(cx + 12f * s, cy - 34f * s)
        path.cubicTo(
            cx + 12f * s, cy - 48f * s,
            cx + 20f * s, cy - 55f * s,
            cx + 36f * s, cy - 55f * s
        )
        path.lineTo(cx + 48f * s, cy - 55f * s)
        path.lineTo(cx + 48f * s, cy - 82f * s)
        path.cubicTo(
            cx + 38f * s, cy - 84f * s,
            cx + 26f * s, cy - 85f * s,
            cx + 18f * s, cy - 85f * s
        )
        path.cubicTo(
            cx - 10f * s, cy - 85f * s,
            cx - 26f * s, cy - 66f * s,
            cx - 26f * s, cy - 35f * s
        )
        path.lineTo(cx - 26f * s, cy - 16f * s)
        path.lineTo(cx - 52f * s, cy - 16f * s)
        path.lineTo(cx - 52f * s, cy + 12f * s)
        path.lineTo(cx - 26f * s, cy + 12f * s)
        path.lineTo(cx - 26f * s, cy + 98f * s)
        path.close()
        paint.color = Color.WHITE
        canvas.drawPath(path, paint)
    }

    fun drawYouTube(canvas: Canvas, cx: Float, cy: Float, halfW: Float, halfH: Float) {
        paint.shader = null
        val cr = halfH * 0.48f
        paint.color = 0xFFFF0000.toInt()
        rect.set(cx - halfW, cy - halfH, cx + halfW, cy + halfH)
        canvas.drawRoundRect(rect, cr, cr, paint)

        // Centered white play triangle
        val triH = halfH * 0.50f
        val triW = halfW * 0.34f
        path.reset()
        path.moveTo(cx - triW * 0.65f, cy - triH)
        path.lineTo(cx + triW * 1.15f, cy)
        path.lineTo(cx - triW * 0.65f, cy + triH)
        path.close()
        paint.color = Color.WHITE
        canvas.drawPath(path, paint)
    }

    fun drawTikTok(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        val cr = r * 0.42f
        paint.color = 0xFF010101.toInt()
        rect.set(cx - r, cy - r, cx + r, cy + r)
        canvas.drawRoundRect(rect, cr, cr, paint)
        stroke.color = 0x44FFFFFF
        stroke.strokeWidth = r * 0.05f
        canvas.drawRoundRect(rect, cr, cr, stroke)

        val off = r * 0.08f
        drawMusicNote(canvas, cx - off, cy - off * 0.6f, r * 0.62f, 0xFF25F4EE.toInt())
        drawMusicNote(canvas, cx + off, cy + off * 0.6f, r * 0.62f, 0xFFFE2C55.toInt())
        drawMusicNote(canvas, cx, cy, r * 0.62f, Color.WHITE)
    }

    private fun drawMusicNote(canvas: Canvas, cx: Float, cy: Float, s: Float, color: Int) {
        stroke.color = color
        stroke.strokeWidth = s * 0.24f
        stroke.strokeCap = Paint.Cap.ROUND
        stroke.strokeJoin = Paint.Join.ROUND
        paint.color = color

        // Stem + top flag curve
        path.reset()
        path.moveTo(cx + s * 0.14f, cy - s * 0.72f)
        path.lineTo(cx + s * 0.14f, cy + s * 0.34f)
        canvas.drawPath(path, stroke)

        // Right hook
        rect.set(cx + s * 0.14f, cy - s * 1.15f, cx + s * 0.96f, cy - s * 0.28f)
        canvas.drawArc(rect, 180f, -95f, false, stroke)

        // Bottom circular loop
        rect.set(cx - s * 0.46f, cy + s * 0.06f, cx + s * 0.14f, cy + s * 0.68f)
        canvas.drawArc(rect, -90f, 270f, false, stroke)
    }

    fun drawInstagram(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        val cr = r * 0.46f
        rect.set(cx - r, cy - r, cx + r, cy + r)
        paint.shader = LinearGradient(
            cx - r, cy + r, cx + r, cy - r,
            intArrayOf(0xFFFEDA75.toInt(), 0xFFFA7E1E.toInt(), 0xFFD62976.toInt(), 0xFF962FBF.toInt(), 0xFF4F5BD5.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(rect, cr, cr, paint)
        paint.shader = null

        val inner = r * 0.60f
        stroke.color = Color.WHITE
        stroke.strokeWidth = r * 0.13f
        rect.set(cx - inner, cy - inner, cx + inner, cy + inner)
        canvas.drawRoundRect(rect, inner * 0.44f, inner * 0.44f, stroke)
        canvas.drawCircle(cx, cy, r * 0.29f, stroke)

        paint.color = Color.WHITE
        canvas.drawCircle(cx + r * 0.34f, cy - r * 0.34f, r * 0.085f, paint)
    }

    fun drawWhatsApp(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        paint.color = 0xFF25D366.toInt()
        canvas.drawCircle(cx, cy, r, paint)

        // Crisp WhatsApp white speech bubble + tail + phone handset
        val innerR = r * 0.60f
        stroke.color = Color.WHITE
        stroke.strokeWidth = r * 0.12f
        stroke.strokeJoin = Paint.Join.ROUND
        canvas.drawCircle(cx, cy - r * 0.02f, innerR, stroke)
        // Mask seam & draw crisp triangular tail
        paint.color = 0xFF25D366.toInt()
        canvas.drawCircle(cx - r * 0.42f, cy + r * 0.42f, r * 0.14f, paint)
        path.reset()
        path.moveTo(cx - r * 0.50f, cy + r * 0.28f)
        path.lineTo(cx - r * 0.60f, cy + r * 0.66f)
        path.lineTo(cx - r * 0.18f, cy + r * 0.52f)
        stroke.strokeWidth = r * 0.11f
        canvas.drawPath(path, stroke)

        // Authentic tilted handset silhouette
        canvas.save()
        canvas.translate(cx, cy - r * 0.02f)
        canvas.rotate(45f)
        paint.color = Color.WHITE
        path.reset()
        path.moveTo(-r * 0.30f, -r * 0.08f)
        path.quadTo(0f, r * 0.30f, r * 0.30f, -r * 0.08f)
        path.lineTo(r * 0.18f, -r * 0.20f)
        path.lineTo(r * 0.08f, -r * 0.10f)
        path.quadTo(0f, r * 0.06f, -r * 0.08f, -r * 0.10f)
        path.lineTo(-r * 0.18f, -r * 0.20f)
        path.close()
        canvas.drawPath(path, paint)
        canvas.restore()
    }

    fun drawMessenger(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = LinearGradient(
            cx, cy - r, cx, cy + r,
            intArrayOf(0xFF00B2FF.toInt(), 0xFF006AFF.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy - r * 0.03f, r * 0.94f, paint)
        path.reset()
        path.moveTo(cx - r * 0.46f, cy + r * 0.60f)
        path.lineTo(cx - r * 0.34f, cy + r * 0.96f)
        path.lineTo(cx - r * 0.04f, cy + r * 0.78f)
        path.close()
        canvas.drawPath(path, paint)
        paint.shader = null

        // White lightning bolt
        path.reset()
        path.moveTo(cx - r * 0.50f, cy + r * 0.22f)
        path.lineTo(cx - r * 0.06f, cy - r * 0.28f)
        path.lineTo(cx + r * 0.10f, cy - r * 0.04f)
        path.lineTo(cx + r * 0.50f, cy - r * 0.26f)
        path.lineTo(cx + r * 0.06f, cy + r * 0.24f)
        path.lineTo(cx - r * 0.10f, cy + r * 0.01f)
        path.close()
        paint.color = Color.WHITE
        canvas.drawPath(path, paint)
    }

    fun drawTelegram(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        paint.color = 0xFF26A5E4.toInt()
        canvas.drawCircle(cx, cy, r, paint)

        // Authentic two-tone Telegram paper plane with inner fold crease
        path.reset()
        path.moveTo(cx - r * 0.56f, cy + r * 0.02f)
        path.lineTo(cx + r * 0.50f, cy - r * 0.42f)
        path.lineTo(cx + r * 0.30f, cy + r * 0.48f)
        path.lineTo(cx - r * 0.04f, cy + r * 0.20f)
        path.lineTo(cx - r * 0.18f, cy + r * 0.34f)
        path.lineTo(cx - r * 0.22f, cy + r * 0.12f)
        path.close()
        paint.color = Color.WHITE
        canvas.drawPath(path, paint)

        // Inner wing shadow fold
        path.reset()
        path.moveTo(cx - r * 0.22f, cy + r * 0.12f)
        path.lineTo(cx + r * 0.36f, cy - r * 0.26f)
        path.lineTo(cx - r * 0.04f, cy + r * 0.20f)
        path.lineTo(cx - r * 0.18f, cy + r * 0.34f)
        path.close()
        paint.color = 0xFFCDE9F8.toInt()
        canvas.drawPath(path, paint)
    }

    fun drawImo(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        paint.color = 0xFF00AEEF.toInt()
        rect.set(cx - r, cy - r, cx + r, cy + r)
        canvas.drawRoundRect(rect, r * 0.44f, r * 0.44f, paint)
        paint.color = Color.WHITE
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = r * 0.86f
        canvas.drawText("imo", cx, cy + paint.textSize * 0.32f, paint)
    }

    fun drawXTwitter(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        paint.color = 0xFF09090B.toInt()
        rect.set(cx - r, cy - r, cx + r, cy + r)
        canvas.drawRoundRect(rect, r * 0.36f, r * 0.36f, paint)
        stroke.color = 0x44FFFFFF
        stroke.strokeWidth = r * 0.06f
        canvas.drawRoundRect(rect, r * 0.36f, r * 0.36f, stroke)

        // Official geometric X mark (hollow diagonal bar + intersecting thin slash)
        val s = r * 0.52f
        path.reset()
        path.moveTo(cx - s, cy - s)
        path.lineTo(cx - s * 0.52f, cy - s)
        path.lineTo(cx + s, cy + s)
        path.lineTo(cx + s * 0.52f, cy + s)
        path.close()
        paint.color = Color.WHITE
        canvas.drawPath(path, paint)

        stroke.color = Color.WHITE
        stroke.strokeWidth = r * 0.14f
        stroke.strokeCap = Paint.Cap.SQUARE
        canvas.drawLine(cx + s * 0.90f, cy - s * 0.90f, cx - s * 0.90f, cy + s * 0.90f, stroke)

        // Hollow inner strip for crisp official double-bar contrast
        stroke.color = 0xFF09090B.toInt()
        stroke.strokeWidth = r * 0.09f
        canvas.drawLine(cx - s * 0.76f, cy - s * 0.88f, cx + s * 0.76f, cy + s * 0.88f, stroke)
    }

    fun drawLinkedIn(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        paint.color = 0xFF0A66C2.toInt()
        rect.set(cx - r, cy - r, cx + r, cy + r)
        canvas.drawRoundRect(rect, r * 0.32f, r * 0.32f, paint)
        paint.color = Color.WHITE
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = r * 1.05f
        canvas.drawText("in", cx, cy + paint.textSize * 0.34f, paint)
    }

    fun drawGoogle(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        paint.color = Color.WHITE
        canvas.drawCircle(cx, cy, r, paint)
        stroke.color = 0x330F172A
        stroke.strokeWidth = r * 0.06f
        canvas.drawCircle(cx, cy, r * 0.96f, stroke)

        val gr = r * 0.54f
        stroke.strokeWidth = r * 0.25f
        stroke.strokeCap = Paint.Cap.BUTT
        rect.set(cx - gr, cy - gr, cx + gr, cy + gr)
        stroke.color = 0xFFEA4335.toInt()
        canvas.drawArc(rect, -140f, 100f, false, stroke)
        stroke.color = 0xFFFBBC05.toInt()
        canvas.drawArc(rect, 130f, 95f, false, stroke)
        stroke.color = 0xFF34A853.toInt()
        canvas.drawArc(rect, 30f, 105f, false, stroke)
        stroke.color = 0xFF4285F4.toInt()
        canvas.drawArc(rect, -15f, 52f, false, stroke)
        paint.color = 0xFF4285F4.toInt()
        rect.set(cx, cy - r * 0.12f, cx + gr + r * 0.12f, cy + r * 0.13f)
        canvas.drawRect(rect, paint)
    }

    fun drawSnapchat(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        paint.color = 0xFFFFFC00.toInt()
        rect.set(cx - r, cy - r, cx + r, cy + r)
        canvas.drawRoundRect(rect, r * 0.42f, r * 0.42f, paint)
        path.reset()
        path.moveTo(cx, cy - r * 0.56f)
        path.cubicTo(cx + r * 0.34f, cy - r * 0.56f, cx + r * 0.36f, cy - r * 0.14f, cx + r * 0.38f, cy + r * 0.04f)
        path.cubicTo(cx + r * 0.48f, cy + r * 0.06f, cx + r * 0.56f, cy + r * 0.14f, cx + r * 0.44f, cy + r * 0.22f)
        path.cubicTo(cx + r * 0.50f, cy + r * 0.38f, cx + r * 0.62f, cy + r * 0.46f, cx + r * 0.54f, cy + r * 0.52f)
        path.quadTo(cx + r * 0.22f, cy + r * 0.60f, cx, cy + r * 0.62f)
        path.quadTo(cx - r * 0.22f, cy + r * 0.60f, cx - r * 0.54f, cy + r * 0.52f)
        path.cubicTo(cx - r * 0.62f, cy + r * 0.46f, cx - r * 0.50f, cy + r * 0.38f, cx - r * 0.44f, cy + r * 0.22f)
        path.cubicTo(cx - r * 0.56f, cy + r * 0.14f, cx - r * 0.48f, cy + r * 0.06f, cx - r * 0.38f, cy + r * 0.04f)
        path.cubicTo(cx - r * 0.36f, cy - r * 0.14f, cx - r * 0.34f, cy - r * 0.56f, cx, cy - r * 0.56f)
        path.close()
        paint.color = Color.WHITE
        canvas.drawPath(path, paint)
        stroke.color = 0xFF111827.toInt()
        stroke.strokeWidth = (r * 0.08f).coerceAtLeast(1.8f)
        stroke.strokeJoin = Paint.Join.ROUND
        canvas.drawPath(path, stroke)
    }

    fun drawPinterest(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        paint.color = 0xFFE60023.toInt()
        canvas.drawCircle(cx, cy, r, paint)
        paint.color = Color.WHITE
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = r * 1.48f
        canvas.drawText("P", cx, cy + paint.textSize * 0.35f, paint)
    }

    fun drawReddit(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        paint.color = 0xFFFF4500.toInt()
        canvas.drawCircle(cx, cy, r, paint)
        // Alien antenna
        stroke.color = Color.WHITE
        stroke.strokeWidth = (r * 0.09f).coerceAtLeast(1.8f)
        canvas.drawLine(cx, cy - r * 0.30f, cx + r * 0.18f, cy - r * 0.62f, stroke)
        canvas.drawLine(cx + r * 0.18f, cy - r * 0.62f, cx + r * 0.44f, cy - r * 0.54f, stroke)
        paint.color = Color.WHITE
        canvas.drawCircle(cx + r * 0.46f, cy - r * 0.54f, r * 0.12f, paint)
        // Ears
        canvas.drawCircle(cx - r * 0.52f, cy + r * 0.02f, r * 0.16f, paint)
        canvas.drawCircle(cx + r * 0.52f, cy + r * 0.02f, r * 0.16f, paint)
        // Face oval
        rect.set(cx - r * 0.52f, cy - r * 0.28f, cx + r * 0.52f, cy + r * 0.48f)
        canvas.drawOval(rect, paint)
        // Eyes & smile
        paint.color = 0xFFFF4500.toInt()
        canvas.drawCircle(cx - r * 0.20f, cy + r * 0.04f, r * 0.10f, paint)
        canvas.drawCircle(cx + r * 0.20f, cy + r * 0.04f, r * 0.10f, paint)
        stroke.color = 0xFFFF4500.toInt()
        stroke.strokeWidth = (r * 0.08f).coerceAtLeast(1.5f)
        rect.set(cx - r * 0.24f, cy + r * 0.10f, cx + r * 0.24f, cy + r * 0.34f)
        canvas.drawArc(rect, 20f, 140f, false, stroke)
    }

    fun drawDiscord(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        paint.color = 0xFF5865F2.toInt()
        rect.set(cx - r, cy - r, cx + r, cy + r)
        canvas.drawRoundRect(rect, r * 0.40f, r * 0.40f, paint)
        // Gamepad/Clyde white head silhouette
        path.reset()
        path.moveTo(cx - r * 0.36f, cy - r * 0.40f)
        path.lineTo(cx - r * 0.20f, cy - r * 0.46f)
        path.lineTo(cx - r * 0.14f, cy - r * 0.34f)
        path.quadTo(cx, cy - r * 0.38f, cx + r * 0.14f, cy - r * 0.34f)
        path.lineTo(cx + r * 0.20f, cy - r * 0.46f)
        path.lineTo(cx + r * 0.36f, cy - r * 0.40f)
        path.cubicTo(cx + r * 0.62f, cy - r * 0.10f, cx + r * 0.68f, cy + r * 0.32f, cx + r * 0.56f, cy + r * 0.48f)
        path.lineTo(cx + r * 0.30f, cy + r * 0.58f)
        path.lineTo(cx + r * 0.20f, cy + r * 0.42f)
        path.quadTo(cx, cy + r * 0.48f, cx - r * 0.20f, cy + r * 0.42f)
        path.lineTo(cx - r * 0.30f, cy + r * 0.58f)
        path.lineTo(cx - r * 0.56f, cy + r * 0.48f)
        path.cubicTo(cx - r * 0.68f, cy + r * 0.32f, cx - r * 0.62f, cy - r * 0.10f, cx - r * 0.36f, cy - r * 0.40f)
        path.close()
        paint.color = Color.WHITE
        canvas.drawPath(path, paint)
        paint.color = 0xFF5865F2.toInt()
        canvas.drawCircle(cx - r * 0.22f, cy + r * 0.08f, r * 0.13f, paint)
        canvas.drawCircle(cx + r * 0.22f, cy + r * 0.08f, r * 0.13f, paint)
    }

    private fun drawPhoneHandset(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(42f)
        paint.shader = null
        paint.color = color
        path.reset()
        path.moveTo(-r * 0.48f, -r * 0.10f)
        path.quadTo(0f, r * 0.52f, r * 0.48f, -r * 0.10f)
        path.lineTo(r * 0.28f, -r * 0.28f)
        path.lineTo(r * 0.14f, -r * 0.14f)
        path.quadTo(0f, r * 0.10f, -r * 0.14f, -r * 0.14f)
        path.lineTo(-r * 0.28f, -r * 0.28f)
        path.close()
        canvas.drawPath(path, paint)
        canvas.restore()
    }

    fun drawPhoneCall(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = LinearGradient(cx - r, cy - r, cx + r, cy + r, 0xFF4ADE80.toInt(), 0xFF16A34A.toInt(), Shader.TileMode.CLAMP)
        rect.set(cx - r, cy - r, cx + r, cy + r)
        canvas.drawRoundRect(rect, r * 0.44f, r * 0.44f, paint)
        paint.shader = null
        drawPhoneHandset(canvas, cx, cy, r * 0.96f, Color.WHITE)
    }

    fun drawViber(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        paint.color = 0xFF7360F2.toInt()
        rect.set(cx - r * 0.92f, cy - r * 0.92f, cx + r * 0.92f, cy + r * 0.72f)
        canvas.drawRoundRect(rect, r * 0.54f, r * 0.54f, paint)
        path.reset()
        path.moveTo(cx - r * 0.42f, cy + r * 0.62f)
        path.lineTo(cx - r * 0.50f, cy + r * 0.98f)
        path.lineTo(cx - r * 0.08f, cy + r * 0.68f)
        path.close()
        canvas.drawPath(path, paint)
        drawPhoneHandset(canvas, cx - r * 0.04f, cy - r * 0.02f, r * 0.80f, Color.WHITE)
        // Viber broadcast arcs
        stroke.color = Color.WHITE
        stroke.strokeWidth = (r * 0.09f).coerceAtLeast(1.6f)
        listOf(0.28f, 0.48f).forEach { f ->
            rect.set(cx + r * 0.04f - r * f, cy - r * 0.14f - r * f, cx + r * 0.04f + r * f, cy - r * 0.14f + r * f)
            canvas.drawArc(rect, -85f, 80f, false, stroke)
        }
    }

    fun drawSkype(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        paint.color = 0xFF00AFF0.toInt()
        canvas.drawCircle(cx - r * 0.34f, cy - r * 0.34f, r * 0.48f, paint)
        canvas.drawCircle(cx + r * 0.34f, cy + r * 0.34f, r * 0.48f, paint)
        canvas.drawCircle(cx, cy, r * 0.84f, paint)
        paint.color = Color.WHITE
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = r * 1.32f
        canvas.drawText("S", cx, cy + paint.textSize * 0.34f, paint)
    }

    fun drawZoom(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = LinearGradient(cx - r, cy - r, cx + r, cy + r, 0xFF4A9EFF.toInt(), 0xFF2D8CFF.toInt(), Shader.TileMode.CLAMP)
        rect.set(cx - r, cy - r, cx + r, cy + r)
        canvas.drawRoundRect(rect, r * 0.44f, r * 0.44f, paint)
        paint.shader = null
        paint.color = Color.WHITE
        rect.set(cx - r * 0.62f, cy - r * 0.36f, cx + r * 0.24f, cy + r * 0.36f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, paint)
        path.reset()
        path.moveTo(cx + r * 0.28f, cy - r * 0.12f)
        path.lineTo(cx + r * 0.64f, cy - r * 0.34f)
        path.lineTo(cx + r * 0.64f, cy + r * 0.34f)
        path.lineTo(cx + r * 0.28f, cy + r * 0.12f)
        path.close()
        canvas.drawPath(path, paint)
    }

    fun drawGoogleMeet(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        // Blue/yellow/green/red Meet video camera icon
        paint.color = 0xFF0066DA.toInt()
        rect.set(cx - r * 0.72f, cy - r * 0.22f, cx - r * 0.26f, cy + r * 0.56f)
        canvas.drawRect(rect, paint)
        paint.color = 0xFFEA4335.toInt()
        path.reset()
        path.moveTo(cx - r * 0.72f, cy - r * 0.22f)
        path.lineTo(cx - r * 0.26f, cy - r * 0.58f)
        path.lineTo(cx - r * 0.26f, cy - r * 0.22f)
        path.close()
        canvas.drawPath(path, paint)
        paint.color = 0xFFFFBA00.toInt()
        rect.set(cx - r * 0.26f, cy - r * 0.58f, cx + r * 0.28f, cy - r * 0.18f)
        canvas.drawRect(rect, paint)
        paint.color = 0xFF00AC47.toInt()
        rect.set(cx - r * 0.26f, cy + r * 0.20f, cx + r * 0.28f, cy + r * 0.56f)
        canvas.drawRect(rect, paint)
        paint.color = 0xFF00832D.toInt()
        path.reset()
        path.moveTo(cx + r * 0.28f, cy - r * 0.24f)
        path.lineTo(cx + r * 0.80f, cy - r * 0.58f)
        path.lineTo(cx + r * 0.80f, cy + r * 0.56f)
        path.lineTo(cx + r * 0.28f, cy + r * 0.22f)
        path.close()
        canvas.drawPath(path, paint)
    }

    fun drawFaceTime(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = LinearGradient(cx - r, cy - r, cx + r, cy + r, 0xFF53E96E.toInt(), 0xFF16A34A.toInt(), Shader.TileMode.CLAMP)
        rect.set(cx - r, cy - r, cx + r, cy + r)
        canvas.drawRoundRect(rect, r * 0.44f, r * 0.44f, paint)
        paint.shader = null
        paint.color = Color.WHITE
        rect.set(cx - r * 0.62f, cy - r * 0.36f, cx + r * 0.22f, cy + r * 0.36f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, paint)
        path.reset()
        path.moveTo(cx + r * 0.28f, cy - r * 0.14f)
        path.lineTo(cx + r * 0.66f, cy - r * 0.36f)
        path.lineTo(cx + r * 0.66f, cy + r * 0.36f)
        path.lineTo(cx + r * 0.28f, cy + r * 0.14f)
        path.close()
        canvas.drawPath(path, paint)
    }

    fun drawSignal(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        paint.color = 0xFF3A76F0.toInt()
        rect.set(cx - r, cy - r, cx + r, cy + r)
        canvas.drawRoundRect(rect, r * 0.44f, r * 0.44f, paint)
        stroke.color = Color.WHITE
        stroke.strokeWidth = (r * 0.08f).coerceAtLeast(1.6f)
        stroke.pathEffect = android.graphics.DashPathEffect(floatArrayOf(r * 0.18f, r * 0.14f), 0f)
        canvas.drawCircle(cx, cy, r * 0.68f, stroke)
        stroke.pathEffect = null
        paint.color = Color.WHITE
        canvas.drawCircle(cx, cy, r * 0.50f, paint)
        path.reset()
        path.moveTo(cx - r * 0.40f, cy + r * 0.26f)
        path.lineTo(cx - r * 0.56f, cy + r * 0.58f)
        path.lineTo(cx - r * 0.14f, cy + r * 0.44f)
        path.close()
        canvas.drawPath(path, paint)
    }

    fun drawLineApp(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        paint.shader = null
        paint.color = 0xFF06C755.toInt()
        rect.set(cx - r, cy - r, cx + r, cy + r)
        canvas.drawRoundRect(rect, r * 0.44f, r * 0.44f, paint)
        paint.color = Color.WHITE
        rect.set(cx - r * 0.72f, cy - r * 0.54f, cx + r * 0.72f, cy + r * 0.42f)
        canvas.drawRoundRect(rect, r * 0.44f, r * 0.44f, paint)
        path.reset()
        path.moveTo(cx - r * 0.16f, cy + r * 0.38f)
        path.lineTo(cx - r * 0.10f, cy + r * 0.72f)
        path.lineTo(cx + r * 0.22f, cy + r * 0.38f)
        path.close()
        canvas.drawPath(path, paint)
        paint.color = 0xFF06C755.toInt()
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = r * 0.46f
        canvas.drawText("LINE", cx, cy + paint.textSize * 0.24f, paint)
    }

    /**
     * Crisp vector bell icon for YouTube Subscribe buttons.
     */
    fun drawBellIcon(canvas: Canvas, cx: Float, cy: Float, size: Float, color: Int, ringDeg: Float = 0f) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(ringDeg, 0f, -size * 0.42f)
        paint.shader = null
        paint.color = color
        path.reset()
        path.moveTo(0f, -size * 0.52f)
        path.cubicTo(size * 0.42f, -size * 0.52f, size * 0.42f, -size * 0.05f, size * 0.52f, size * 0.28f)
        path.lineTo(-size * 0.52f, size * 0.28f)
        path.cubicTo(-size * 0.42f, -size * 0.05f, -size * 0.42f, -size * 0.52f, 0f, -size * 0.52f)
        path.close()
        canvas.drawPath(path, paint)
        canvas.drawCircle(0f, size * 0.40f, size * 0.15f, paint)
        canvas.restore()
    }

    /**
     * Crisp vector comment bubble icon for "কমেন্ট করুন" pop-up.
     */
    fun drawCommentBubbleIcon(canvas: Canvas, cx: Float, cy: Float, r: Float, fillColor: Int, dotColor: Int, t: Float) {
        paint.shader = null
        paint.color = fillColor
        rect.set(cx - r, cy - r * 0.78f, cx + r, cy + r * 0.62f)
        canvas.drawRoundRect(rect, r * 0.55f, r * 0.55f, paint)
        path.reset()
        path.moveTo(cx - r * 0.48f, cy + r * 0.48f)
        path.lineTo(cx - r * 0.62f, cy + r * 0.96f)
        path.lineTo(cx - r * 0.10f, cy + r * 0.56f)
        path.close()
        canvas.drawPath(path, paint)

        // Animated typing dots inside comment bubble
        paint.color = dotColor
        for (i in -1..1) {
            val bounce = kotlin.math.abs(kotlin.math.sin(t * 7f - i * 0.8f)) * r * 0.16f
            canvas.drawCircle(cx + i * r * 0.36f, cy - r * 0.08f - bounce, r * 0.14f, paint)
        }
    }

    /**
     * Crisp vector share arrow / paper plane icon for "শেয়ার করুন" pop-up.
     */
    fun drawShareArrowIcon(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        paint.shader = null
        paint.color = color
        path.reset()
        path.moveTo(cx - r * 0.62f, cy + r * 0.58f)
        path.quadTo(cx - r * 0.55f, cy - r * 0.25f, cx + r * 0.12f, cy - r * 0.28f)
        path.lineTo(cx + r * 0.12f, cy - r * 0.68f)
        path.lineTo(cx + r * 0.78f, cy - r * 0.02f)
        path.lineTo(cx + r * 0.12f, cy + r * 0.60f)
        path.lineTo(cx + r * 0.12f, cy + r * 0.20f)
        path.quadTo(cx - r * 0.32f, cy + r * 0.22f, cx - r * 0.62f, cy + r * 0.58f)
        path.close()
        canvas.drawPath(path, paint)
    }

    /**
     * Crisp vector thumbs-up icon for Facebook Follow buttons.
     */
    fun drawThumbsUpIcon(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        paint.shader = null
        paint.color = color
        // Cuff
        rect.set(cx - r * 0.68f, cy - r * 0.12f, cx - r * 0.34f, cy + r * 0.60f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, paint)
        // Palm & thumb
        rect.set(cx - r * 0.26f, cy - r * 0.16f, cx + r * 0.62f, cy + r * 0.60f)
        canvas.drawRoundRect(rect, r * 0.20f, r * 0.20f, paint)
        path.reset()
        path.moveTo(cx - r * 0.26f, cy - r * 0.10f)
        path.lineTo(cx + r * 0.05f, cy - r * 0.70f)
        path.quadTo(cx + r * 0.28f, cy - r * 0.66f, cx + r * 0.20f, cy - r * 0.14f)
        path.close()
        canvas.drawPath(path, paint)
    }

    /**
     * Crisp animated white/red Cross Mark (❌) badge or Emerald Checkmark (✅) badge.
     */
    fun drawVerdictBadge(
        canvas: Canvas, cx: Float, cy: Float, r: Float, isRight: Boolean, progress: Float, t: Float
    ) {
        if (r <= 1f) return
        val pulse = 1f + 0.10f * kotlin.math.sin(t * (if (isRight) 6.5f else 10.5f))
        val shakeX = if (!isRight && progress < 0.45f) kotlin.math.sin(t * 36f) * (r * 0.16f) else 0f
        canvas.save()
        canvas.translate(cx + shakeX, cy)
        canvas.scale(pulse, pulse)

        val bg = if (isRight) 0xFF00C853.toInt() else 0xFFFF2A2A.toInt()
        val glow = if (isRight) 0x6600E676 else 0x77FF2A2A
        paint.shader = null
        paint.color = glow
        canvas.drawCircle(0f, 0f, r * 1.32f, paint)

        paint.color = bg
        canvas.drawCircle(0f, 0f, r, paint)
        stroke.color = Color.WHITE
        stroke.strokeWidth = (r * 0.14f).coerceAtLeast(2.5f)
        canvas.drawCircle(0f, 0f, r * 0.94f, stroke)

        stroke.strokeWidth = (r * 0.22f).coerceAtLeast(3.5f)
        stroke.strokeCap = Paint.Cap.ROUND
        stroke.strokeJoin = Paint.Join.ROUND
        if (isRight) {
            path.reset()
            path.moveTo(-r * 0.44f, r * 0.04f)
            path.lineTo(-r * 0.10f, r * 0.38f)
            path.lineTo(r * 0.46f, -r * 0.32f)
            canvas.drawPath(path, stroke)
        } else {
            val d = r * 0.36f
            canvas.drawLine(-d, -d, d, d, stroke)
            canvas.drawLine(d, -d, -d, d, stroke)
        }
        canvas.restore()
    }

    /**
     * Small animated cursor arrow for button click animations.
     */
    fun drawPointerHand(canvas: Canvas, x: Float, y: Float, size: Float, pressFrac: Float) {
        val sc = 1f - 0.14f * pressFrac
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(sc, sc)
        path.reset()
        path.moveTo(0f, 0f)
        path.lineTo(0f, size * 0.92f)
        path.lineTo(size * 0.28f, size * 0.70f)
        path.lineTo(size * 0.50f, size * 1.06f)
        path.lineTo(size * 0.68f, size * 0.94f)
        path.lineTo(size * 0.46f, size * 0.60f)
        path.lineTo(size * 0.80f, size * 0.58f)
        path.close()
        paint.color = Color.WHITE
        canvas.drawPath(path, paint)
        stroke.color = 0xFF0F172A.toInt()
        stroke.strokeWidth = (size * 0.08f).coerceAtLeast(1.8f)
        stroke.strokeJoin = Paint.Join.ROUND
        canvas.drawPath(path, stroke)
        canvas.restore()
    }
}
