package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Handcrafted animated 3D vector glyphs for Categories 5–8 (56 icons):
 * Internet/Network/Cloud, FinTech/Payment/Crypto, Content/Social/Video, Smart Home/IoT/EV.
 */
object PremiumTechIconGlyphsB {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()
    private val rect = RectF()

    fun draw(
        canvas: Canvas,
        id: TechIconId,
        r: Float,
        t: Float,
        beat: Float,
        accent: Int
    ): Boolean {
        p.shader = null
        sp.shader = null
        when (id) {
            // 5. INTERNET, NETWORK & CLOUD
            TechIconId.SIGNAL_5G -> drawSignal5G(canvas, r, t, accent)
            TechIconId.WIFI_WAVES -> drawWifiWaves(canvas, r, t, accent)
            TechIconId.BLUETOOTH -> drawBluetooth(canvas, r, t, accent)
            TechIconId.NFC_TAP -> drawNfcTap(canvas, r, t, accent)
            TechIconId.HOTSPOT -> drawHotspot(canvas, r, t, accent)
            TechIconId.SATELLITE -> drawSatellite(canvas, r, t, accent)
            TechIconId.FIBER_OPTIC -> drawFiberOptic(canvas, r, t, accent)
            TechIconId.GLOBAL_WEB -> drawGlobe(canvas, r, t, accent)
            TechIconId.CLOUD_UPLOAD -> drawCloudArrow(canvas, r, t, accent, true)
            TechIconId.CLOUD_DOWNLOAD -> drawCloudArrow(canvas, r, t, accent, false)
            TechIconId.CLOUD_SYNC -> drawCloudSync(canvas, r, t, accent)
            TechIconId.ZIP_FILE -> drawDocFile(canvas, r, "ZIP", 0xFFF59E0B.toInt(), t)
            TechIconId.PDF_DOC -> drawDocFile(canvas, r, "PDF", 0xFFE11D48.toInt(), t)
            TechIconId.HYPERLINK -> drawHyperlink(canvas, r, t, accent)
            TechIconId.QR_CODE -> drawQrCode(canvas, r, t, accent)
            TechIconId.BARCODE_SCAN -> drawBarcode(canvas, r, t, accent)

            // 6. FINTECH, DIGITAL PAYMENT & CRYPTO
            TechIconId.DIGITAL_WALLET -> drawWallet(canvas, r, t, accent)
            TechIconId.SMART_CARD -> drawSmartCard(canvas, r, t, accent)
            TechIconId.PAYMENT_VERIFIED -> drawVerifiedCheck(canvas, r, t, 0xFF34D399.toInt())
            TechIconId.CASHBACK -> drawCashback(canvas, r, t, accent)
            TechIconId.SEND_MONEY -> drawSendMoney(canvas, r, t, accent)
            TechIconId.DIGITAL_RECEIPT -> drawReceipt(canvas, r, t, accent)
            TechIconId.PAYMENT_GATEWAY -> drawPaymentGateway(canvas, r, t, accent)
            TechIconId.CRYPTO_COIN -> drawCryptoCoin(canvas, r, t)
            TechIconId.BLOCKCHAIN_NODES -> drawBlockchain(canvas, r, t, accent)
            TechIconId.NFT_TOKEN -> drawNftToken(canvas, r, t, accent)
            TechIconId.TRADING_GRAPH -> drawTradingGraph(canvas, r, t, 0xFF34D399.toInt())
            TechIconId.CANDLESTICK_CHART -> drawCandlesticks(canvas, r, t)

            // 7. CONTENT CREATION, SOCIAL MEDIA & VIDEO EDITING
            TechIconId.VIDEO_PLAY_BTN -> drawVideoPlay(canvas, r, t, beat)
            TechIconId.VIDEO_TIMELINE -> drawTimeline(canvas, r, t, accent)
            TechIconId.CUT_TRIM -> drawScissors(canvas, r, t)
            TechIconId.AUDIO_WAVEFORM -> drawWaveform(canvas, r, t, beat, accent)
            TechIconId.VOLUME_CONTROL -> drawVolume(canvas, r, t, accent)
            TechIconId.BADGE_4K_HD -> draw4kBadge(canvas, r, t, accent)
            TechIconId.CHROMA_KEY -> drawChromaKey(canvas, r, t)
            TechIconId.EXPORT_MP4 -> drawExportMp4(canvas, r, t, accent)
            TechIconId.SUBSCRIBE_BTN -> drawSubscribe(canvas, r, t, beat)
            TechIconId.LIKE_THUMB -> drawLikeThumb(canvas, r, t, accent)
            TechIconId.LOVE_HEART -> drawLoveHeart(canvas, r, t, beat)
            TechIconId.COMMENT_BOX -> drawCommentBox(canvas, r, t, accent)
            TechIconId.SHARE_ARROW -> drawShareArrow(canvas, r, t, accent)
            TechIconId.TRENDING_FIRE -> drawFire(canvas, r, t, beat)
            TechIconId.ANALYTICS_GRAPH -> drawAnalytics(canvas, r, t, accent)
            TechIconId.MONETIZATION_DOLLAR -> drawMonetization(canvas, r, t)

            // 8. SMART HOME, IoT & ELECTRIC VEHICLES
            TechIconId.SMART_TV -> drawSmartTv(canvas, r, t, accent)
            TechIconId.CCTV_CAM -> drawCctv(canvas, r, t, accent)
            TechIconId.SMART_LOCK -> drawSmartLock(canvas, r, t, accent)
            TechIconId.ROBOT_VACUUM -> drawRobotVacuum(canvas, r, t, accent)
            TechIconId.SMART_BULB -> drawSmartBulb(canvas, r, t, beat)
            TechIconId.THERMOSTAT -> drawThermostat(canvas, r, t, accent)
            TechIconId.EV_CAR -> drawEvCar(canvas, r, t, accent)
            TechIconId.EV_CHARGER -> drawEvCharger(canvas, r, t, accent)
            TechIconId.SOLAR_PANEL -> drawSolarPanel(canvas, r, t)
            TechIconId.WIND_TURBINE -> drawWindTurbine(canvas, r, t, accent)
            TechIconId.GPS_PIN -> drawGpsPin(canvas, r, t)
            TechIconId.AUTOPILOT_WHEEL -> drawAutopilotWheel(canvas, r, t, accent)
            else -> return false
        }
        return true
    }

    private fun drawText(canvas: Canvas, txt: String, x: Float, y: Float, size: Float, color: Int) {
        p.shader = null
        p.color = color
        p.textAlign = Paint.Align.CENTER
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textSize = size
        canvas.drawText(txt, x, y + size * 0.34f, p)
    }

    private fun drawSparkle(canvas: Canvas, x: Float, y: Float, s: Float, color: Int) {
        p.shader = null
        p.color = color
        path.reset()
        path.moveTo(x, y - s); path.quadTo(x, y, x + s, y)
        path.quadTo(x, y, x, y + s); path.quadTo(x, y, x - s, y)
        path.quadTo(x, y, x, y - s); path.close()
        canvas.drawPath(path, p)
    }

    private fun drawCloudBase(canvas: Canvas, r: Float, yShift: Float) {
        p.color = Color.WHITE
        canvas.drawCircle(-r * 0.30f, yShift, r * 0.30f, p)
        canvas.drawCircle(r * 0.28f, yShift - r * 0.04f, r * 0.32f, p)
        canvas.drawCircle(0f, yShift - r * 0.26f, r * 0.34f, p)
        rect.set(-r * 0.60f, yShift - r * 0.06f, r * 0.60f, yShift + r * 0.28f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
    }

    // ---- Cat 5: Internet, Network & Cloud ----
    private fun drawSignal5G(canvas: Canvas, r: Float, t: Float, accent: Int) {
        for (i in 0..3) {
            val h = r * (0.28f + i * 0.22f)
            val active = (t * 4f).toInt() % 5 >= i
            p.color = if (active) accent else Color.argb(110, 255, 255, 255)
            val x = -r * 0.56f + i * r * 0.34f
            rect.set(x, r * 0.58f - h, x + r * 0.22f, r * 0.58f)
            canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        }
        drawText(canvas, "5G", -r * 0.24f, -r * 0.38f, r * 0.44f, Color.WHITE)
    }

    private fun drawWifiWaves(canvas: Canvas, r: Float, t: Float, accent: Int) {
        val pulseIdx = (t * 3.5f).toInt() % 3
        for (i in 1..3) {
            val rad = r * (0.22f + i * 0.22f)
            sp.color = if (i - 1 <= pulseIdx) accent else Color.argb(130, 255, 255, 255)
            sp.strokeWidth = r * 0.11f
            rect.set(-rad, r * 0.42f - rad, rad, r * 0.42f + rad)
            canvas.drawArc(rect, 222f, 96f, false, sp)
        }
        p.color = Color.WHITE; canvas.drawCircle(0f, r * 0.46f, r * 0.13f, p)
    }

    private fun drawBluetooth(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.11f
        path.reset()
        path.moveTo(-r * 0.32f, -r * 0.32f); path.lineTo(r * 0.38f, r * 0.32f)
        path.lineTo(0f, r * 0.68f); path.lineTo(0f, -r * 0.68f)
        path.lineTo(r * 0.38f, -r * 0.32f); path.lineTo(-r * 0.32f, r * 0.32f)
        canvas.drawPath(path, sp)
        val a = (110 + 110 * abs(sin(t * 4f))).toInt()
        sp.color = Color.argb(a, Color.red(accent), Color.green(accent), Color.blue(accent))
        sp.strokeWidth = r * 0.06f
        rect.set(-r * 0.68f, -r * 0.38f, r * 0.68f, r * 0.38f)
        canvas.drawArc(rect, -35f, 70f, false, sp)
    }

    private fun drawNfcTap(canvas: Canvas, r: Float, t: Float, accent: Int) {
        drawText(canvas, "NFC", -r * 0.24f, 0f, r * 0.36f, Color.WHITE)
        for (i in 1..3) {
            sp.color = if ((t * 4f).toInt() % 3 == i - 1) 0xFFFEF08A.toInt() else accent
            sp.strokeWidth = r * 0.08f
            val rad = r * (0.18f + i * 0.16f)
            rect.set(r * 0.12f - rad * 0.5f, -rad, r * 0.12f + rad, rad)
            canvas.drawArc(rect, -48f, 96f, false, sp)
        }
    }

    private fun drawHotspot(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = 0xFFFEF08A.toInt(); canvas.drawCircle(0f, 0f, r * 0.18f, p)
        sp.strokeWidth = r * 0.09f
        for (i in 1..2) {
            val rad = r * (0.28f + i * 0.22f)
            sp.color = if ((t * 3.5f).toInt() % 2 == i - 1) Color.WHITE else accent
            rect.set(-rad, -rad, rad, rad)
            canvas.drawArc(rect, 130f, 100f, false, sp)
            canvas.drawArc(rect, -50f, 100f, false, sp)
        }
    }

    private fun drawSatellite(canvas: Canvas, r: Float, t: Float, accent: Int) {
        canvas.save()
        canvas.rotate(-28f + sin(t * 2f) * 8f)
        p.color = accent
        rect.set(-r * 0.78f, -r * 0.20f, -r * 0.26f, r * 0.20f); canvas.drawRoundRect(rect, r * 0.05f, r * 0.05f, p)
        rect.set(r * 0.26f, -r * 0.20f, r * 0.78f, r * 0.20f); canvas.drawRoundRect(rect, r * 0.05f, r * 0.05f, p)
        p.color = Color.WHITE
        rect.set(-r * 0.22f, -r * 0.28f, r * 0.22f, r * 0.28f); canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, p)
        sp.color = 0xFFFEF08A.toInt(); sp.strokeWidth = r * 0.06f
        rect.set(-r * 0.30f, r * 0.32f, r * 0.30f, r * 0.68f)
        canvas.drawArc(rect, 20f, 140f, false, sp)
        canvas.restore()
    }

    private fun drawFiberOptic(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = accent; sp.strokeWidth = r * 0.09f
        for (i in -1..1) {
            val y = i * r * 0.28f
            canvas.drawLine(-r * 0.72f, y, r * 0.22f, y * 0.2f, sp)
            val px = -r * 0.72f + ((t * 1.4f + i * 0.3f) % 1f) * r * 0.94f
            p.color = Color.WHITE
            canvas.drawCircle(px, y * (1f - (px + r * 0.72f) / (r * 0.94f) * 0.8f), r * 0.08f, p)
        }
        p.color = 0xFFFEF08A.toInt(); canvas.drawCircle(r * 0.42f, 0f, r * 0.26f, p)
    }

    private fun drawGlobe(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.07f
        canvas.drawCircle(0f, 0f, r * 0.66f, sp)
        val rx = r * (0.20f + 0.30f * abs(cos(t * 1.6f)))
        rect.set(-rx, -r * 0.66f, rx, r * 0.66f); canvas.drawOval(rect, sp)
        sp.color = accent
        canvas.drawLine(-r * 0.66f, 0f, r * 0.66f, 0f, sp)
        canvas.drawLine(-r * 0.56f, -r * 0.34f, r * 0.56f, -r * 0.34f, sp)
        canvas.drawLine(-r * 0.56f, r * 0.34f, r * 0.56f, r * 0.34f, sp)
    }

    private fun drawCloudArrow(canvas: Canvas, r: Float, t: Float, accent: Int, isUpload: Boolean) {
        drawCloudBase(canvas, r, -r * 0.14f)
        val dir = if (isUpload) -1f else 1f
        val bob = abs(sin(t * 5f)) * r * 0.10f * dir
        p.color = accent
        rect.set(-r * 0.11f, r * 0.02f + bob, r * 0.11f, r * 0.58f + bob)
        canvas.drawRoundRect(rect, r * 0.05f, r * 0.05f, p)
        path.reset()
        if (isUpload) {
            path.moveTo(-r * 0.30f, r * 0.14f + bob); path.lineTo(0f, -r * 0.22f + bob); path.lineTo(r * 0.30f, r * 0.14f + bob)
        } else {
            path.moveTo(-r * 0.30f, r * 0.38f + bob); path.lineTo(0f, r * 0.72f + bob); path.lineTo(r * 0.30f, r * 0.38f + bob)
        }
        path.close()
        canvas.drawPath(path, p)
    }

    private fun drawCloudSync(canvas: Canvas, r: Float, t: Float, accent: Int) {
        drawCloudBase(canvas, r, -r * 0.12f)
        canvas.save()
        canvas.translate(0f, r * 0.22f)
        canvas.rotate(t * 110f)
        sp.color = accent; sp.strokeWidth = r * 0.09f
        rect.set(-r * 0.26f, -r * 0.26f, r * 0.26f, r * 0.26f)
        canvas.drawArc(rect, 0f, 130f, false, sp)
        canvas.drawArc(rect, 180f, 130f, false, sp)
        canvas.restore()
    }

    private fun drawDocFile(canvas: Canvas, r: Float, tag: String, badgeColor: Int, t: Float) {
        path.reset()
        path.moveTo(-r * 0.52f, -r * 0.72f); path.lineTo(r * 0.22f, -r * 0.72f)
        path.lineTo(r * 0.54f, -r * 0.40f); path.lineTo(r * 0.54f, r * 0.72f)
        path.lineTo(-r * 0.52f, r * 0.72f); path.close()
        p.color = Color.WHITE; canvas.drawPath(path, p)
        p.color = badgeColor
        rect.set(-r * 0.60f, r * 0.06f, r * 0.60f, r * 0.52f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, p)
        drawText(canvas, tag, 0f, r * 0.29f, r * 0.32f, Color.WHITE)
        drawSparkle(canvas, r * 0.36f, -r * 0.44f, r * (0.08f + 0.03f * sin(t * 5f)), badgeColor)
    }

    private fun drawHyperlink(canvas: Canvas, r: Float, t: Float, accent: Int) {
        canvas.save()
        canvas.rotate(-35f + sin(t * 3f) * 6f)
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.13f
        rect.set(-r * 0.64f, -r * 0.24f, r * 0.14f, r * 0.24f); canvas.drawRoundRect(rect, r * 0.24f, r * 0.24f, sp)
        sp.color = accent
        rect.set(-r * 0.14f, -r * 0.24f, r * 0.64f, r * 0.24f); canvas.drawRoundRect(rect, r * 0.24f, r * 0.24f, sp)
        canvas.restore()
    }

    private fun drawQrCode(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = Color.WHITE
        rect.set(-r * 0.66f, -r * 0.66f, r * 0.66f, r * 0.66f)
        canvas.drawRoundRect(rect, r * 0.12f, r * 0.12f, p)
        p.color = 0xFF0F172A.toInt()
        for ((x, y) in listOf(-r * 0.50f to -r * 0.50f, r * 0.16f to -r * 0.50f, -r * 0.50f to r * 0.16f)) {
            rect.set(x, y, x + r * 0.34f, y + r * 0.34f); canvas.drawRoundRect(rect, r * 0.05f, r * 0.05f, p)
        }
        rect.set(r * 0.20f, r * 0.20f, r * 0.46f, r * 0.46f); canvas.drawRect(rect, p)
        val sy = -r * 0.56f + r * 1.12f * (0.5f + 0.5f * sin(t * 4.5f))
        sp.color = accent; sp.strokeWidth = r * 0.08f
        canvas.drawLine(-r * 0.64f, sy, r * 0.64f, sy, sp)
    }

    private fun drawBarcode(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = Color.WHITE
        val xs = listOf(-0.60f, -0.42f, -0.20f, -0.02f, 0.18f, 0.40f, 0.56f)
        val ws = listOf(0.08f, 0.12f, 0.06f, 0.12f, 0.08f, 0.06f, 0.10f)
        xs.forEachIndexed { i, x ->
            rect.set(x * r, -r * 0.48f, (x + ws[i]) * r, r * 0.48f); canvas.drawRect(rect, p)
        }
        val sy = -r * 0.42f + r * 0.84f * (0.5f + 0.5f * sin(t * 5f))
        sp.color = accent; sp.strokeWidth = r * 0.08f
        canvas.drawLine(-r * 0.70f, sy, r * 0.70f, sy, sp)
    }

    // ---- Cat 6: FinTech, Digital Payment & Crypto ----
    private fun drawWallet(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.shader = LinearGradient(-r * 0.7f, -r * 0.5f, r * 0.7f, r * 0.5f, intArrayOf(accent, 0xFF92400E.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.72f, -r * 0.48f, r * 0.72f, r * 0.54f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p); p.shader = null
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.055f; canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, sp)
        p.color = 0xFF0F172A.toInt()
        rect.set(r * 0.16f, -r * 0.14f, r * 0.78f, r * 0.22f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, p)
        p.color = 0xFFFEF08A.toInt(); canvas.drawCircle(r * 0.42f, r * 0.04f, r * 0.09f, p)
        drawText(canvas, "৳", -r * 0.26f, r * 0.04f, r * 0.48f, Color.WHITE)
        drawSparkle(canvas, -r * 0.52f, -r * 0.56f, r * (0.09f + 0.04f * sin(t * 5f)), Color.WHITE)
    }

    private fun drawSmartCard(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.shader = LinearGradient(-r * 0.78f, -r * 0.48f, r * 0.78f, r * 0.48f,
            intArrayOf(accent, 0xFF1E3A8A.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.78f, -r * 0.48f, r * 0.78f, r * 0.48f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p); p.shader = null
        p.color = 0xFF0F172A.toInt(); rect.set(-r * 0.78f, -r * 0.28f, r * 0.78f, -r * 0.06f); canvas.drawRect(rect, p)
        p.color = 0xFFFEF08A.toInt(); rect.set(-r * 0.58f, r * 0.06f, -r * 0.26f, r * 0.30f); canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        val sx = -r * 0.5f + r * (0.5f + 0.5f * sin(t * 3f))
        p.color = 0x55FFFFFF; rect.set(sx - r * 0.12f, -r * 0.48f, sx + r * 0.12f, r * 0.48f); canvas.drawRect(rect, p)
    }

    private fun drawVerifiedCheck(canvas: Canvas, r: Float, t: Float, color: Int) {
        val sc = 1f + 0.06f * abs(sin(t * 4f))
        canvas.save(); canvas.scale(sc, sc)
        p.color = color; canvas.drawCircle(0f, 0f, r * 0.66f, p)
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.15f
        path.reset()
        path.moveTo(-r * 0.30f, r * 0.02f); path.lineTo(-r * 0.06f, r * 0.26f); path.lineTo(r * 0.34f, -r * 0.22f)
        canvas.drawPath(path, sp)
        canvas.restore()
    }

    private fun drawCashback(canvas: Canvas, r: Float, t: Float, accent: Int) {
        canvas.save(); canvas.rotate(t * 60f)
        sp.color = accent; sp.strokeWidth = r * 0.11f
        rect.set(-r * 0.62f, -r * 0.62f, r * 0.62f, r * 0.62f)
        canvas.drawArc(rect, 30f, 290f, false, sp)
        canvas.restore()
        drawText(canvas, "৳", 0f, 0f, r * 0.62f, Color.WHITE)
    }

    private fun drawSendMoney(canvas: Canvas, r: Float, t: Float, accent: Int) {
        val slide = sin(t * 4.5f) * r * 0.10f
        p.color = Color.WHITE
        canvas.drawCircle(-r * 0.32f, 0f, r * 0.34f, p)
        drawText(canvas, "৳", -r * 0.32f, 0f, r * 0.42f, 0xFF0F172A.toInt())
        sp.color = accent; sp.strokeWidth = r * 0.12f
        canvas.drawLine(r * 0.04f + slide, 0f, r * 0.66f + slide, 0f, sp)
        path.reset()
        path.moveTo(r * 0.38f + slide, -r * 0.26f); path.lineTo(r * 0.70f + slide, 0f); path.lineTo(r * 0.38f + slide, r * 0.26f)
        canvas.drawPath(path, sp)
    }

    private fun drawReceipt(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = Color.WHITE
        rect.set(-r * 0.50f, -r * 0.68f, r * 0.50f, r * 0.68f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, p)
        p.color = accent
        rect.set(-r * 0.34f, -r * 0.44f, r * 0.34f, -r * 0.28f); canvas.drawRect(rect, p)
        p.color = 0xFF475569.toInt()
        for (i in 0..2) {
            val y = -r * 0.08f + i * r * 0.22f
            rect.set(-r * 0.34f, y, r * (0.28f - i * 0.08f), y + r * 0.10f); canvas.drawRect(rect, p)
        }
        drawSparkle(canvas, r * 0.46f, -r * 0.58f, r * (0.09f + 0.03f * sin(t * 5f)), accent)
    }

    private fun drawPaymentGateway(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = accent; sp.strokeWidth = r * 0.09f
        rect.set(-r * 0.64f, -r * 0.60f, r * 0.64f, r * 0.60f); canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, sp)
        p.color = Color.WHITE
        canvas.drawCircle(0f, 0f, r * (0.34f + 0.03f * sin(t * 5f)), p)
        drawText(canvas, "৳", 0f, 0f, r * 0.42f, 0xFF0F172A.toInt())
    }

    private fun drawCryptoCoin(canvas: Canvas, r: Float, t: Float) {
        val sx = 0.55f + 0.45f * abs(cos(t * 2.4f))
        canvas.save(); canvas.scale(sx, 1f)
        p.shader = LinearGradient(-r * 0.6f, -r * 0.6f, r * 0.6f, r * 0.6f,
            intArrayOf(0xFFFEF08A.toInt(), 0xFFF59E0B.toInt(), 0xFFB45309.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, 0f, r * 0.66f, p); p.shader = null
        sp.color = 0xFFFEF9C3.toInt(); sp.strokeWidth = r * 0.06f; canvas.drawCircle(0f, 0f, r * 0.50f, sp)
        drawText(canvas, "₿", 0f, 0f, r * 0.72f, 0xFF78350F.toInt())
        canvas.restore()
    }

    private fun drawBlockchain(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.08f
        canvas.drawLine(-r * 0.44f, -r * 0.38f, r * 0.44f, -r * 0.38f, sp)
        canvas.drawLine(-r * 0.44f, -r * 0.38f, 0f, r * 0.46f, sp)
        canvas.drawLine(r * 0.44f, -r * 0.38f, 0f, r * 0.46f, sp)
        for ((idx, pt) in listOf(-r * 0.44f to -r * 0.38f, r * 0.44f to -r * 0.38f, 0f to r * 0.46f).withIndex()) {
            p.color = if ((t * 3f).toInt() % 3 == idx) 0xFFFEF08A.toInt() else accent
            rect.set(pt.first - r * 0.22f, pt.second - r * 0.22f, pt.first + r * 0.22f, pt.second + r * 0.22f)
            canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, p)
        }
    }

    private fun drawNftToken(canvas: Canvas, r: Float, t: Float, accent: Int) {
        path.reset()
        for (i in 0 until 6) {
            val a = Math.toRadians((i * 60 - 30).toDouble())
            val x = (cos(a) * r * 0.68f).toFloat(); val y = (sin(a) * r * 0.68f).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        p.shader = LinearGradient(-r * 0.6f, -r * 0.6f, r * 0.6f, r * 0.6f, intArrayOf(accent, 0xFF7C3AED.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, p); p.shader = null
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.06f; canvas.drawPath(path, sp)
        drawText(canvas, "NFT", 0f, 0f, r * 0.38f, Color.WHITE)
        drawSparkle(canvas, r * 0.42f, -r * 0.46f, r * (0.09f + 0.03f * sin(t * 5f)), Color.WHITE)
    }

    private fun drawTradingGraph(canvas: Canvas, r: Float, t: Float, accent: Int) {
        val bob = sin(t * 3.5f) * r * 0.08f
        sp.color = accent; sp.strokeWidth = r * 0.11f
        path.reset()
        path.moveTo(-r * 0.68f, r * 0.42f)
        path.lineTo(-r * 0.20f, -r * 0.04f + bob * 0.5f)
        path.lineTo(r * 0.12f, r * 0.20f)
        path.lineTo(r * 0.64f, -r * 0.46f + bob)
        canvas.drawPath(path, sp)
        p.color = 0xFFFEF08A.toInt()
        path.reset()
        path.moveTo(r * 0.38f, -r * 0.48f + bob); path.lineTo(r * 0.68f, -r * 0.52f + bob); path.lineTo(r * 0.62f, -r * 0.20f + bob)
        path.close()
        canvas.drawPath(path, p)
    }

    private fun drawCandlesticks(canvas: Canvas, r: Float, t: Float) {
        val cols = listOf(-0.46f to true, -0.14f to false, 0.18f to true, 0.48f to true)
        cols.forEachIndexed { idx, (xf, up) ->
            val x = xf * r
            val anim = sin(t * 4f + idx) * r * 0.08f
            val col = if (up) 0xFF34D399.toInt() else 0xFFFB7185.toInt()
            sp.color = col; sp.strokeWidth = r * 0.06f
            canvas.drawLine(x, -r * 0.62f + anim, x, r * 0.58f, sp)
            p.color = col
            rect.set(x - r * 0.10f, -r * (0.20f + idx * 0.08f) + anim, x + r * 0.10f, r * 0.30f)
            canvas.drawRoundRect(rect, r * 0.03f, r * 0.03f, p)
        }
    }

    // ---- Cat 7: Content Creation, Social Media & Video Editing ----
    private fun drawVideoPlay(canvas: Canvas, r: Float, t: Float, beat: Float) {
        val sc = 1f + beat * 0.07f + 0.03f * sin(t * 5f)
        canvas.save(); canvas.scale(sc, sc)
        p.shader = LinearGradient(-r * 0.7f, -r * 0.5f, r * 0.7f, r * 0.5f, intArrayOf(0xFFFB7185.toInt(), 0xFFE11D48.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.74f, -r * 0.52f, r * 0.74f, r * 0.52f)
        canvas.drawRoundRect(rect, r * 0.22f, r * 0.22f, p); p.shader = null
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-r * 0.22f, -r * 0.28f); path.lineTo(r * 0.34f, 0f); path.lineTo(-r * 0.22f, r * 0.28f); path.close()
        canvas.drawPath(path, p)
        canvas.restore()
    }

    private fun drawTimeline(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = accent
        rect.set(-r * 0.72f, -r * 0.44f, r * 0.16f, -r * 0.12f); canvas.drawRoundRect(rect, r * 0.07f, r * 0.07f, p)
        p.color = 0xFF38BDF8.toInt()
        rect.set(-r * 0.24f, r * 0.02f, r * 0.72f, r * 0.34f); canvas.drawRoundRect(rect, r * 0.07f, r * 0.07f, p)
        val px = -r * 0.62f + r * 1.24f * (0.5f + 0.5f * sin(t * 2.5f))
        sp.color = 0xFFFEF08A.toInt(); sp.strokeWidth = r * 0.08f
        canvas.drawLine(px, -r * 0.64f, px, r * 0.58f, sp)
        p.color = 0xFFFEF08A.toInt(); canvas.drawCircle(px, -r * 0.62f, r * 0.10f, p)
    }

    private fun drawScissors(canvas: Canvas, r: Float, t: Float) {
        val snip = abs(sin(t * 6f)) * 12f
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.10f
        canvas.save(); canvas.rotate(-22f - snip)
        canvas.drawLine(-r * 0.48f, r * 0.10f, r * 0.66f, 0f, sp); canvas.restore()
        canvas.save(); canvas.rotate(22f + snip)
        canvas.drawLine(-r * 0.48f, -r * 0.10f, r * 0.66f, 0f, sp); canvas.restore()
        sp.color = 0xFFFB7185.toInt()
        canvas.drawCircle(-r * 0.46f, -r * 0.32f, r * 0.18f, sp)
        canvas.drawCircle(-r * 0.46f, r * 0.32f, r * 0.18f, sp)
    }

    private fun drawWaveform(canvas: Canvas, r: Float, t: Float, beat: Float, accent: Int) {
        for (i in -3..3) {
            val h = r * (0.28f + 0.85f * abs(sin(t * 8f + i * 0.9f)) + beat * 0.2f).coerceAtMost(1.30f)
            p.color = if (i % 2 == 0) accent else Color.WHITE
            rect.set(i * r * 0.20f - r * 0.06f, -h * 0.5f, i * r * 0.20f + r * 0.06f, h * 0.5f)
            canvas.drawRoundRect(rect, r * 0.05f, r * 0.05f, p)
        }
    }

    private fun drawVolume(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-r * 0.64f, -r * 0.24f); path.lineTo(-r * 0.30f, -r * 0.24f)
        path.lineTo(r * 0.06f, -r * 0.58f); path.lineTo(r * 0.06f, r * 0.58f)
        path.lineTo(-r * 0.30f, r * 0.24f); path.lineTo(-r * 0.64f, r * 0.24f); path.close()
        canvas.drawPath(path, p)
        sp.strokeWidth = r * 0.09f
        for (i in 1..2) {
            sp.color = if ((t * 4f).toInt() % 2 == i - 1) 0xFFFEF08A.toInt() else accent
            val rad = r * (0.22f + i * 0.18f)
            rect.set(r * 0.04f - rad * 0.4f, -rad, r * 0.04f + rad, rad)
            canvas.drawArc(rect, -48f, 96f, false, sp)
        }
    }

    private fun draw4kBadge(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.74f, -r * 0.50f, r * 0.74f, r * 0.50f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
        sp.color = if (sin(t * 4f) > 0f) 0xFFFEF08A.toInt() else accent
        sp.strokeWidth = r * 0.08f
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, sp)
        drawText(canvas, "4K", 0f, 0f, r * 0.58f, Color.WHITE)
    }

    private fun drawChromaKey(canvas: Canvas, r: Float, t: Float) {
        p.color = 0xFF22C55E.toInt()
        rect.set(-r * 0.68f, -r * 0.52f, r * 0.68f, r * 0.52f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        p.color = Color.WHITE
        canvas.drawCircle(0f, -r * 0.14f, r * 0.20f, p)
        rect.set(-r * 0.28f, r * 0.10f, r * 0.28f, r * 0.50f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        drawSparkle(canvas, r * 0.44f, -r * 0.36f, r * (0.10f + 0.04f * sin(t * 6f)), Color.WHITE)
    }

    private fun drawExportMp4(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = Color.WHITE
        rect.set(-r * 0.68f, -r * 0.42f, r * 0.68f, r * 0.42f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        drawText(canvas, "MP4", 0f, 0f, r * 0.36f, 0xFF0F172A.toInt())
        val bob = abs(sin(t * 5f)) * r * 0.08f
        p.color = accent
        path.reset()
        path.moveTo(-r * 0.22f, r * 0.44f + bob); path.lineTo(0f, r * 0.72f + bob); path.lineTo(r * 0.22f, r * 0.44f + bob); path.close()
        canvas.drawPath(path, p)
    }

    private fun drawSubscribe(canvas: Canvas, r: Float, t: Float, beat: Float) {
        val sc = 1f + beat * 0.06f + 0.04f * sin(t * 5f)
        canvas.save(); canvas.scale(sc, sc)
        p.color = 0xFFEF4444.toInt()
        rect.set(-r * 0.80f, -r * 0.38f, r * 0.80f, r * 0.38f)
        canvas.drawRoundRect(rect, r * 0.22f, r * 0.22f, p)
        drawText(canvas, "SUB", 0f, 0f, r * 0.42f, Color.WHITE)
        canvas.restore()
    }

    private fun drawLikeThumb(canvas: Canvas, r: Float, t: Float, accent: Int) {
        canvas.save(); canvas.rotate(-6f + sin(t * 4.5f) * 8f)
        p.color = accent
        rect.set(-r * 0.68f, -r * 0.10f, -r * 0.36f, r * 0.54f); canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, p)
        p.color = Color.WHITE
        rect.set(-r * 0.28f, -r * 0.14f, r * 0.60f, r * 0.54f); canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
        path.reset()
        path.moveTo(-r * 0.20f, -r * 0.10f); path.lineTo(0f, -r * 0.62f)
        path.lineTo(r * 0.22f, -r * 0.54f); path.lineTo(r * 0.14f, -r * 0.08f); path.close()
        canvas.drawPath(path, p)
        canvas.restore()
    }

    private fun drawLoveHeart(canvas: Canvas, r: Float, t: Float, beat: Float) {
        val sc = 1f + beat * 0.12f + 0.05f * abs(sin(t * 6f))
        canvas.save(); canvas.scale(sc, sc)
        path.reset()
        path.moveTo(0f, r * 0.62f)
        path.cubicTo(-r * 0.88f, r * 0.10f, -r * 0.78f, -r * 0.68f, 0f, -r * 0.24f)
        path.cubicTo(r * 0.78f, -r * 0.68f, r * 0.88f, r * 0.10f, 0f, r * 0.62f); path.close()
        p.shader = RadialGradient(-r * 0.2f, -r * 0.2f, r * 1.1f, intArrayOf(0xFFFFE4E6.toInt(), 0xFFF43F5E.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, p); p.shader = null
        canvas.restore()
    }

    private fun drawCommentBox(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = Color.WHITE
        rect.set(-r * 0.70f, -r * 0.52f, r * 0.70f, r * 0.34f)
        canvas.drawRoundRect(rect, r * 0.24f, r * 0.24f, p)
        path.reset(); path.moveTo(-r * 0.24f, r * 0.32f); path.lineTo(-r * 0.44f, r * 0.64f); path.lineTo(0f, r * 0.32f); path.close()
        canvas.drawPath(path, p)
        p.color = accent
        for (i in -1..1) {
            canvas.drawCircle(i * r * 0.26f, -r * 0.09f + sin(t * 6f - i) * r * 0.06f, r * 0.09f, p)
        }
    }

    private fun drawShareArrow(canvas: Canvas, r: Float, t: Float, accent: Int) {
        val sx = sin(t * 4.5f) * r * 0.08f
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-r * 0.62f, r * 0.52f)
        path.quadTo(-r * 0.54f, -r * 0.22f, r * 0.18f + sx, -r * 0.22f)
        path.lineTo(r * 0.18f + sx, -r * 0.54f)
        path.lineTo(r * 0.72f + sx, 0f)
        path.lineTo(r * 0.18f + sx, r * 0.50f)
        path.lineTo(r * 0.18f + sx, r * 0.16f)
        path.quadTo(-r * 0.28f, r * 0.16f, -r * 0.62f, r * 0.52f); path.close()
        canvas.drawPath(path, p)
        p.color = accent; canvas.drawCircle(r * 0.50f + sx, 0f, r * 0.08f, p)
    }

    private fun drawFire(canvas: Canvas, r: Float, t: Float, beat: Float) {
        val sw = sin(t * 9f) * r * 0.08f
        path.reset()
        path.moveTo(0f, r * 0.68f)
        path.cubicTo(-r * 0.68f, r * 0.52f, -r * 0.62f, -r * 0.22f, sw, -r * (0.72f + beat * 0.08f))
        path.cubicTo(r * 0.62f, -r * 0.22f, r * 0.68f, r * 0.52f, 0f, r * 0.68f); path.close()
        p.shader = LinearGradient(0f, r * 0.68f, 0f, -r * 0.72f, intArrayOf(0xFFEF4444.toInt(), 0xFFF97316.toInt(), 0xFFFEF08A.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, p); p.shader = null
        p.color = 0xFFFEF9C3.toInt()
        canvas.drawCircle(sw * 0.4f, r * 0.22f, r * 0.22f, p)
    }

    private fun drawAnalytics(canvas: Canvas, r: Float, t: Float, accent: Int) {
        val hs = listOf(0.42f, 0.72f, 0.56f, 1.05f)
        hs.forEachIndexed { idx, hf ->
            val h = r * hf * (0.88f + 0.12f * sin(t * 4f + idx))
            p.color = if (idx == 3) 0xFFFEF08A.toInt() else if (idx == 1) accent else Color.WHITE
            val x = -r * 0.58f + idx * r * 0.32f
            rect.set(x, r * 0.58f - h, x + r * 0.22f, r * 0.58f)
            canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        }
    }

    private fun drawMonetization(canvas: Canvas, r: Float, t: Float) {
        val sc = 1f + 0.06f * sin(t * 4.5f)
        canvas.save(); canvas.scale(sc, sc)
        p.color = 0xFF10B981.toInt(); canvas.drawCircle(0f, 0f, r * 0.66f, p)
        sp.color = 0xFFFEF08A.toInt(); sp.strokeWidth = r * 0.08f; canvas.drawCircle(0f, 0f, r * 0.56f, sp)
        drawText(canvas, "$", 0f, 0f, r * 0.78f, Color.WHITE)
        canvas.restore()
    }

    // ---- Cat 8: Smart Home, IoT & Electric Vehicles ----
    private fun drawSmartTv(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.78f, -r * 0.52f, r * 0.78f, r * 0.38f); canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, p)
        p.shader = LinearGradient(-r * 0.6f, -r * 0.4f, r * 0.6f, r * 0.28f, intArrayOf(accent, 0xFF1E3A8A.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.68f, -r * 0.42f, r * 0.68f, r * 0.28f); canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p); p.shader = null
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.08f
        canvas.drawLine(-r * 0.30f, r * 0.52f, r * 0.30f, r * 0.52f, sp)
        drawSparkle(canvas, -r * 0.30f, -r * 0.14f, r * (0.10f + 0.04f * sin(t * 4f)), Color.WHITE)
    }

    private fun drawCctv(canvas: Canvas, r: Float, t: Float, accent: Int) {
        canvas.save(); canvas.rotate(-18f + sin(t * 2.2f) * 14f)
        p.color = Color.WHITE
        rect.set(-r * 0.62f, -r * 0.28f, r * 0.44f, r * 0.22f); canvas.drawRoundRect(rect, r * 0.12f, r * 0.12f, p)
        p.color = 0xFF0F172A.toInt()
        rect.set(r * 0.42f, -r * 0.20f, r * 0.64f, r * 0.14f); canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        p.color = if (sin(t * 7f) > 0f) 0xFFEF4444.toInt() else accent
        canvas.drawCircle(-r * 0.34f, -r * 0.04f, r * 0.09f, p)
        canvas.restore()
        sp.color = 0xFFCBD5E1.toInt(); sp.strokeWidth = r * 0.09f
        canvas.drawLine(-r * 0.64f, r * 0.54f, -r * 0.18f, r * 0.16f, sp)
    }

    private fun drawSmartLock(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.46f, -r * 0.70f, r * 0.46f, r * 0.70f); canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
        sp.color = accent; sp.strokeWidth = r * 0.07f; canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, sp)
        p.color = if (sin(t * 4f) > 0f) 0xFF34D399.toInt() else 0xFFFEF08A.toInt()
        canvas.drawCircle(0f, -r * 0.26f, r * 0.14f, p)
        p.color = Color.WHITE; canvas.drawCircle(0f, r * 0.26f, r * 0.11f, p)
    }

    private fun drawRobotVacuum(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = Color.WHITE; canvas.drawCircle(0f, 0f, r * 0.64f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawCircle(0f, 0f, r * 0.50f, p)
        sp.color = accent; sp.strokeWidth = r * 0.08f
        canvas.save(); canvas.rotate(t * 130f)
        rect.set(-r * 0.34f, -r * 0.34f, r * 0.34f, r * 0.34f)
        canvas.drawArc(rect, 0f, 110f, false, sp)
        canvas.restore()
        p.color = accent; canvas.drawCircle(0f, 0f, r * 0.14f, p)
    }

    private fun drawSmartBulb(canvas: Canvas, r: Float, t: Float, beat: Float) {
        val g = 0.85f + beat * 0.2f + 0.12f * sin(t * 5f)
        p.shader = RadialGradient(0f, -r * 0.18f, r * 0.96f * g, intArrayOf(0xAAFEF08A.toInt(), Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, -r * 0.18f, r * 0.96f * g, p); p.shader = null
        p.color = 0xFFFEF08A.toInt(); canvas.drawCircle(0f, -r * 0.18f, r * 0.44f, p)
        p.color = 0xFF94A3B8.toInt()
        rect.set(-r * 0.22f, r * 0.26f, r * 0.22f, r * 0.64f); canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, p)
    }

    private fun drawThermostat(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.10f
        canvas.drawCircle(0f, 0f, r * 0.62f, sp)
        val sweep = 180f + 75f * sin(t * 2f)
        sp.color = if (sweep > 195f) 0xFFFB7185.toInt() else accent
        rect.set(-r * 0.62f, -r * 0.62f, r * 0.62f, r * 0.62f)
        canvas.drawArc(rect, 135f, sweep, false, sp)
        drawText(canvas, "24°", 0f, 0f, r * 0.40f, Color.WHITE)
    }

    private fun drawEvCar(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = accent
        rect.set(-r * 0.78f, -r * 0.04f, r * 0.78f, r * 0.34f); canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        path.reset()
        path.moveTo(-r * 0.46f, -r * 0.02f); path.lineTo(-r * 0.22f, -r * 0.44f)
        path.lineTo(r * 0.30f, -r * 0.44f); path.lineTo(r * 0.54f, -r * 0.02f); path.close()
        canvas.drawPath(path, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-r * 0.44f, r * 0.36f, r * 0.20f, p)
        canvas.drawCircle(r * 0.44f, r * 0.36f, r * 0.20f, p)
        p.color = 0xFFFEF08A.toInt()
        path.reset()
        path.moveTo(r * 0.06f, -r * 0.24f); path.lineTo(-r * 0.12f, r * 0.06f)
        path.lineTo(r * 0.02f, r * 0.06f); path.lineTo(-r * 0.06f, r * 0.28f)
        path.lineTo(r * 0.16f, -r * 0.04f); path.lineTo(r * 0.02f, -r * 0.04f); path.close()
        canvas.drawPath(path, p)
        drawSparkle(canvas, r * 0.68f, -r * 0.26f, r * (0.09f + 0.03f * sin(t * 7f)), Color.WHITE)
    }

    private fun drawEvCharger(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = Color.WHITE
        rect.set(-r * 0.48f, -r * 0.64f, r * 0.24f, r * 0.66f); canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.36f, -r * 0.48f, r * 0.12f, -r * 0.14f); canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, p)
        p.color = if (sin(t * 6f) > 0f) 0xFF34D399.toInt() else accent
        canvas.drawCircle(-r * 0.12f, r * 0.20f, r * 0.18f, p)
        sp.color = accent; sp.strokeWidth = r * 0.09f
        path.reset()
        path.moveTo(r * 0.24f, -r * 0.10f); path.lineTo(r * 0.60f, -r * 0.10f)
        path.lineTo(r * 0.60f, r * 0.42f); path.lineTo(r * 0.38f, r * 0.42f)
        canvas.drawPath(path, sp)
    }

    private fun drawSolarPanel(canvas: Canvas, r: Float, t: Float) {
        p.color = 0xFFFEF08A.toInt(); canvas.drawCircle(r * 0.44f, -r * 0.46f, r * (0.20f + 0.03f * sin(t * 5f)), p)
        p.color = 0xFF0284C7.toInt()
        path.reset()
        path.moveTo(-r * 0.56f, -r * 0.10f); path.lineTo(r * 0.36f, -r * 0.10f)
        path.lineTo(r * 0.64f, r * 0.52f); path.lineTo(-r * 0.72f, r * 0.52f); path.close()
        canvas.drawPath(path, p)
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.055f
        canvas.drawPath(path, sp)
        canvas.drawLine(-r * 0.64f, r * 0.22f, r * 0.50f, r * 0.22f, sp)
        canvas.drawLine(-r * 0.10f, -r * 0.10f, -r * 0.06f, r * 0.52f, sp)
    }

    private fun drawWindTurbine(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.10f
        canvas.drawLine(0f, -r * 0.14f, 0f, r * 0.72f, sp)
        canvas.save()
        canvas.translate(0f, -r * 0.14f)
        canvas.rotate(t * 140f)
        p.color = Color.WHITE
        for (i in 0 until 3) {
            canvas.rotate(120f)
            path.reset()
            path.moveTo(0f, 0f); path.lineTo(-r * 0.08f, -r * 0.64f); path.lineTo(r * 0.08f, -r * 0.64f); path.close()
            canvas.drawPath(path, p)
        }
        p.color = accent; canvas.drawCircle(0f, 0f, r * 0.14f, p)
        canvas.restore()
    }

    private fun drawGpsPin(canvas: Canvas, r: Float, t: Float) {
        val bob = -abs(sin(t * 4.5f)) * r * 0.10f
        path.reset()
        path.moveTo(0f, r * 0.66f + bob)
        path.cubicTo(-r * 0.62f, r * 0.06f + bob, -r * 0.58f, -r * 0.70f + bob, 0f, -r * 0.70f + bob)
        path.cubicTo(r * 0.58f, -r * 0.70f + bob, r * 0.62f, r * 0.06f + bob, 0f, r * 0.66f + bob); path.close()
        p.color = 0xFFEF4444.toInt(); canvas.drawPath(path, p)
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.06f; canvas.drawPath(path, sp)
        p.color = Color.WHITE; canvas.drawCircle(0f, -r * 0.18f + bob, r * 0.22f, p)
    }

    private fun drawAutopilotWheel(canvas: Canvas, r: Float, t: Float, accent: Int) {
        canvas.save(); canvas.rotate(sin(t * 2.5f) * 28f)
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.14f
        canvas.drawCircle(0f, 0f, r * 0.60f, sp)
        sp.strokeWidth = r * 0.11f
        canvas.drawLine(-r * 0.58f, 0f, r * 0.58f, 0f, sp)
        canvas.drawLine(0f, 0f, 0f, r * 0.58f, sp)
        p.color = accent; canvas.drawCircle(0f, 0f, r * 0.18f, p)
        canvas.restore()
    }
}
