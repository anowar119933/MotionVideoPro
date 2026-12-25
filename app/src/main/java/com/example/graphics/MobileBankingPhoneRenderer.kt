package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

/**
 * High-fidelity Mobile Banking App Renderer inside a realistic iPhone Dynamic Island frame.
 * Faithfully mirrors all 4 reference screenshots (bKash, Nagad, Rocket, Bank Digital Banking)
 * and executes LIVE animated banking flows directly inside the phone frame:
 *  - HOME: animated tap ripple on "ব্যালেন্স দেখুন" pill revealing live balance
 *  - SEND_MONEY: animated recipient, amount typing, PIN dots & pulsing submit button
 *  - QR_SCAN: Bangla QR viewfinder with sweeping glowing laser beam
 *  - SUCCESS_RECEIPT: green checkmark pop, TrxID receipt & updated transaction history
 *
 * Works identically inside Compose Canvas previews, offline MP4 exports, and the interactive
 * Live Banking Simulator dialog.
 */
object MobileBankingPhoneRenderer {

    enum class BankingAppType(
        val key: String,
        val displayBn: String,
        val displayEn: String,
        val primaryHex: Int,
        val darkHex: Int,
        val accentHex: Int,
        val balanceText: String,
        val updatedBalanceText: String,
        val trxId: String,
        val sendLabel: String,
        val promoText: String,
        val sectionTitle: String
    ) {
        BKASH(
            key = "bkash",
            displayBn = "বিকাশ",
            displayEn = "bKash",
            primaryHex = 0xFFE2136E.toInt(),
            darkHex = 0xFFB01056.toInt(),
            accentHex = 0xFFFCE7F3.toInt(),
            balanceText = "৳ ১২,৫৮০.৫০",
            updatedBalanceText = "৳ ১০,০৮০.৫০",
            trxId = "BK9X42Q81P",
            sendLabel = "সেন্ড মানি",
            promoText = "পান আকর্ষণীয় ক্যাশব্যাক!",
            sectionTitle = "আমার বিকাশ"
        ),
        NAGAD(
            key = "nagad",
            displayBn = "নগদ",
            displayEn = "Nagad",
            primaryHex = 0xFFF25C19.toInt(),
            darkHex = 0xFFC2410C.toInt(),
            accentHex = 0xFFFFEDD5.toInt(),
            balanceText = "৳ ২৪,৩০০.০০",
            updatedBalanceText = "৳ ২১,৮০০.০০",
            trxId = "NG74K91Z02",
            sendLabel = "সেন্ড মানি",
            promoText = "রিচার্জ ও ক্যাশ আউটে ক্যাশব্যাক",
            sectionTitle = "আমার নগদ"
        ),
        ROCKET(
            key = "rocket",
            displayBn = "রকেট",
            displayEn = "Rocket",
            primaryHex = 0xFF7B1FA2.toInt(),
            darkHex = 0xFF4A148C.toInt(),
            accentHex = 0xFFF3E8FF.toInt(),
            balanceText = "৳ ১৮,৭৫০.২৫",
            updatedBalanceText = "৳ ১৬,২৫০.২৫",
            trxId = "RK5M28C419",
            sendLabel = "সেন্ড মানি",
            promoText = "রকেট অ্যাপে আকর্ষণীয় অফার!",
            sectionTitle = "আমার রকেট"
        ),
        BANK(
            key = "bank",
            displayBn = "ব্যাংক",
            displayEn = "Digital Bank",
            primaryHex = 0xFF0E4D64.toInt(),
            darkHex = 0xFF0B2A5B.toInt(),
            accentHex = 0xFFE0F2FE.toInt(),
            balanceText = "৳ ১,৪৫,২০০.৫০",
            updatedBalanceText = "৳ ১,৪২,৭০০.৫০",
            trxId = "DB88120495",
            sendLabel = "ফান্ড ট্রান্সফার",
            promoText = "৩% ডিসকাউন্ট ও ক্যাশব্যাক",
            sectionTitle = "সাম্প্রতিক লেনদেন"
        )
    }

    enum class LivePhoneScreen(val labelBn: String) {
        HOME("হোম"),
        SEND_MONEY("সেন্ড মানি"),
        QR_SCAN("QR স্ক্যান"),
        SUCCESS_RECEIPT("সফল রসিদ")
    }

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val tp = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val rect = RectF()

    fun detectApp(text: String, brandKey: String = ""): BankingAppType? {
        val bk = brandKey.lowercase()
        when {
            bk.contains("bkash") || bk.contains("বিকাশ") -> return BankingAppType.BKASH
            bk.contains("nagad") || bk.contains("নগদ") -> return BankingAppType.NAGAD
            bk.contains("rocket") || bk.contains("রকেট") || bk.contains("dbbl") -> return BankingAppType.ROCKET
            bk.contains("bank") || bk.contains("ব্যাংক") -> return BankingAppType.BANK
        }
        val lower = text.lowercase()
        val hasNonMfsNagad = listOf("নগদ টাকা", "নগদ লাভ", "নগদ আয়", "নগদ আয়", "নগদ অর্থ", "নগদ পুঁজি", "নগদ বিক্রি").any { lower.contains(it) }
        val hasNonMfsRocket = listOf("মহাকাশ", "নভোযান", "রকেট গতি", "রকেটের মতো", "রকেট লঞ্চ", "space", "rocket growth", "rocket launch", "rocket speed").any { lower.contains(it) }
        return when {
            listOf("বিকাশ", "bkash").any { com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, it) } -> BankingAppType.BKASH
            listOf("নগদ অ্যাপ", "নগদ এ", "নগদ একাউন্ট", "নগদ অ্যাকাউন্ট", "নগদ", "nagad").any { com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, it) } &&
                !hasNonMfsNagad -> BankingAppType.NAGAD
            listOf("রকেট অ্যাপ", "রকেট একাউন্ট", "রকেট অ্যাকাউন্ট", "ডাচ-বাংলা রকেট", "dbbl", "rocket").any { com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, it) } &&
                !hasNonMfsRocket -> BankingAppType.ROCKET
            listOf("ডিজিটাল ব্যাংক", "মোবাইল ব্যাংকিং", "ব্যাংক অ্যাপ", "ইন্টারনেট ব্যাংকিং", "ফান্ড ট্রান্সফার", "mobile banking", "bank app", "digital banking").any { com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, it) } ->
                BankingAppType.BANK
            listOf("সেন্ড মানি", "ক্যাশ আউট", "পেমেন্ট অ্যাপ", "qr স্ক্যান", "send money", "cash out").any { com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, it) } ->
                BankingAppType.BKASH
            else -> null
        }
    }

    fun matchAnyBankingApp(text: String, brandKey: String = ""): Boolean = detectApp(text, brandKey) != null

    /**
     * Renders a sleek iPhone Dynamic Island frame centered inside [area] keeping proper 9:19 phone aspect ratio.
     */
    fun drawLivePhoneFrame(
        canvas: Canvas,
        area: RectF,
        appType: BankingAppType,
        tf: Typeface,
        progress: Float,
        t: Float,
        forcedScreen: LivePhoneScreen? = null,
        balanceRevealedOverride: Boolean? = null,
        drawOuterGlow: Boolean = true,
        customRecipient: String = "০১৭১২-৩৪৫৬৭৮",
        customAmount: String = "৳ ২,৫০০",
        actionTitleOverride: String? = null
    ) {
        val availH = area.height().coerceAtLeast(120f)
        val availW = area.width().coerceAtLeast(64f)
        val aspect = 0.495f // Modern smartphone proportions
        var phoneH = availH * 0.96f
        var phoneW = phoneH * aspect
        if (phoneW > availW * 0.92f) {
            phoneW = availW * 0.92f
            phoneH = phoneW / aspect
        }
        val cx = area.centerX()
        val cy = area.centerY()
        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.28f).coerceIn(0f, 1f))
        val bobY = sin(t * 2.1f) * 3.5f

        val outerRect = RectF(cx - phoneW * 0.5f, cy - phoneH * 0.5f, cx + phoneW * 0.5f, cy + phoneH * 0.5f)
        val bezel = (phoneW * 0.042f).coerceIn(4f, 10f)
        val screenRect = RectF(
            outerRect.left + bezel,
            outerRect.top + bezel,
            outerRect.right - bezel,
            outerRect.bottom - bezel
        )
        val outerR = phoneW * 0.145f
        val screenR = outerR - bezel * 0.7f

        // Determine active live screen
        val cyclePos = (t % 11.2f)
        val activeScreen = forcedScreen ?: when {
            cyclePos < 4.4f -> LivePhoneScreen.HOME
            cyclePos < 7.0f -> LivePhoneScreen.SEND_MONEY
            cyclePos < 9.0f -> LivePhoneScreen.QR_SCAN
            else -> LivePhoneScreen.SUCCESS_RECEIPT
        }
        val screenPhase = if (forcedScreen != null) (t % 3.2f) / 3.2f else when (activeScreen) {
            LivePhoneScreen.HOME -> (cyclePos / 4.4f).coerceIn(0f, 1f)
            LivePhoneScreen.SEND_MONEY -> ((cyclePos - 4.4f) / 2.6f).coerceIn(0f, 1f)
            LivePhoneScreen.QR_SCAN -> ((cyclePos - 7.0f) / 2.0f).coerceIn(0f, 1f)
            LivePhoneScreen.SUCCESS_RECEIPT -> ((cyclePos - 9.0f) / 2.2f).coerceIn(0f, 1f)
        }
        val balanceRevealed = balanceRevealedOverride ?: (activeScreen == LivePhoneScreen.HOME && screenPhase >= 0.40f)

        canvas.save()
        canvas.translate(0f, bobY)
        val sc = 0.88f + 0.12f * enter
        canvas.scale(sc, sc, cx, cy)

        // Subtle ambient brand halo behind floating phone frame (NO rectangular box around it!)
        if (drawOuterGlow) {
            p.shader = null
            p.color = withAlpha(appType.primaryHex, 52)
            rect.set(outerRect.left - phoneW * 0.10f, outerRect.top + phoneH * 0.04f, outerRect.right + phoneW * 0.10f, outerRect.bottom + phoneH * 0.03f)
            canvas.drawOval(rect, p)
        }

        // Ground shadow beneath iPhone bezel
        p.color = Color.argb(120, 0, 0, 0)
        rect.set(outerRect.left + 4f, outerRect.top + 8f, outerRect.right + 4f, outerRect.bottom + 12f)
        canvas.drawRoundRect(rect, outerR, outerR, p)

        // Side metallic hardware buttons
        p.color = 0xFF334155.toInt()
        canvas.drawRoundRect(RectF(outerRect.left - 3f, outerRect.top + phoneH * 0.21f, outerRect.left + 1f, outerRect.top + phoneH * 0.28f), 2f, 2f, p)
        canvas.drawRoundRect(RectF(outerRect.left - 3f, outerRect.top + phoneH * 0.31f, outerRect.left + 1f, outerRect.top + phoneH * 0.39f), 2f, 2f, p)
        canvas.drawRoundRect(RectF(outerRect.right - 1f, outerRect.top + phoneH * 0.26f, outerRect.right + 3f, outerRect.top + phoneH * 0.36f), 2f, 2f, p)

        // Titanium-black iPhone bezel
        p.shader = LinearGradient(
            outerRect.left, outerRect.top, outerRect.right, outerRect.bottom,
            intArrayOf(0xFF475569.toInt(), 0xFF0F172A.toInt(), 0xFF1E293B.toInt(), 0xFF020617.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(outerRect, outerR, outerR, p)
        p.shader = null

        sp.color = 0x6694A3B8
        sp.strokeWidth = 1.6f
        canvas.drawRoundRect(outerRect, outerR, outerR, sp)

        // Clip strictly inside screen corners
        val clipPath = Path().apply {
            addRoundRect(screenRect, screenR, screenR, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)

        // Render active live banking screen
        when (activeScreen) {
            LivePhoneScreen.HOME -> drawHomeScreen(canvas, screenRect, appType, tf, t, screenPhase, balanceRevealed)
            LivePhoneScreen.SEND_MONEY -> drawSendMoneyScreen(
                canvas, screenRect, appType, tf, t, screenPhase,
                title = actionTitleOverride ?: appType.sendLabel,
                recipient = customRecipient,
                amount = customAmount
            )
            LivePhoneScreen.QR_SCAN -> drawQrScanScreen(canvas, screenRect, appType, tf, t)
            LivePhoneScreen.SUCCESS_RECEIPT -> drawSuccessReceiptScreen(
                canvas, screenRect, appType, tf, t, screenPhase,
                recipient = customRecipient,
                amount = customAmount
            )
        }

        // Top status bar + Dynamic Island overlaid cleanly
        val isLightStatus = true
        drawStatusBarAndDynamicIsland(canvas, screenRect, appType, tf, isLightStatus, is5G = appType == BankingAppType.BANK)

        // Bottom iPhone home indicator bar
        val indW = screenRect.width() * 0.36f
        val indH = (screenRect.height() * 0.011f).coerceIn(2.5f, 5f)
        p.color = if (activeScreen == LivePhoneScreen.QR_SCAN) 0xAAFFFFFF.toInt() else 0xCC0F172A.toInt()
        canvas.drawRoundRect(
            RectF(
                screenRect.centerX() - indW * 0.5f,
                screenRect.bottom - indH * 2.2f,
                screenRect.centerX() + indW * 0.5f,
                screenRect.bottom - indH * 1.2f
            ),
            indH * 0.5f, indH * 0.5f, p
        )

        // Subtle glass specular reflection diagonal streak across the phone screen
        path.reset()
        path.moveTo(screenRect.left, screenRect.top)
        path.lineTo(screenRect.left + screenRect.width() * 0.42f, screenRect.top)
        path.lineTo(screenRect.left + screenRect.width() * 0.14f, screenRect.bottom)
        path.lineTo(screenRect.left, screenRect.bottom)
        path.close()
        p.shader = LinearGradient(
            screenRect.left, screenRect.top, screenRect.centerX(), screenRect.bottom,
            intArrayOf(0x18FFFFFF, 0x04FFFFFF, 0x00FFFFFF), null, Shader.TileMode.CLAMP
        )
        canvas.drawPath(path, p)
        p.shader = null

        canvas.restore() // end screen clip
        canvas.restore() // end phone transform
    }

    private fun drawStatusBarAndDynamicIsland(
        canvas: Canvas,
        s: RectF,
        appType: BankingAppType,
        tf: Typeface,
        lightIcons: Boolean,
        is5G: Boolean
    ) {
        val barH = s.height() * 0.072f
        val cy = s.top + barH * 0.54f
        val fg = if (lightIcons) Color.WHITE else 0xFF0F172A.toInt()

        // Dynamic Island pill
        val diW = s.width() * 0.31f
        val diH = (barH * 0.58f).coerceIn(10f, 24f)
        val diRect = RectF(s.centerX() - diW * 0.5f, cy - diH * 0.5f, s.centerX() + diW * 0.5f, cy + diH * 0.5f)
        p.color = 0xFF000000.toInt()
        canvas.drawRoundRect(diRect, diH * 0.5f, diH * 0.5f, p)
        // Tiny front camera lens gleam
        p.color = 0xFF1E293B.toInt()
        canvas.drawCircle(diRect.right - diH * 0.52f, diRect.centerY(), diH * 0.22f, p)
        p.color = 0xFF38BDF8.toInt()
        canvas.drawCircle(diRect.right - diH * 0.54f, diRect.centerY() - diH * 0.04f, diH * 0.07f, p)

        // Left: 9:41
        tp.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        tp.textSize = (barH * 0.34f).coerceIn(7f, 13f)
        tp.color = fg
        tp.textAlign = Paint.Align.LEFT
        canvas.drawText("9:41", s.left + s.width() * 0.08f, cy + tp.textSize * 0.35f, tp)

        // Right: signal bars + 4G/5G + battery
        val rightEdge = s.right - s.width() * 0.065f
        val batW = s.width() * 0.075f
        val batH = diH * 0.52f
        sp.color = fg
        sp.strokeWidth = 1f
        canvas.drawRoundRect(RectF(rightEdge - batW, cy - batH * 0.5f, rightEdge, cy + batH * 0.5f), 2f, 2f, sp)
        p.color = fg
        canvas.drawRoundRect(RectF(rightEdge - batW + 1.5f, cy - batH * 0.5f + 1.5f, rightEdge - 2f, cy + batH * 0.5f - 1.5f), 1f, 1f, p)
        tp.textSize = (barH * 0.27f).coerceIn(5.5f, 10f)
        tp.textAlign = Paint.Align.RIGHT
        canvas.drawText(if (is5G) "5G" else "4G", rightEdge - batW - 3f, cy + tp.textSize * 0.34f, tp)
    }

    private fun drawHomeScreen(
        canvas: Canvas,
        s: RectF,
        app: BankingAppType,
        tf: Typeface,
        t: Float,
        phase: Float,
        balanceRevealed: Boolean
    ) {
        val w = s.width()
        val h = s.height()

        // Clean light app background
        p.color = if (app == BankingAppType.BANK) 0xFFF4F7FB.toInt() else 0xFFF8F9FB.toInt()
        canvas.drawRect(s, p)

        // Header height
        val headerH = when (app) {
            BankingAppType.BKASH -> h * 0.31f
            BankingAppType.NAGAD -> h * 0.26f
            BankingAppType.ROCKET -> h * 0.27f
            BankingAppType.BANK -> h * 0.33f
        }
        val headerRect = RectF(s.left, s.top, s.right, s.top + headerH)

        // Header gradient backdrop
        p.shader = LinearGradient(
            headerRect.left, headerRect.top, headerRect.right, headerRect.bottom,
            when (app) {
                BankingAppType.BKASH -> intArrayOf(0xFFE2136E.toInt(), 0xFFD81B60.toInt(), 0xFFAD1457.toInt())
                BankingAppType.NAGAD -> intArrayOf(0xFFFF6D1B.toInt(), 0xFFF25C19.toInt(), 0xFFEA4C15.toInt())
                BankingAppType.ROCKET -> intArrayOf(0xFF7B1FA2.toInt(), 0xFF6A1B9A.toInt(), 0xFF4A148C.toInt())
                BankingAppType.BANK -> intArrayOf(0xFF0A244D.toInt(), 0xFF144E63.toInt(), 0xFF0B2A5B.toInt())
            },
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(headerRect, p)
        p.shader = null

        val topContentY = s.top + h * 0.088f

        when (app) {
            BankingAppType.BKASH -> drawBkashHeaderDetails(canvas, s, headerRect, topContentY, tf, t, phase, balanceRevealed)
            BankingAppType.NAGAD -> drawNagadHeaderDetails(canvas, s, headerRect, topContentY, tf, t, phase, balanceRevealed)
            BankingAppType.ROCKET -> drawRocketHeaderDetails(canvas, s, headerRect, topContentY, tf, t, phase, balanceRevealed)
            BankingAppType.BANK -> drawBankHeaderDetails(canvas, s, headerRect, topContentY, tf, t, phase, balanceRevealed)
        }

        // White rounded sheet holding the 4×3 service grid
        val sheetTop = headerRect.bottom - h * 0.025f
        val navH = h * 0.105f
        val sheetBottom = s.bottom - navH
        val sheetRect = RectF(s.left, sheetTop, s.right, s.bottom)
        p.color = Color.WHITE
        canvas.drawRoundRect(RectF(s.left, sheetTop, s.right, sheetTop + h * 0.12f), w * 0.08f, w * 0.08f, p)
        canvas.drawRect(s.left, sheetTop + h * 0.06f, s.right, s.bottom, p)

        // Nagad wraps its 4x3 grid in a subtle elevated inner card
        val gridTop = if (app == BankingAppType.NAGAD) sheetTop + h * 0.022f else sheetTop + h * 0.024f
        val gridH = (sheetBottom - gridTop) * if (app == BankingAppType.BANK) 0.50f else 0.56f
        val gridRect = RectF(s.left + w * 0.04f, gridTop, s.right - w * 0.04f, gridTop + gridH)

        if (app == BankingAppType.NAGAD) {
            p.color = 0x10000000
            canvas.drawRoundRect(RectF(gridRect.left, gridRect.top + 3f, gridRect.right, gridRect.bottom + 3f), 10f, 10f, p)
            p.color = Color.WHITE
            canvas.drawRoundRect(gridRect, 10f, 10f, p)
        }

        drawServiceGrid4x3(canvas, gridRect, app, tf, t)

        // Lower section ("আমার বিকাশ" / "আমার নগদ" / "আমার রকেট" / "সাম্প্রতিক লেনদেন")
        val lowerTop = gridRect.bottom + h * 0.018f
        val lowerRect = RectF(s.left + w * 0.045f, lowerTop, s.right - w * 0.045f, sheetBottom - h * 0.012f)
        if (app == BankingAppType.BANK) {
            drawBankRecentTransactions(canvas, lowerRect, tf)
        } else {
            drawMyAppSectionAndBanner(canvas, lowerRect, app, tf, t)
        }

        // Bottom navigation bar with floating QR button
        drawBottomNavBar(canvas, s, navH, app, tf, t)
    }

    private fun drawBkashHeaderDetails(
        canvas: Canvas,
        s: RectF,
        hr: RectF,
        topY: Float,
        tf: Typeface,
        t: Float,
        phase: Float,
        balanceRevealed: Boolean
    ) {
        val w = s.width()
        // Scenic pink village hills, sun & river silhouette matching the attached bKash screenshot
        p.color = 0x33FDE047
        canvas.drawCircle(hr.centerX(), hr.bottom - hr.height() * 0.28f, w * 0.14f, p)
        // Distant hills
        path.reset()
        path.moveTo(hr.left, hr.bottom)
        path.lineTo(hr.left, hr.bottom - hr.height() * 0.34f)
        path.quadTo(hr.left + w * 0.28f, hr.bottom - hr.height() * 0.48f, hr.centerX(), hr.bottom - hr.height() * 0.28f)
        path.quadTo(hr.right - w * 0.24f, hr.bottom - hr.height() * 0.46f, hr.right, hr.bottom - hr.height() * 0.30f)
        path.lineTo(hr.right, hr.bottom)
        path.close()
        p.color = 0x44FF80AB
        canvas.drawPath(path, p)
        // Deeper foreground valley + bright river path
        path.reset()
        path.moveTo(hr.left, hr.bottom)
        path.lineTo(hr.left, hr.bottom - hr.height() * 0.18f)
        path.lineTo(hr.right, hr.bottom - hr.height() * 0.22f)
        path.lineTo(hr.right, hr.bottom)
        path.close()
        p.color = 0x55880E4F
        canvas.drawPath(path, p)
        path.reset()
        path.moveTo(hr.centerX() - w * 0.03f, hr.bottom - hr.height() * 0.24f)
        path.quadTo(hr.centerX() + w * 0.05f, hr.bottom - hr.height() * 0.12f, hr.centerX() - w * 0.16f, hr.bottom)
        path.lineTo(hr.centerX() + w * 0.16f, hr.bottom)
        path.quadTo(hr.centerX() + w * 0.09f, hr.bottom - hr.height() * 0.12f, hr.centerX() + w * 0.03f, hr.bottom - hr.height() * 0.24f)
        path.close()
        p.color = 0x77FCE7F3
        canvas.drawPath(path, p)
        // Tiny village hut silhouettes on riverbanks
        p.color = 0xAA880E4F.toInt()
        canvas.drawRect(hr.left + w * 0.15f, hr.bottom - hr.height() * 0.23f, hr.left + w * 0.26f, hr.bottom - hr.height() * 0.16f, p)
        path.reset()
        path.moveTo(hr.left + w * 0.13f, hr.bottom - hr.height() * 0.23f)
        path.lineTo(hr.left + w * 0.205f, hr.bottom - hr.height() * 0.30f)
        path.lineTo(hr.left + w * 0.28f, hr.bottom - hr.height() * 0.23f)
        path.close()
        canvas.drawPath(path, p)

        // Avatar circle
        val avR = w * 0.082f
        val avCx = s.left + w * 0.125f
        val avCy = topY + avR * 1.1f
        drawMiniAvatar(canvas, avCx, avCy, avR, 0xFFFCE7F3.toInt())

        // User name
        tp.typeface = tf
        tp.isFakeBoldText = true
        tp.textAlign = Paint.Align.LEFT
        tp.color = Color.WHITE
        tp.textSize = (w * 0.056f).coerceIn(8f, 14f)
        canvas.drawText("মোঃ মারুফ হোসেন", avCx + avR * 1.3f, avCy - avR * 0.12f, tp)

        // Balance pill ("৳ ব্যালেন্স দেখুন" -> animated reveal!)
        val pillLeft = avCx + avR * 1.3f
        val pillW = w * 0.44f
        val pillH = avR * 0.96f
        val pillRect = RectF(pillLeft, avCy + avR * 0.08f, pillLeft + pillW, avCy + avR * 0.08f + pillH)
        p.color = Color.WHITE
        canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, p)
        // Small pink ৳ circle inside pill
        val symR = pillH * 0.36f
        p.color = 0xFFE2136E.toInt()
        canvas.drawCircle(pillRect.left + symR + 3f, pillRect.centerY(), symR, p)
        tp.color = Color.WHITE
        tp.textAlign = Paint.Align.CENTER
        tp.textSize = symR * 1.25f
        canvas.drawText("৳", pillRect.left + symR + 3f, pillRect.centerY() + tp.textSize * 0.35f, tp)

        tp.color = 0xFFE2136E.toInt()
        tp.textAlign = Paint.Align.LEFT
        tp.textSize = (pillH * 0.44f).coerceIn(6.5f, 11f)
        val balStr = if (balanceRevealed) BankingAppType.BKASH.balanceText else "ব্যালেন্স দেখুন"
        canvas.drawText(balStr, pillRect.left + symR * 2.5f + 4f, pillRect.centerY() + tp.textSize * 0.34f, tp)

        drawTapRippleIfNeeded(canvas, pillRect.centerX(), pillRect.centerY(), pillH * 1.1f, phase, balanceRevealed)

        // Right circular search & bird logo icons
        val icR = w * 0.058f
        val birdCx = s.right - w * 0.105f
        val searchCx = birdCx - icR * 2.45f
        p.color = Color.WHITE
        canvas.drawCircle(searchCx, avCy, icR, p)
        canvas.drawCircle(birdCx, avCy, icR, p)
        sp.color = 0xFF475569.toInt()
        sp.strokeWidth = (icR * 0.15f).coerceAtLeast(1.2f)
        canvas.drawCircle(searchCx - icR * 0.10f, avCy - icR * 0.10f, icR * 0.32f, sp)
        canvas.drawLine(searchCx + icR * 0.12f, avCy + icR * 0.12f, searchCx + icR * 0.38f, avCy + icR * 0.38f, sp)
        // Mini bKash bird mark
        drawTinyBkashBird(canvas, birdCx, avCy, icR * 0.65f, 0xFFE2136E.toInt())
    }

    private fun drawNagadHeaderDetails(
        canvas: Canvas,
        s: RectF,
        hr: RectF,
        topY: Float,
        tf: Typeface,
        t: Float,
        phase: Float,
        balanceRevealed: Boolean
    ) {
        val w = s.width()
        val badgeH = w * 0.125f
        val badgeRect = RectF(s.left, topY, s.left + w * 0.36f, topY + badgeH)
        p.color = Color.WHITE
        canvas.drawRoundRect(RectF(badgeRect.left - 8f, badgeRect.top, badgeRect.right, badgeRect.bottom), badgeH * 0.36f, badgeH * 0.36f, p)
        // Orange swirl emblem
        val emR = badgeH * 0.34f
        val emCx = badgeRect.left + emR + 6f
        p.color = 0xFFF25C19.toInt()
        canvas.drawCircle(emCx, badgeRect.centerY(), emR, p)
        p.color = 0xFFFDE047.toInt()
        canvas.drawArc(RectF(emCx - emR * 0.72f, badgeRect.centerY() - emR * 0.72f, emCx + emR * 0.72f, badgeRect.centerY() + emR * 0.72f), -40f, 190f, true, p)
        tp.typeface = tf
        tp.isFakeBoldText = true
        tp.color = 0xFFD92D20.toInt()
        tp.textAlign = Paint.Align.LEFT
        tp.textSize = (badgeH * 0.48f).coerceIn(8f, 14f)
        canvas.drawText("নগদ", emCx + emR + 5f, badgeRect.centerY() + tp.textSize * 0.34f, tp)

        // Greeting next to logo badge
        tp.color = Color.WHITE
        tp.textSize = (w * 0.042f).coerceIn(6.5f, 10f)
        tp.isFakeBoldText = false
        canvas.drawText("শুভ দিন,", badgeRect.right + w * 0.03f, badgeRect.top + badgeH * 0.40f, tp)
        tp.isFakeBoldText = true
        tp.textSize = (w * 0.052f).coerceIn(7.5f, 12.5f)
        canvas.drawText("মারুফ হোসেন", badgeRect.right + w * 0.03f, badgeRect.bottom - badgeH * 0.14f, tp)

        // Right avatar + bell
        val avR = w * 0.064f
        drawMiniAvatar(canvas, s.right - w * 0.095f, badgeRect.centerY(), avR, 0xFFFFEDD5.toInt())

        // Translucent balance pill centered below
        val pillW = w * 0.62f
        val pillH = w * 0.105f
        val pillY = badgeRect.bottom + hr.height() * 0.12f
        val pillRect = RectF(s.centerX() - pillW * 0.5f, pillY, s.centerX() + pillW * 0.5f, pillY + pillH)
        p.color = 0x44FFFFFF
        canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, p)
        sp.color = 0x88FFFFFF.toInt()
        sp.strokeWidth = 1f
        canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, sp)
        p.color = 0xFFFDE047.toInt()
        canvas.drawCircle(pillRect.left + pillH * 0.52f, pillRect.centerY(), pillH * 0.34f, p)
        tp.color = 0xFFC2410C.toInt()
        tp.textAlign = Paint.Align.CENTER
        tp.textSize = pillH * 0.46f
        canvas.drawText("৳", pillRect.left + pillH * 0.52f, pillRect.centerY() + tp.textSize * 0.35f, tp)

        tp.color = Color.WHITE
        tp.textSize = (pillH * 0.40f).coerceIn(6.5f, 11f)
        val txt = if (balanceRevealed) BankingAppType.NAGAD.balanceText else "ট্যাপ করুন ব্যালেন্স জানতে"
        canvas.drawText(txt, pillRect.centerX() + pillH * 0.24f, pillRect.centerY() + tp.textSize * 0.34f, tp)

        drawTapRippleIfNeeded(canvas, pillRect.centerX(), pillRect.centerY(), pillH * 1.1f, phase, balanceRevealed)
    }

    private fun drawRocketHeaderDetails(
        canvas: Canvas,
        s: RectF,
        hr: RectF,
        topY: Float,
        tf: Typeface,
        t: Float,
        phase: Float,
        balanceRevealed: Boolean
    ) {
        val w = s.width()
        // Paper plane + রকেট mark
        val lx = s.left + w * 0.08f
        p.color = Color.WHITE
        path.reset()
        path.moveTo(lx, topY + w * 0.06f)
        path.lineTo(lx + w * 0.14f, topY)
        path.lineTo(lx + w * 0.075f, topY + w * 0.11f)
        path.close()
        canvas.drawPath(path, p)
        tp.typeface = tf
        tp.isFakeBoldText = true
        tp.color = Color.WHITE
        tp.textAlign = Paint.Align.LEFT
        tp.textSize = (w * 0.074f).coerceIn(10f, 18f)
        canvas.drawText("রকেট", lx, topY + w * 0.14f, tp)

        // Avatar right
        drawMiniAvatar(canvas, s.right - w * 0.095f, topY + w * 0.065f, w * 0.062f, 0xFFF3E8FF.toInt())

        // Welcome + name
        tp.isFakeBoldText = false
        tp.textSize = (w * 0.042f).coerceIn(6.5f, 10f)
        canvas.drawText("স্বাগতম,", lx, topY + w * 0.22f, tp)
        tp.isFakeBoldText = true
        tp.textSize = (w * 0.062f).coerceIn(9f, 15f)
        canvas.drawText("মারুফ হোসেন", lx, topY + w * 0.295f, tp)

        // Balance pill
        val pillW = w * 0.62f
        val pillH = w * 0.105f
        val pillY = hr.bottom - pillH - s.height() * 0.036f
        val pillRect = RectF(s.centerX() - pillW * 0.5f, pillY, s.centerX() + pillW * 0.5f, pillY + pillH)
        p.color = 0xFF8E24AA.toInt()
        canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, p)
        sp.color = 0x99E1BEE7.toInt()
        sp.strokeWidth = 1f
        canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, sp)
        p.color = Color.WHITE
        canvas.drawCircle(pillRect.left + pillH * 0.5f, pillRect.centerY(), pillH * 0.34f, p)
        tp.color = 0xFF7B1FA2.toInt()
        tp.textAlign = Paint.Align.CENTER
        tp.textSize = pillH * 0.46f
        canvas.drawText("৳", pillRect.left + pillH * 0.5f, pillRect.centerY() + tp.textSize * 0.35f, tp)

        tp.color = Color.WHITE
        tp.textSize = (pillH * 0.40f).coerceIn(6.5f, 11f)
        val txt = if (balanceRevealed) BankingAppType.ROCKET.balanceText else "ট্যাপ করুন ব্যালেন্স জানতে"
        canvas.drawText(txt, pillRect.centerX() + pillH * 0.22f, pillRect.centerY() + tp.textSize * 0.34f, tp)

        drawTapRippleIfNeeded(canvas, pillRect.centerX(), pillRect.centerY(), pillH * 1.1f, phase, balanceRevealed)
    }

    private fun drawBankHeaderDetails(
        canvas: Canvas,
        s: RectF,
        hr: RectF,
        topY: Float,
        tf: Typeface,
        t: Float,
        phase: Float,
        balanceRevealed: Boolean
    ) {
        val w = s.width()
        // Greeting left + Bank emblem center + avatar right
        tp.typeface = tf
        tp.textAlign = Paint.Align.LEFT
        tp.isFakeBoldText = false
        tp.color = 0xFFE2E8F0.toInt()
        tp.textSize = (w * 0.042f).coerceIn(6.5f, 10f)
        canvas.drawText("স্বাগতম,", s.left + w * 0.06f, topY + w * 0.055f, tp)
        tp.isFakeBoldText = true
        tp.color = Color.WHITE
        tp.textSize = (w * 0.056f).coerceIn(8f, 13f)
        canvas.drawText("মারুফ হোসেন", s.left + w * 0.06f, topY + w * 0.125f, tp)

        // Bank logo center
        val bSize = w * 0.092f
        val bx = s.centerX() - bSize * 0.7f
        p.shader = LinearGradient(bx, topY + 2f, bx + bSize, topY + bSize + 2f, intArrayOf(0xFF38BDF8.toInt(), 0xFF0369A1.toInt(), 0xFFF59E0B.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(bx, topY + 2f, bx + bSize, topY + bSize + 2f), 6f, 6f, p)
        p.shader = null
        tp.textSize = (w * 0.056f).coerceIn(8f, 13f)
        canvas.drawText("ব্যাংক", bx + bSize + 5f, topY + bSize * 0.62f, tp)
        drawMiniAvatar(canvas, s.right - w * 0.09f, topY + w * 0.065f, w * 0.056f, 0xFFE0F2FE.toInt())

        // Glassmorphic Savings Account card matching screenshot
        val cardRect = RectF(s.left + w * 0.05f, topY + w * 0.175f, s.right - w * 0.05f, hr.bottom - s.height() * 0.042f)
        p.color = 0x30FFFFFF
        canvas.drawRoundRect(cardRect, 12f, 12f, p)
        sp.color = 0x55FFFFFF
        sp.strokeWidth = 1f
        canvas.drawRoundRect(cardRect, 12f, 12f, sp)

        tp.textAlign = Paint.Align.LEFT
        tp.isFakeBoldText = false
        tp.color = 0xFFE0F2FE.toInt()
        tp.textSize = (cardRect.height() * 0.175f).coerceIn(6f, 10f)
        canvas.drawText("সেভিংস অ্যাকাউন্ট (****১২৩৪)", cardRect.left + 10f, cardRect.top + cardRect.height() * 0.28f, tp)

        // Balance value (mask or reveal)
        tp.isFakeBoldText = true
        tp.color = Color.WHITE
        tp.textSize = (cardRect.height() * 0.28f).coerceIn(9f, 16f)
        val balTxt = if (balanceRevealed) BankingAppType.BANK.balanceText else "৳ •,••,•••.••"
        canvas.drawText(balTxt, cardRect.left + 10f, cardRect.top + cardRect.height() * 0.64f, tp)
        tp.isFakeBoldText = false
        tp.color = 0xFFBAE6FD.toInt()
        tp.textSize = (cardRect.height() * 0.145f).coerceIn(5.5f, 8.5f)
        canvas.drawText("ব্যালেন্স দেখুন", cardRect.left + 10f, cardRect.bottom - cardRect.height() * 0.12f, tp)

        // 3 quick white square buttons right side (টাকা পাঠান, স্টেটমেন্ট, কার্ডসমূহ)
        val btnSize = (cardRect.height() * 0.42f).coerceIn(14f, 28f)
        val btnGap = 5f
        val startBtnX = cardRect.right - 8f - (btnSize * 3 + btnGap * 2)
        val btnY = cardRect.centerY() - btnSize * 0.56f
        val quickGlyphs = listOf("⇄", "▤", "▭")
        val quickLabels = listOf("পাঠান", "রসিদ", "কার্ড")
        for (i in 0..2) {
            val br = RectF(startBtnX + i * (btnSize + btnGap), btnY, startBtnX + i * (btnSize + btnGap) + btnSize, btnY + btnSize)
            p.color = Color.WHITE
            canvas.drawRoundRect(br, 6f, 6f, p)
            tp.color = 0xFF0E4D64.toInt()
            tp.textAlign = Paint.Align.CENTER
            tp.isFakeBoldText = true
            tp.textSize = btnSize * 0.54f
            canvas.drawText(quickGlyphs[i], br.centerX(), br.centerY() + tp.textSize * 0.34f, tp)
            tp.color = 0xFFE0F2FE.toInt()
            tp.isFakeBoldText = false
            tp.textSize = (cardRect.height() * 0.12f).coerceIn(4.8f, 7.5f)
            canvas.drawText(quickLabels[i], br.centerX(), br.bottom + tp.textSize * 1.25f, tp)
        }

        drawTapRippleIfNeeded(canvas, cardRect.left + cardRect.width() * 0.28f, cardRect.centerY(), btnSize * 1.15f, phase, balanceRevealed)
    }

    private fun drawServiceGrid4x3(
        canvas: Canvas,
        grid: RectF,
        app: BankingAppType,
        tf: Typeface,
        t: Float
    ) {
        val labels = when (app) {
            BankingAppType.BKASH -> listOf(
                "সেন্ড মানি", "রিচার্জ", "ক্যাশ আউট", "পেমেন্ট",
                "অ্যাড মানি", "পে বিল", "সেভিংস", "লোন",
                "ইনস্যুরেন্স", "রেমিট্যান্স", "এডুকেশন", "টিকেট"
            )
            BankingAppType.NAGAD -> listOf(
                "সেন্ড মানি", "ক্যাশ আউট", "রিচার্জ", "অ্যাড মানি",
                "ডিপিএস", "বিল পে", "মার্চেন্ট পে", "ইএমআই",
                "ডোনেশন", "ইনস্যুরেন্স", "টিকেট", "অন্যান্য"
            )
            BankingAppType.ROCKET -> listOf(
                "সেন্ড মানি", "ক্যাশ আউট", "রিচার্জ", "মার্চেন্ট",
                "বিল পে", "ব্যাংক টু", "ক্যাশ ইন", "অ্যাড মানি",
                "সেভিংস", "রেমিট্যান্স", "লোন", "অন্যান্য"
            )
            BankingAppType.BANK -> listOf(
                "ট্রান্সফার", "রিচার্জ", "কার্ড পে", "ডিপিএস",
                "বিল পে", "কিউআর পে", "লোন/ঋণ", "ই-ট্যাক্স",
                "চেক বই", "এমএফএস", "রেমিট্যান্স", "অন্যান্য"
            )
        }
        val iconColors = when (app) {
            BankingAppType.BKASH -> intArrayOf(
                0xFFE11D48.toInt(), 0xFF10B981.toInt(), 0xFF06B6D4.toInt(), 0xFFF59E0B.toInt(),
                0xFF9333EA.toInt(), 0xFF16A34A.toInt(), 0xFFDB2777.toInt(), 0xFFB45309.toInt(),
                0xFF0284C7.toInt(), 0xFFE2136E.toInt(), 0xFF475569.toInt(), 0xFF2563EB.toInt()
            )
            BankingAppType.NAGAD -> intArrayOf(
                0xFFF25C19.toInt(), 0xFFEA580C.toInt(), 0xFFDC2626.toInt(), 0xFFF59E0B.toInt(),
                0xFFEA580C.toInt(), 0xFF64748B.toInt(), 0xFFF97316.toInt(), 0xFF0F766E.toInt(),
                0xFFE11D48.toInt(), 0xFF475569.toInt(), 0xFF0284C7.toInt(), 0xFF64748B.toInt()
            )
            BankingAppType.ROCKET -> intArrayOf(
                0xFF7B1FA2.toInt(), 0xFF9C27B0.toInt(), 0xFFAB47BC.toInt(), 0xFFF97316.toInt(),
                0xFF8E24AA.toInt(), 0xFF6D28D9.toInt(), 0xFF7E22CE.toInt(), 0xFF9333EA.toInt(),
                0xFFD946EF.toInt(), 0xFF6366F1.toInt(), 0xFFB45309.toInt(), 0xFF7B1FA2.toInt()
            )
            BankingAppType.BANK -> intArrayOf(
                0xFF0E4D64.toInt(), 0xFF0284C7.toInt(), 0xFF1D4ED8.toInt(), 0xFF0F766E.toInt(),
                0xFF16A34A.toInt(), 0xFF0B2A5B.toInt(), 0xFFB45309.toInt(), 0xFF0369A1.toInt(),
                0xFF475569.toInt(), 0xFFE2136E.toInt(), 0xFF0284C7.toInt(), 0xFF334155.toInt()
            )
        }
        val glyphs = listOf("৳", "▯", "⇩", "□", "⊕", "⚡", "◉", "⬡", "♡", "✈", "⊞", "⋯")

        val cols = 4
        val rows = 3
        val cellW = grid.width() / cols
        val cellH = grid.height() / rows
        val activeHighlight = ((t * 1.6f).toInt()) % 12

        for (i in 0 until 12) {
            val col = i % cols
            val row = i / cols
            val cx = grid.left + col * cellW + cellW * 0.5f
            val cy = grid.top + row * cellH + cellH * 0.40f
            val iconR = (min(cellW, cellH) * 0.27f).coerceIn(6f, 16f)

            // Rocket wraps each icon in a subtle rounded bordered tile
            if (app == BankingAppType.ROCKET) {
                val tile = RectF(cx - cellW * 0.42f, grid.top + row * cellH + 3f, cx + cellW * 0.42f, grid.top + (row + 1) * cellH - 3f)
                p.color = if (i == activeHighlight) 0xFFF3E8FF.toInt() else Color.WHITE
                canvas.drawRoundRect(tile, 6f, 6f, p)
                sp.color = 0xFFE2E8F0.toInt()
                sp.strokeWidth = 0.8f
                canvas.drawRoundRect(tile, 6f, 6f, sp)
            }

            // Soft circular tint behind each vector glyph
            val colHex = iconColors[i]
            p.color = withAlpha(colHex, if (i == activeHighlight) 52 else 28)
            canvas.drawCircle(cx, cy, iconR * if (i == activeHighlight) 1.12f else 1.0f, p)

            tp.typeface = tf
            tp.isFakeBoldText = true
            tp.textAlign = Paint.Align.CENTER
            tp.color = colHex
            tp.textSize = iconR * 1.12f
            canvas.drawText(glyphs[i], cx, cy + tp.textSize * 0.34f, tp)

            // Bengali label below icon
            tp.isFakeBoldText = false
            tp.color = 0xFF1E293B.toInt()
            tp.textSize = (cellH * 0.21f).coerceIn(5.0f, 8.2f)
            val txt = android.text.TextUtils.ellipsize(labels[i], tp, cellW - 2f, android.text.TextUtils.TruncateAt.END).toString()
            canvas.drawText(txt, cx, cy + iconR + tp.textSize * 1.25f, tp)
        }

        // bKash floating "আরো দেখুন ▾" pill matching attached screenshot
        if (app == BankingAppType.BKASH) {
            val mw = grid.width() * 0.36f
            val mh = (grid.height() * 0.13f).coerceIn(10f, 16f)
            val mr = RectF(grid.centerX() - mw * 0.5f, grid.bottom - mh * 0.6f, grid.centerX() + mw * 0.5f, grid.bottom + mh * 0.4f)
            p.color = 0x18000000
            canvas.drawRoundRect(RectF(mr.left, mr.top + 1.5f, mr.right, mr.bottom + 1.5f), mh * 0.5f, mh * 0.5f, p)
            p.color = Color.WHITE
            canvas.drawRoundRect(mr, mh * 0.5f, mh * 0.5f, p)
            tp.color = 0xFFE2136E.toInt()
            tp.isFakeBoldText = true
            tp.textSize = mh * 0.56f
            canvas.drawText("আরো দেখুন ▾", mr.centerX(), mr.centerY() + tp.textSize * 0.34f, tp)
        }
    }

    private fun drawMyAppSectionAndBanner(
        canvas: Canvas,
        area: RectF,
        app: BankingAppType,
        tf: Typeface,
        t: Float
    ) {
        val h = area.height()
        // Section Title
        tp.typeface = tf
        tp.isFakeBoldText = true
        tp.textAlign = Paint.Align.LEFT
        tp.color = 0xFF0F172A.toInt()
        tp.textSize = (h * 0.15f).coerceIn(6.5f, 11f)
        canvas.drawText(app.sectionTitle, area.left, area.top + tp.textSize, tp)

        // Small shortcut tiles row
        val rowTop = area.top + tp.textSize * 1.45f
        val rowH = h * 0.34f
        val tileW = (area.width() - 8f) / 3f
        val shorts = when (app) {
            BankingAppType.BKASH -> listOf("প্রিয় নম্বর", "প্রিয় এজেন্ট", "ক্যাশব্যাক")
            BankingAppType.NAGAD -> listOf("প্রিয় নম্বর", "ইতিহাস", "লিমিট")
            else -> listOf("প্রিয় নম্বর", "বিবরণ", "লিমিট ও চার্জ")
        }
        shorts.forEachIndexed { idx, label ->
            val tr = RectF(area.left + idx * (tileW + 4f), rowTop, area.left + idx * (tileW + 4f) + tileW, rowTop + rowH)
            p.color = 0xFFF8FAFC.toInt()
            canvas.drawRoundRect(tr, 6f, 6f, p)
            sp.color = 0xFFE2E8F0.toInt()
            sp.strokeWidth = 0.8f
            canvas.drawRoundRect(tr, 6f, 6f, sp)
            p.color = withAlpha(app.primaryHex, 40)
            canvas.drawCircle(tr.centerX(), tr.top + tr.height() * 0.38f, (tr.height() * 0.22f).coerceIn(4f, 8f), p)
            tp.color = 0xFF334155.toInt()
            tp.isFakeBoldText = false
            tp.textAlign = Paint.Align.CENTER
            tp.textSize = (tr.height() * 0.25f).coerceIn(4.8f, 7.2f)
            canvas.drawText(label, tr.centerX(), tr.bottom - tr.height() * 0.14f, tp)
        }

        // Cashback promo banner matching user's 3 MFS screenshots
        val banTop = rowTop + rowH + 5f
        val banRect = RectF(area.left, banTop, area.right, area.bottom)
        if (banRect.height() >= 12f) {
            p.shader = LinearGradient(
                banRect.left, banRect.top, banRect.right, banRect.bottom,
                intArrayOf(app.accentHex, withAlpha(app.primaryHex, 200)),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(banRect, 8f, 8f, p)
            p.shader = null
            tp.color = app.darkHex
            tp.isFakeBoldText = true
            tp.textAlign = Paint.Align.LEFT
            tp.textSize = (banRect.height() * 0.32f).coerceIn(5.5f, 9f)
            canvas.drawText(app.promoText, banRect.left + 8f, banRect.centerY() + tp.textSize * 0.32f, tp)
        }
    }

    private fun drawBankRecentTransactions(
        canvas: Canvas,
        area: RectF,
        tf: Typeface
    ) {
        val h = area.height()
        tp.typeface = tf
        tp.isFakeBoldText = true
        tp.textAlign = Paint.Align.LEFT
        tp.color = 0xFF0F172A.toInt()
        tp.textSize = (h * 0.14f).coerceIn(6.5f, 10f)
        canvas.drawText("সাম্প্রতিক লেনদেন", area.left, area.top + tp.textSize, tp)

        val rowsTop = area.top + tp.textSize * 1.45f
        val rowH = ((area.bottom - rowsTop) / 3f).coerceAtLeast(10f)
        val items = listOf(
            Triple("এটিএম উইথড্রয়াল", "৳ ৫,০০০", 0xFFDC2626.toInt()),
            Triple("মোবাইল রিচার্জ", "৳ ৫০০", 0xFF0F172A.toInt()),
            Triple("ফান্ড ট্রান্সফার (মারুফ)", "৳ ১২,০০০", 0xFF059669.toInt())
        )
        items.forEachIndexed { idx, (title, amt, col) ->
            val y = rowsTop + idx * rowH
            val cr = RectF(area.left, y + 1f, area.right, y + rowH - 2f)
            p.color = Color.WHITE
            canvas.drawRoundRect(cr, 5f, 5f, p)
            sp.color = 0xFFE2E8F0.toInt()
            sp.strokeWidth = 0.7f
            canvas.drawRoundRect(cr, 5f, 5f, sp)
            tp.isFakeBoldText = false
            tp.color = 0xFF1E293B.toInt()
            tp.textAlign = Paint.Align.LEFT
            tp.textSize = (cr.height() * 0.44f).coerceIn(5.0f, 8.0f)
            canvas.drawText(title, cr.left + 6f, cr.centerY() + tp.textSize * 0.34f, tp)
            tp.isFakeBoldText = true
            tp.color = col
            tp.textAlign = Paint.Align.RIGHT
            canvas.drawText(amt, cr.right - 6f, cr.centerY() + tp.textSize * 0.34f, tp)
        }
    }

    private fun drawBottomNavBar(
        canvas: Canvas,
        s: RectF,
        navH: Float,
        app: BankingAppType,
        tf: Typeface,
        t: Float
    ) {
        val top = s.bottom - navH
        p.color = Color.WHITE
        canvas.drawRect(s.left, top, s.right, s.bottom, p)
        sp.color = 0xFFE2E8F0.toInt()
        sp.strokeWidth = 1f
        canvas.drawLine(s.left, top, s.right, top, sp)

        val qrR = (navH * 0.44f).coerceIn(10f, 20f)
        val qrCy = top + navH * 0.14f
        // Elevated center QR Scan circle matching all 4 screenshots!
        p.color = if (app == BankingAppType.NAGAD) 0xFF64748B.toInt() else app.primaryHex
        canvas.drawCircle(s.centerX(), qrCy, qrR, p)
        sp.color = Color.WHITE
        sp.strokeWidth = 1.6f
        canvas.drawCircle(s.centerX(), qrCy, qrR, sp)
        tp.typeface = Typeface.DEFAULT_BOLD
        tp.color = Color.WHITE
        tp.textAlign = Paint.Align.CENTER
        tp.textSize = qrR * 0.72f
        canvas.drawText("QR", s.centerX(), qrCy + tp.textSize * 0.35f, tp)

        val navLabels = when (app) {
            BankingAppType.BKASH -> listOf("হোম", "QR স্ক্যান", "ইনবক্স")
            BankingAppType.NAGAD -> listOf("হোম", "QR স্ক্যান", "হিস্ট্রি")
            BankingAppType.ROCKET -> listOf("হোম", "QR স্ক্যান", "প্রোফাইল")
            BankingAppType.BANK -> listOf("হোম", "QR স্ক্যান", "কার্ড")
        }
        tp.typeface = tf
        tp.isFakeBoldText = true
        tp.textSize = (navH * 0.19f).coerceIn(4.8f, 7.2f)
        val xs = listOf(s.left + s.width() * 0.19f, s.centerX(), s.right - s.width() * 0.19f)
        navLabels.forEachIndexed { idx, lbl ->
            tp.color = if (idx == 0) app.primaryHex else 0xFF64748B.toInt()
            canvas.drawText(lbl, xs[idx], s.bottom - navH * 0.36f, tp)
        }
    }

    private fun drawSendMoneyScreen(
        canvas: Canvas,
        s: RectF,
        app: BankingAppType,
        tf: Typeface,
        t: Float,
        phase: Float,
        title: String,
        recipient: String,
        amount: String
    ) {
        val w = s.width()
        val h = s.height()
        p.color = 0xFFF8FAFC.toInt()
        canvas.drawRect(s, p)

        // Colored app header bar
        val hdrH = h * 0.18f
        p.color = app.primaryHex
        canvas.drawRect(s.left, s.top, s.right, s.top + hdrH, p)
        tp.typeface = tf
        tp.isFakeBoldText = true
        tp.textAlign = Paint.Align.CENTER
        tp.color = Color.WHITE
        tp.textSize = (w * 0.068f).coerceIn(9f, 15f)
        canvas.drawText(title, s.centerX(), s.top + hdrH * 0.78f, tp)

        val pad = w * 0.075f
        var curY = s.top + hdrH + h * 0.045f

        // Recipient animated typing field
        val rChars = (recipient.length * (phase / 0.34f).coerceIn(0.2f, 1f)).toInt().coerceIn(1, recipient.length)
        drawInputCard(canvas, RectF(s.left + pad, curY, s.right - pad, curY + h * 0.125f), "প্রাপকের নম্বর", recipient.take(rChars), app.primaryHex, tf)
        curY += h * 0.155f

        // Amount animated typing field
        val amtChars = (amount.length * ((phase - 0.25f) / 0.32f).coerceIn(0f, 1f)).toInt()
        val amtShown = if (amtChars > 0) amount.take(amtChars) else "৳ "
        drawInputCard(canvas, RectF(s.left + pad, curY, s.right - pad, curY + h * 0.125f), "টাকার পরিমাণ", amtShown, app.primaryHex, tf)
        curY += h * 0.155f

        // PIN entry dots filling sequentially
        val pinCard = RectF(s.left + pad, curY, s.right - pad, curY + h * 0.13f)
        p.color = Color.WHITE
        canvas.drawRoundRect(pinCard, 10f, 10f, p)
        sp.color = 0xFFCBD5E1.toInt()
        sp.strokeWidth = 1f
        canvas.drawRoundRect(pinCard, 10f, 10f, sp)
        tp.color = 0xFF64748B.toInt()
        tp.textAlign = Paint.Align.LEFT
        tp.isFakeBoldText = false
        tp.textSize = (pinCard.height() * 0.24f).coerceIn(5.5f, 8.5f)
        canvas.drawText("গোপন পিন (PIN)", pinCard.left + 8f, pinCard.top + pinCard.height() * 0.32f, tp)

        val dots = if (app == BankingAppType.ROCKET) 4 else 5
        val filled = (((phase - 0.45f) / 0.40f).coerceIn(0f, 1f) * dots).toInt()
        val dotGap = (pinCard.width() * 0.56f) / dots
        val startDx = pinCard.centerX() - dotGap * (dots - 1) * 0.5f
        for (i in 0 until dots) {
            p.color = if (i < filled) app.primaryHex else 0xFFCBD5E1.toInt()
            canvas.drawCircle(startDx + i * dotGap, pinCard.top + pinCard.height() * 0.68f, (pinCard.height() * 0.11f).coerceIn(3f, 6f), p)
        }
        curY += h * 0.165f

        // Pulsing Send / Confirm button
        val btnPulse = 1f + sin(t * 7f) * 0.025f
        val btnRect = RectF(s.left + pad, curY, s.right - pad, curY + h * 0.095f)
        canvas.save()
        canvas.scale(btnPulse, btnPulse, btnRect.centerX(), btnRect.centerY())
        p.color = app.primaryHex
        canvas.drawRoundRect(btnRect, btnRect.height() * 0.5f, btnRect.height() * 0.5f, p)
        tp.color = Color.WHITE
        tp.isFakeBoldText = true
        tp.textAlign = Paint.Align.CENTER
        tp.textSize = (btnRect.height() * 0.42f).coerceIn(7f, 12f)
        canvas.drawText("কনফার্ম করুন ➔", btnRect.centerX(), btnRect.centerY() + tp.textSize * 0.34f, tp)
        canvas.restore()

        // Mini numeric keypad footer silhouette
        val padTop = btnRect.bottom + h * 0.04f
        val keyAreaH = (s.bottom - padTop - h * 0.05f).coerceAtLeast(18f)
        val kw = (s.width() - pad * 2f) / 3f
        val kh = keyAreaH / 4f
        val digits = listOf("১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯", "⌫", "০", "✓")
        digits.forEachIndexed { idx, d ->
            val r = idx / 3
            val c = idx % 3
            val kr = RectF(s.left + pad + c * kw + 2f, padTop + r * kh + 2f, s.left + pad + (c + 1) * kw - 2f, padTop + (r + 1) * kh - 2f)
            if (kr.height() >= 8f) {
                p.color = 0xFFE2E8F0.toInt()
                canvas.drawRoundRect(kr, 4f, 4f, p)
                tp.color = 0xFF0F172A.toInt()
                tp.textSize = (kr.height() * 0.48f).coerceIn(5.5f, 10f)
                canvas.drawText(d, kr.centerX(), kr.centerY() + tp.textSize * 0.34f, tp)
            }
        }
    }

    private fun drawQrScanScreen(
        canvas: Canvas,
        s: RectF,
        app: BankingAppType,
        tf: Typeface,
        t: Float
    ) {
        val w = s.width()
        val h = s.height()
        // Dark camera viewfinder
        p.color = 0xFF0F172A.toInt()
        canvas.drawRect(s, p)

        tp.typeface = tf
        tp.isFakeBoldText = true
        tp.textAlign = Paint.Align.CENTER
        tp.color = Color.WHITE
        tp.textSize = (w * 0.068f).coerceIn(9f, 15f)
        canvas.drawText("বাংলা QR স্ক্যান", s.centerX(), s.top + h * 0.145f, tp)

        val qrSize = w * 0.64f
        val qrRect = RectF(s.centerX() - qrSize * 0.5f, s.centerY() - qrSize * 0.54f, s.centerX() + qrSize * 0.5f, s.centerY() + qrSize * 0.46f)
        p.color = Color.WHITE
        canvas.drawRoundRect(qrRect, 12f, 12f, p)

        // Authentic-looking deterministic QR matrix inside frame
        val gridN = 9
        val pad = qrSize * 0.12f
        val cell = (qrSize - pad * 2f) / gridN
        p.color = 0xFF0F172A.toInt()
        for (r in 0 until gridN) {
            for (c in 0 until gridN) {
                val isCorner = (r < 3 && c < 3) || (r < 3 && c >= gridN - 3) || (r >= gridN - 3 && c < 3)
                val fill = isCorner || ((r * 7 + c * 11 + r * c) % 3 == 0)
                if (fill) {
                    canvas.drawRect(qrRect.left + pad + c * cell, qrRect.top + pad + r * cell, qrRect.left + pad + (c + 1) * cell - 1f, qrRect.top + pad + (r + 1) * cell - 1f, p)
                }
            }
        }

        // Glowing corner finder brackets
        val bLen = qrSize * 0.18f
        val bPad = 8f
        sp.color = app.primaryHex
        sp.strokeWidth = 3.5f
        val l = qrRect.left - bPad
        val r = qrRect.right + bPad
        val tpY = qrRect.top - bPad
        val bt = qrRect.bottom + bPad
        canvas.drawLine(l, tpY, l + bLen, tpY, sp); canvas.drawLine(l, tpY, l, tpY + bLen, sp)
        canvas.drawLine(r, tpY, r - bLen, tpY, sp); canvas.drawLine(r, tpY, r, tpY + bLen, sp)
        canvas.drawLine(l, bt, l + bLen, bt, sp); canvas.drawLine(l, bt, l, bt - bLen, sp)
        canvas.drawLine(r, bt, r - bLen, bt, sp); canvas.drawLine(r, bt, r, bt - bLen, sp)

        // Sweeping live laser line!
        val sweep = (0.5f + 0.5f * sin(t * 4.2f))
        val laserY = qrRect.top + 8f + sweep * (qrRect.height() - 16f)
        p.shader = LinearGradient(qrRect.left, laserY - 8f, qrRect.left, laserY + 8f, intArrayOf(Color.TRANSPARENT, app.primaryHex, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawRect(qrRect.left - 4f, laserY - 8f, qrRect.right + 4f, laserY + 8f, p)
        p.shader = null

        tp.color = 0xFFE2E8F0.toInt()
        tp.isFakeBoldText = false
        tp.textSize = (w * 0.044f).coerceIn(6.5f, 10f)
        canvas.drawText("পেমেন্ট করতে QR ফ্রেমে ধরুন", s.centerX(), qrRect.bottom + h * 0.085f, tp)
    }

    private fun drawSuccessReceiptScreen(
        canvas: Canvas,
        s: RectF,
        app: BankingAppType,
        tf: Typeface,
        t: Float,
        phase: Float,
        recipient: String,
        amount: String
    ) {
        val w = s.width()
        val h = s.height()
        p.color = 0xFFF8FAFC.toInt()
        canvas.drawRect(s, p)

        // Top success banner
        val topH = h * 0.36f
        p.shader = LinearGradient(s.left, s.top, s.right, s.top + topH, intArrayOf(0xFF059669.toInt(), 0xFF10B981.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(s.left, s.top, s.right, s.top + topH, p)
        p.shader = null

        val pop = DynamicMotionWidgets.easeOutBack((phase / 0.35f).coerceIn(0f, 1f))
        val chkR = (w * 0.14f) * pop
        val chkCy = s.top + topH * 0.50f
        p.color = Color.WHITE
        canvas.drawCircle(s.centerX(), chkCy, chkR, p)
        sp.color = 0xFF059669.toInt()
        sp.strokeWidth = (chkR * 0.22f).coerceAtLeast(2.5f)
        path.reset()
        path.moveTo(s.centerX() - chkR * 0.40f, chkCy)
        path.lineTo(s.centerX() - chkR * 0.08f, chkCy + chkR * 0.34f)
        path.lineTo(s.centerX() + chkR * 0.44f, chkCy - chkR * 0.30f)
        canvas.drawPath(path, sp)

        tp.typeface = tf
        tp.isFakeBoldText = true
        tp.textAlign = Paint.Align.CENTER
        tp.color = Color.WHITE
        tp.textSize = (w * 0.072f).coerceIn(9f, 16f)
        canvas.drawText("লেনদেন সফল!", s.centerX(), s.top + topH * 0.86f, tp)

        // Receipt card details
        val pad = w * 0.065f
        val recRect = RectF(s.left + pad, s.top + topH + h * 0.035f, s.right - pad, s.bottom - h * 0.18f)
        p.color = Color.WHITE
        canvas.drawRoundRect(recRect, 12f, 12f, p)
        sp.color = 0xFFE2E8F0.toInt()
        sp.strokeWidth = 1f
        canvas.drawRoundRect(recRect, 12f, 12f, sp)

        val rows = listOf(
            "অ্যাপ" to app.displayBn,
            "প্রাপক" to recipient,
            "পরিমাণ" to amount,
            "নতুন ব্যালেন্স" to app.updatedBalanceText,
            "TrxID" to app.trxId
        )
        val rowH = recRect.height() / rows.size
        rows.forEachIndexed { idx, (k, v) ->
            val y = recRect.top + idx * rowH + rowH * 0.62f
            tp.isFakeBoldText = false
            tp.color = 0xFF64748B.toInt()
            tp.textAlign = Paint.Align.LEFT
            tp.textSize = (rowH * 0.30f).coerceIn(5.5f, 9f)
            canvas.drawText(k, recRect.left + 8f, y, tp)
            tp.isFakeBoldText = true
            tp.color = if (idx == 2 || idx == 3) 0xFF059669.toInt() else 0xFF0F172A.toInt()
            tp.textAlign = Paint.Align.RIGHT
            canvas.drawText(v, recRect.right - 8f, y, tp)
            if (idx < rows.size - 1) {
                sp.color = 0xFFF1F5F9.toInt()
                sp.strokeWidth = 1f
                canvas.drawLine(recRect.left + 6f, recRect.top + (idx + 1) * rowH, recRect.right - 6f, recRect.top + (idx + 1) * rowH, sp)
            }
        }

        // Bottom return button
        val btn = RectF(s.left + pad, recRect.bottom + h * 0.03f, s.right - pad, s.bottom - h * 0.065f)
        p.color = app.primaryHex
        canvas.drawRoundRect(btn, btn.height() * 0.5f, btn.height() * 0.5f, p)
        tp.color = Color.WHITE
        tp.textAlign = Paint.Align.CENTER
        tp.textSize = (btn.height() * 0.42f).coerceIn(7f, 11f)
        canvas.drawText("হোমে ফিরে যান", btn.centerX(), btn.centerY() + tp.textSize * 0.34f, tp)
    }

    private fun drawInputCard(
        canvas: Canvas,
        box: RectF,
        label: String,
        value: String,
        accentHex: Int,
        tf: Typeface
    ) {
        p.color = Color.WHITE
        canvas.drawRoundRect(box, 10f, 10f, p)
        sp.color = withAlpha(accentHex, 140)
        sp.strokeWidth = 1.2f
        canvas.drawRoundRect(box, 10f, 10f, sp)
        tp.typeface = tf
        tp.textAlign = Paint.Align.LEFT
        tp.isFakeBoldText = false
        tp.color = 0xFF64748B.toInt()
        tp.textSize = (box.height() * 0.24f).coerceIn(5.2f, 8.5f)
        canvas.drawText(label, box.left + 8f, box.top + box.height() * 0.33f, tp)
        tp.isFakeBoldText = true
        tp.color = 0xFF0F172A.toInt()
        tp.textSize = (box.height() * 0.36f).coerceIn(7f, 12f)
        canvas.drawText(value, box.left + 8f, box.bottom - box.height() * 0.18f, tp)
    }

    private fun drawMiniAvatar(canvas: Canvas, cx: Float, cy: Float, r: Float, ringHex: Int) {
        p.color = ringHex
        canvas.drawCircle(cx, cy, r, p)
        p.color = 0xFF334155.toInt()
        canvas.drawCircle(cx, cy - r * 0.18f, r * 0.32f, p)
        canvas.drawArc(RectF(cx - r * 0.62f, cy + r * 0.18f, cx + r * 0.62f, cy + r * 1.15f), 180f, 180f, true, p)
        p.color = 0xFFF1C27D.toInt()
        canvas.drawCircle(cx, cy - r * 0.18f, r * 0.28f, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawArc(RectF(cx - r * 0.30f, cy - r * 0.50f, cx + r * 0.30f, cy - r * 0.08f), 180f, 180f, true, p)
    }

    private fun drawTinyBkashBird(canvas: Canvas, cx: Float, cy: Float, s: Float, color: Int) {
        p.color = color
        path.reset()
        path.moveTo(cx - s * 0.8f, cy - s * 0.1f)
        path.lineTo(cx + s * 0.1f, cy - s * 0.8f)
        path.lineTo(cx + s * 0.25f, cy)
        path.close()
        canvas.drawPath(path, p)
        path.reset()
        path.moveTo(cx - s * 0.15f, cy)
        path.lineTo(cx + s * 0.85f, cy - s * 0.25f)
        path.lineTo(cx + s * 0.2f, cy + s * 0.65f)
        path.close()
        canvas.drawPath(path, p)
    }

    private fun drawTapRippleIfNeeded(canvas: Canvas, cx: Float, cy: Float, maxR: Float, phase: Float, revealed: Boolean) {
        if (!revealed && phase in 0.26f..0.42f) {
            val u = ((phase - 0.26f) / 0.16f).coerceIn(0f, 1f)
            sp.color = Color.argb(((1f - u) * 230).toInt(), 255, 255, 255)
            sp.strokeWidth = 2.5f
            canvas.drawCircle(cx, cy, maxR * u, sp)
            p.color = Color.argb(((1f - u) * 180).toInt(), 255, 255, 255)
            canvas.drawCircle(cx, cy, maxR * 0.26f, p)
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
