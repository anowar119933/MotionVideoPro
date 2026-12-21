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
 * Handcrafted animated 3D vector glyphs for Categories 1–4 (67 icons):
 * AI & Future Tech, Gadgets & Hardware, Software & Coding, Cyber Security.
 */
object PremiumTechIconGlyphsA {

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
            // 1. AI, AUTOMATION & FUTURE TECH
            TechIconId.AI_ROBOT -> drawAiRobot(canvas, r, t, beat)
            TechIconId.NEURAL_NETWORK -> drawNeuralNet(canvas, r, t, beat, accent)
            TechIconId.AI_BRAIN_CHIP -> drawBrainChip(canvas, r, t, accent)
            TechIconId.AI_CHATBOT -> drawChatbot(canvas, r, t, accent)
            TechIconId.AUTOMATION_GEAR -> drawDualGears(canvas, r, t, 0xFFE879F9.toInt(), 0xFF38BDF8.toInt())
            TechIconId.AI_VOICE_WAVE -> drawVoiceWave(canvas, r, t, beat, accent)
            TechIconId.AI_MAGIC_WAND -> drawMagicWand(canvas, r, t, beat)
            TechIconId.DEEP_LEARNING_NODES -> drawDeepNodes(canvas, r, t, accent)
            TechIconId.VR_HEADSET -> drawVrHeadset(canvas, r, t, accent)
            TechIconId.HOLOGRAM_3D -> drawHologram(canvas, r, t, accent)
            TechIconId.METAVERSE_AVATAR -> drawMetaverseAvatar(canvas, r, t, accent)
            TechIconId.AR_SCANNER -> drawArScanner(canvas, r, t, accent)
            TechIconId.SMART_GLASSES -> drawSmartGlasses(canvas, r, t, accent)

            // 2. GADGETS, DEVICES & HARDWARE
            TechIconId.SMARTPHONE -> drawSmartphone(canvas, r, t, false)
            TechIconId.FOLDABLE_PHONE -> drawFoldablePhone(canvas, r, t)
            TechIconId.LAPTOP -> drawLaptop(canvas, r, t, accent)
            TechIconId.DESKTOP_PC -> drawDesktopPc(canvas, r, t, accent)
            TechIconId.TABLET -> drawSmartphone(canvas, r, t, true)
            TechIconId.SMARTWATCH -> drawSmartwatch(canvas, r, t, beat, accent)
            TechIconId.TWS_EARBUDS -> drawEarbuds(canvas, r, t)
            TechIconId.HEADPHONES -> drawHeadphones(canvas, r, t, beat, accent)
            TechIconId.CPU_PROCESSOR -> drawCpuChip(canvas, r, t, accent, "CPU")
            TechIconId.GPU_CARD -> drawGpuCard(canvas, r, t, accent)
            TechIconId.RAM_STICK -> drawRamStick(canvas, r, t, accent)
            TechIconId.SSD_NVME -> drawSsdDrive(canvas, r, t, accent)
            TechIconId.SD_CARD -> drawSdCard(canvas, r, t, accent)
            TechIconId.USB_DRIVE -> drawUsbDrive(canvas, r, t, accent)
            TechIconId.MOTHERBOARD -> drawMotherboard(canvas, r, t, accent)
            TechIconId.COOLING_FAN -> drawCoolingFan(canvas, r, t, accent)
            TechIconId.CAMERA_DRONE -> drawDrone(canvas, r, t, accent)
            TechIconId.ACTION_CAM -> drawActionCam(canvas, r, t, accent)
            TechIconId.GIMBAL -> drawGimbal(canvas, r, t, accent)
            TechIconId.CONDENSER_MIC -> drawCondenserMic(canvas, r, t, beat, accent)
            TechIconId.WEBCAM -> drawWebcam(canvas, r, t, accent)
            TechIconId.WIFI_ROUTER -> drawWifiRouter(canvas, r, t, accent)
            TechIconId.POWER_BANK -> drawPowerBank(canvas, r, t, beat)
            TechIconId.TYPE_C_CHARGER -> drawTypeCCharger(canvas, r, t, accent)

            // 3. SOFTWARE, APP & CODING
            TechIconId.CODE_BRACKETS -> drawCodeBrackets(canvas, r, t, accent)
            TechIconId.TERMINAL_CMD -> drawTerminal(canvas, r, t, accent)
            TechIconId.BUG_FIX -> drawBugIcon(canvas, r, t, 0xFFFB7185.toInt())
            TechIconId.API_INTEGRATION -> drawApiNodes(canvas, r, t, accent)
            TechIconId.GIT_BRANCH -> drawGitBranch(canvas, r, t, accent)
            TechIconId.DATABASE_STACK -> drawDatabase(canvas, r, t, accent)
            TechIconId.CLOUD_SERVER -> drawCloudServer(canvas, r, t, accent)
            TechIconId.ALGORITHM_FLOW -> drawFlowchart(canvas, r, t, accent)
            TechIconId.APK_DOWNLOAD -> drawDownloadArrow(canvas, r, t, accent, "APK")
            TechIconId.INSTALL_GEAR -> drawInstallGear(canvas, r, t, accent)
            TechIconId.APP_UPDATE -> drawUpdateRefresh(canvas, r, t, accent)
            TechIconId.NOTIFICATION_BELL -> drawBell(canvas, r, t, beat)
            TechIconId.PUSH_MESSAGE -> drawPushMessage(canvas, r, t, accent)
            TechIconId.SETTINGS_GEAR -> drawSingleGear(canvas, 0f, 0f, r * 0.72f, 8, t * 48f, accent)
            TechIconId.THEME_TOGGLE -> drawThemeToggle(canvas, r, t)
            TechIconId.LOADING_SPINNER -> drawSpinner(canvas, r, t, accent)

            // 4. CYBER SECURITY & PRIVACY
            TechIconId.PADLOCK -> drawPadlock(canvas, r, t, 0xFFFDE047.toInt())
            TechIconId.CYBER_SHIELD -> drawShield(canvas, r, t, accent, "✓")
            TechIconId.FINGERPRINT -> drawFingerprint(canvas, r, t, accent)
            TechIconId.FACE_ID -> drawFaceId(canvas, r, t, accent)
            TechIconId.IRIS_SCANNER -> drawIrisScanner(canvas, r, t, accent)
            TechIconId.TWO_FA_OTP -> drawTwoFaOtp(canvas, r, t, accent)
            TechIconId.ENCRYPTION_KEY -> drawKey(canvas, r, t, 0xFFFDE047.toInt())
            TechIconId.VPN_SHIELD -> drawShield(canvas, r, t, 0xFF38BDF8.toInt(), "VPN")
            TechIconId.HACKER_HOODIE -> drawHacker(canvas, r, t)
            TechIconId.VIRUS_BUG -> drawVirus(canvas, r, t)
            TechIconId.PHISHING_HOOK -> drawPhishing(canvas, r, t)
            TechIconId.WARNING_TRIANGLE -> drawWarningTri(canvas, r, t, beat)
            TechIconId.FIREWALL_BRICK -> drawFirewall(canvas, r, t)
            TechIconId.SPAM_BLOCK -> drawSpamBlock(canvas, r, t)
            else -> return false
        }
        return true
    }

    // ---- Helpers ----
    private fun drawTextCenter(canvas: Canvas, txt: String, x: Float, y: Float, size: Float, color: Int) {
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
        path.moveTo(x, y - s)
        path.quadTo(x, y, x + s, y)
        path.quadTo(x, y, x, y + s)
        path.quadTo(x, y, x - s, y)
        path.quadTo(x, y, x, y - s)
        path.close()
        canvas.drawPath(path, p)
    }

    private fun drawScanLine(canvas: Canvas, l: Float, r: Float, tY: Float, bY: Float, t: Float, color: Int) {
        val y = tY + (bY - tY) * (0.5f + 0.5f * sin(t * 4.2f))
        sp.color = color
        sp.strokeWidth = (r - l) * 0.055f
        canvas.drawLine(l, y, r, y, sp)
    }

    // ---- Cat 1: AI & Future Tech ----
    private fun drawAiRobot(canvas: Canvas, r: Float, t: Float, beat: Float) {
        // Antenna
        sp.color = 0xFFE2E8F0.toInt()
        sp.strokeWidth = r * 0.08f
        canvas.drawLine(0f, -r * 0.42f, 0f, -r * 0.72f, sp)
        val glow = 0.7f + 0.3f * sin(t * 6f) + beat * 0.2f
        p.color = 0xFF67E8F9.toInt()
        canvas.drawCircle(0f, -r * 0.78f, r * 0.13f * glow.coerceAtMost(1.25f), p)

        // Ears
        p.color = 0xFF94A3B8.toInt()
        rect.set(-r * 0.84f, -r * 0.16f, -r * 0.62f, r * 0.26f)
        canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, p)
        rect.set(r * 0.62f, -r * 0.16f, r * 0.84f, r * 0.26f)
        canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, p)

        // Metallic Head
        p.shader = LinearGradient(-r * 0.65f, -r * 0.45f, r * 0.65f, r * 0.55f,
            intArrayOf(0xFFFFFFFF.toInt(), 0xFFC4B5FD.toInt(), 0xFF6D28D9.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.66f, -r * 0.44f, r * 0.66f, r * 0.56f)
        canvas.drawRoundRect(rect, r * 0.26f, r * 0.26f, p)
        p.shader = null

        // Dark Visor
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.50f, -r * 0.22f, r * 0.50f, r * 0.28f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)

        // Glowing Blinking Eyes
        val blink = if (abs(sin(t * 1.9f)) > 0.96f) 0.25f else 1f
        p.color = 0xFF22D3EE.toInt()
        rect.set(-r * 0.34f, -r * 0.08f * blink, -r * 0.10f, r * 0.10f * blink + 2f)
        canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, p)
        rect.set(r * 0.10f, -r * 0.08f * blink, r * 0.34f, r * 0.10f * blink + 2f)
        canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, p)

        // Smile mouth LED bar
        sp.color = 0xFF34D399.toInt()
        sp.strokeWidth = r * 0.07f
        canvas.drawLine(-r * 0.22f, r * 0.40f, r * 0.22f, r * 0.40f, sp)
    }

    private fun drawNeuralNet(canvas: Canvas, r: Float, t: Float, beat: Float, accent: Int) {
        val pts = listOf(
            -r * 0.62f to -r * 0.44f, -r * 0.62f to r * 0.44f,
            0f to -r * 0.62f, 0f to 0f, 0f to r * 0.62f,
            r * 0.62f to -r * 0.36f, r * 0.62f to r * 0.36f
        )
        sp.strokeWidth = r * 0.055f
        for (i in 0..1) for (j in 2..4) {
            sp.color = Color.argb(145, Color.red(accent), Color.green(accent), Color.blue(accent))
            canvas.drawLine(pts[i].first, pts[i].second, pts[j].first, pts[j].second, sp)
        }
        for (j in 2..4) for (k in 5..6) {
            sp.color = Color.argb(165, 103, 232, 249)
            canvas.drawLine(pts[j].first, pts[j].second, pts[k].first, pts[k].second, sp)
        }
        pts.forEachIndexed { idx, (x, y) ->
            val pulse = 1f + 0.22f * abs(sin(t * 4.5f + idx)) + beat * 0.1f
            p.color = if (idx == 3) 0xFFFEF08A.toInt() else if (idx >= 5) 0xFF67E8F9.toInt() else Color.WHITE
            canvas.drawCircle(x, y, r * 0.135f * pulse, p)
        }
    }

    private fun drawBrainChip(canvas: Canvas, r: Float, t: Float, accent: Int) {
        drawCpuChip(canvas, r, t, accent, "")
        // Glowing brain halves inside chip
        p.color = 0xFFE879F9.toInt()
        rect.set(-r * 0.30f, -r * 0.26f, -r * 0.02f, r * 0.26f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        p.color = 0xFF67E8F9.toInt()
        rect.set(r * 0.02f, -r * 0.26f, r * 0.30f, r * 0.26f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        drawSparkle(canvas, r * 0.42f, -r * 0.42f, r * (0.14f + 0.05f * sin(t * 6f)), Color.WHITE)
    }

    private fun drawChatbot(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.shader = LinearGradient(-r * 0.7f, -r * 0.6f, r * 0.7f, r * 0.4f,
            intArrayOf(Color.WHITE, 0xFFE0E7FF.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.72f, -r * 0.56f, r * 0.72f, r * 0.36f)
        canvas.drawRoundRect(rect, r * 0.28f, r * 0.28f, p)
        path.reset()
        path.moveTo(-r * 0.34f, r * 0.34f)
        path.lineTo(-r * 0.56f, r * 0.68f)
        path.lineTo(-r * 0.06f, r * 0.34f)
        path.close()
        canvas.drawPath(path, p)
        p.shader = null
        // Animated typing dots
        for (i in -1..1) {
            val bounce = sin(t * 6.5f - i * 0.9f) * r * 0.09f
            p.color = if (i == 0) accent else 0xFF6D28D9.toInt()
            canvas.drawCircle(i * r * 0.28f, -r * 0.10f + bounce, r * 0.11f, p)
        }
    }

    private fun drawDualGears(canvas: Canvas, r: Float, t: Float, c1: Int, c2: Int) {
        drawSingleGear(canvas, -r * 0.22f, -r * 0.16f, r * 0.46f, 8, t * 55f, c1)
        drawSingleGear(canvas, r * 0.34f, r * 0.30f, r * 0.32f, 6, -t * 72f + 15f, c2)
    }

    private fun drawSingleGear(canvas: Canvas, cx: Float, cy: Float, radius: Float, teeth: Int, deg: Float, color: Int) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(deg)
        p.color = color
        val step = (2.0 * PI) / teeth
        val inner = radius * 0.72f
        for (i in 0 until teeth) {
            val a = i * step
            canvas.save()
            canvas.rotate(Math.toDegrees(a).toFloat())
            rect.set(-radius * 0.17f, -radius, radius * 0.17f, -inner + radius * 0.12f)
            canvas.drawRoundRect(rect, radius * 0.07f, radius * 0.07f, p)
            canvas.restore()
        }
        canvas.drawCircle(0f, 0f, inner, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(0f, 0f, radius * 0.32f, p)
        canvas.restore()
    }

    private fun drawVoiceWave(canvas: Canvas, r: Float, t: Float, beat: Float, accent: Int) {
        val bars = 7
        val bw = r * 0.11f
        val gap = r * 0.085f
        val startX = -((bars - 1) * (bw + gap)) * 0.5f
        for (i in 0 until bars) {
            val envelope = 1f - abs(i - 3) / 3.8f
            val h = r * (0.28f + 0.95f * envelope * (0.45f + 0.55f * abs(sin(t * 7.5f + i * 0.8f))) + beat * 0.25f)
                .coerceAtMost(1.38f)
            p.shader = LinearGradient(0f, -h * 0.5f, 0f, h * 0.5f,
                intArrayOf(Color.WHITE, accent), null, Shader.TileMode.CLAMP)
            val x = startX + i * (bw + gap)
            rect.set(x - bw * 0.5f, -h * 0.5f, x + bw * 0.5f, h * 0.5f)
            canvas.drawRoundRect(rect, bw * 0.5f, bw * 0.5f, p)
        }
        p.shader = null
    }

    private fun drawMagicWand(canvas: Canvas, r: Float, t: Float, beat: Float) {
        canvas.save()
        canvas.rotate(-40f)
        p.shader = LinearGradient(-r * 0.1f, -r * 0.65f, r * 0.1f, r * 0.68f,
            intArrayOf(0xFFFFFFFF.toInt(), 0xFFC084FC.toInt(), 0xFF4C1D95.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.12f, -r * 0.62f, r * 0.12f, r * 0.72f)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        p.shader = null
        p.color = 0xFFFDE047.toInt()
        rect.set(-r * 0.13f, -r * 0.65f, r * 0.13f, -r * 0.34f)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        canvas.restore()

        val s = 0.22f + 0.08f * sin(t * 7f) + beat * 0.06f
        drawSparkle(canvas, r * 0.42f, -r * 0.42f, r * s, 0xFFFEF08A.toInt())
        drawSparkle(canvas, -r * 0.38f, -r * 0.32f, r * (0.14f + 0.04f * cos(t * 6f)), Color.WHITE)
        drawSparkle(canvas, r * 0.48f, r * 0.18f, r * 0.12f, 0xFF67E8F9.toInt())
    }

    private fun drawDeepNodes(canvas: Canvas, r: Float, t: Float, accent: Int) {
        val angle = t * 1.4f
        sp.color = Color.argb(170, Color.red(accent), Color.green(accent), Color.blue(accent))
        sp.strokeWidth = r * 0.055f
        canvas.drawCircle(0f, 0f, r * 0.54f, sp)
        p.color = 0xFFFEF08A.toInt()
        canvas.drawCircle(0f, 0f, r * 0.22f, p)
        for (i in 0 until 5) {
            val a = angle + i * (2f * PI.toFloat() / 5f)
            val x = cos(a) * r * 0.54f
            val y = sin(a) * r * 0.54f
            canvas.drawLine(0f, 0f, x, y, sp)
            p.color = if (i % 2 == 0) Color.WHITE else 0xFF67E8F9.toInt()
            canvas.drawCircle(x, y, r * 0.13f, p)
        }
    }

    private fun drawVrHeadset(canvas: Canvas, r: Float, t: Float, accent: Int) {
        // Strap
        sp.color = 0xFF94A3B8.toInt()
        sp.strokeWidth = r * 0.14f
        canvas.drawLine(-r * 0.78f, -r * 0.06f, r * 0.78f, -r * 0.06f, sp)
        // Body
        p.shader = LinearGradient(-r * 0.7f, -r * 0.4f, r * 0.7f, r * 0.45f,
            intArrayOf(Color.WHITE, 0xFFCBD5E1.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.72f, -r * 0.36f, r * 0.72f, r * 0.36f)
        canvas.drawRoundRect(rect, r * 0.22f, r * 0.22f, p)
        // Glowing visor glass
        p.shader = LinearGradient(-r * 0.5f, -r * 0.2f, r * 0.5f, r * 0.2f,
            intArrayOf(0xFF0F172A.toInt(), accent, 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.58f, -r * 0.22f, r * 0.58f, r * 0.22f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        p.shader = null
        // Moving reflection
        val shift = sin(t * 2.5f) * r * 0.22f
        p.color = 0x99FFFFFF.toInt()
        canvas.drawCircle(shift, -r * 0.04f, r * 0.08f, p)
    }

    private fun drawHologram(canvas: Canvas, r: Float, t: Float, accent: Int) {
        // Base pad
        p.color = 0xFF334155.toInt()
        rect.set(-r * 0.54f, r * 0.48f, r * 0.54f, r * 0.70f)
        canvas.drawOval(rect, p)
        // Projection cone
        path.reset()
        path.moveTo(-r * 0.36f, r * 0.54f)
        path.lineTo(-r * 0.62f, -r * 0.34f)
        path.lineTo(r * 0.62f, -r * 0.34f)
        path.lineTo(r * 0.36f, r * 0.54f)
        path.close()
        p.shader = LinearGradient(0f, r * 0.54f, 0f, -r * 0.45f,
            intArrayOf(Color.argb(150, Color.red(accent), Color.green(accent), Color.blue(accent)), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, p)
        p.shader = null
        // Floating glowing 3D cube wireframe
        val bob = sin(t * 3.5f) * r * 0.08f
        sp.color = 0xFF67E8F9.toInt()
        sp.strokeWidth = r * 0.06f
        rect.set(-r * 0.32f, -r * 0.58f + bob, r * 0.32f, r * 0.06f + bob)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, sp)
        rect.set(-r * 0.16f, -r * 0.72f + bob, r * 0.48f, -r * 0.08f + bob)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, sp)
    }

    private fun drawMetaverseAvatar(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = accent
        sp.strokeWidth = r * 0.07f
        val pulse = 0.72f + 0.06f * sin(t * 3f)
        canvas.drawCircle(0f, 0f, r * pulse, sp)
        p.shader = LinearGradient(0f, -r * 0.45f, 0f, r * 0.5f, intArrayOf(Color.WHITE, accent), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, -r * 0.18f, r * 0.26f, p)
        rect.set(-r * 0.42f, r * 0.14f, r * 0.42f, r * 0.58f)
        canvas.drawRoundRect(rect, r * 0.24f, r * 0.24f, p)
        p.shader = null
    }

    private fun drawArScanner(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = Color.WHITE
        sp.strokeWidth = r * 0.09f
        val s = r * 0.64f
        val l = r * 0.26f
        // 4 corner brackets
        canvas.drawLine(-s, -s, -s + l, -s, sp); canvas.drawLine(-s, -s, -s, -s + l, sp)
        canvas.drawLine(s, -s, s - l, -s, sp); canvas.drawLine(s, -s, s, -s + l, sp)
        canvas.drawLine(-s, s, -s + l, s, sp); canvas.drawLine(-s, s, -s, s - l, sp)
        canvas.drawLine(s, s, s - l, s, sp); canvas.drawLine(s, s, s, s - l, sp)
        // Cube center
        p.color = accent
        canvas.drawCircle(0f, 0f, r * 0.24f, p)
        drawScanLine(canvas, -s * 0.85f, s * 0.85f, -s * 0.75f, s * 0.75f, t, 0xFF67E8F9.toInt())
    }

    private fun drawSmartGlasses(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.80f, -r * 0.28f, -r * 0.10f, r * 0.28f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        rect.set(r * 0.10f, -r * 0.28f, r * 0.80f, r * 0.28f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        sp.color = Color.WHITE
        sp.strokeWidth = r * 0.09f
        canvas.drawLine(-r * 0.12f, -r * 0.04f, r * 0.12f, -r * 0.04f, sp)
        // HUD glow inside lenses
        p.color = Color.argb(190, Color.red(accent), Color.green(accent), Color.blue(accent))
        canvas.drawCircle(-r * 0.45f, 0f, r * 0.16f, p)
        drawScanLine(canvas, r * 0.22f, r * 0.68f, -r * 0.16f, r * 0.16f, t, 0xFF67E8F9.toInt())
    }

    // ---- Cat 2: Gadgets, Devices & Hardware ----
    private fun drawSmartphone(canvas: Canvas, r: Float, t: Float, isTablet: Boolean) {
        val w = if (isTablet) r * 0.62f else r * 0.44f
        val h = if (isTablet) r * 0.74f else r * 0.78f
        p.color = 0xFF0F172A.toInt()
        rect.set(-w, -h, w, h)
        canvas.drawRoundRect(rect, r * 0.15f, r * 0.15f, p)
        p.shader = LinearGradient(-w, -h, w, h, intArrayOf(0xFF38BDF8.toInt(), 0xFF2563EB.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-w + r * 0.08f, -h + r * 0.08f, w - r * 0.08f, h - r * 0.08f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, p)
        p.shader = null
        // Moving screen sheen
        val dy = sin(t * 2.5f) * h * 0.2f
        p.color = 0x55FFFFFF
        rect.set(-w + r * 0.14f, -h * 0.35f + dy, w - r * 0.14f, -h * 0.08f + dy)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        sp.color = Color.WHITE
        sp.strokeWidth = r * 0.045f
        rect.set(-w, -h, w, h)
        canvas.drawRoundRect(rect, r * 0.15f, r * 0.15f, sp)
    }

    private fun drawFoldablePhone(canvas: Canvas, r: Float, t: Float) {
        val open = 0.7f + 0.3f * sin(t * 2.2f)
        val w = r * 0.38f * open
        p.shader = LinearGradient(-r * 0.7f, -r * 0.6f, 0f, r * 0.6f, intArrayOf(0xFF67E8F9.toInt(), 0xFF0284C7.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-w * 2f - r * 0.03f, -r * 0.66f, -r * 0.03f, r * 0.66f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, p)
        rect.set(r * 0.03f, -r * 0.66f, w * 2f + r * 0.03f, r * 0.66f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, p)
        p.shader = null
        sp.color = Color.WHITE
        sp.strokeWidth = r * 0.05f
        canvas.drawLine(0f, -r * 0.68f, 0f, r * 0.68f, sp)
    }

    private fun drawLaptop(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.62f, -r * 0.56f, r * 0.62f, r * 0.24f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, p)
        p.shader = LinearGradient(-r * 0.5f, -r * 0.48f, r * 0.5f, r * 0.16f, intArrayOf(accent, 0xFF1E3A8A.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.54f, -r * 0.48f, r * 0.54f, r * 0.16f)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        p.shader = null
        // Base deck
        p.color = 0xFFE2E8F0.toInt()
        path.reset()
        path.moveTo(-r * 0.62f, r * 0.24f); path.lineTo(r * 0.62f, r * 0.24f)
        path.lineTo(r * 0.80f, r * 0.50f); path.lineTo(-r * 0.80f, r * 0.50f)
        path.close()
        canvas.drawPath(path, p)
        drawSparkle(canvas, r * 0.30f, -r * 0.24f, r * (0.10f + 0.04f * sin(t * 5f)), Color.WHITE)
    }

    private fun drawDesktopPc(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.72f, -r * 0.60f, r * 0.72f, r * 0.26f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, p)
        p.shader = LinearGradient(-r * 0.6f, -r * 0.5f, r * 0.6f, r * 0.18f, intArrayOf(accent, 0xFF0F766E.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.62f, -r * 0.50f, r * 0.62f, r * 0.16f)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        p.shader = null
        p.color = 0xFFCBD5E1.toInt()
        rect.set(-r * 0.12f, r * 0.26f, r * 0.12f, r * 0.54f); canvas.drawRect(rect, p)
        rect.set(-r * 0.36f, r * 0.50f, r * 0.36f, r * 0.64f); canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        p.color = 0x99FFFFFF.toInt()
        val pulse = 0.6f + 0.4f * sin(t * 4f)
        rect.set(-r * 0.45f, -r * 0.22f, -r * 0.45f + r * 0.85f * pulse, -r * 0.08f)
        canvas.drawRoundRect(rect, r * 0.04f, r * 0.04f, p)
    }

    private fun drawSmartwatch(canvas: Canvas, r: Float, t: Float, beat: Float, accent: Int) {
        p.color = 0xFF475569.toInt()
        rect.set(-r * 0.28f, -r * 0.80f, r * 0.28f, r * 0.80f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, p)
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.48f, -r * 0.48f, r * 0.48f, r * 0.48f)
        canvas.drawRoundRect(rect, r * 0.22f, r * 0.22f, p)
        sp.color = accent
        sp.strokeWidth = r * 0.06f
        canvas.drawRoundRect(rect, r * 0.22f, r * 0.22f, sp)
        // Animated ring
        val sweep = (t * 90f) % 360f
        rect.set(-r * 0.30f, -r * 0.30f, r * 0.30f, r * 0.30f)
        sp.color = 0xFF34D399.toInt()
        canvas.drawArc(rect, -90f, 180f + 90f * sin(t * 2f), false, sp)
        p.color = Color.WHITE
        canvas.drawCircle(0f, 0f, r * (0.10f + beat * 0.05f), p)
        drawSparkle(canvas, r * 0.42f, -r * 0.48f, r * 0.09f * (0.6f + 0.4f * abs(sin(sweep))), Color.WHITE)
    }

    private fun drawEarbuds(canvas: Canvas, r: Float, t: Float) {
        val bob = sin(t * 4f) * r * 0.05f
        for (sign in listOf(-1f, 1f)) {
            p.color = Color.WHITE
            canvas.drawCircle(sign * r * 0.30f, -r * 0.22f + bob * sign, r * 0.22f, p)
            rect.set(sign * r * 0.30f - r * 0.09f, -r * 0.14f + bob * sign, sign * r * 0.30f + r * 0.09f, r * 0.52f + bob * sign)
            canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, p)
            p.color = 0xFF0F172A.toInt()
            canvas.drawCircle(sign * r * 0.22f, -r * 0.22f + bob * sign, r * 0.07f, p)
        }
    }

    private fun drawHeadphones(canvas: Canvas, r: Float, t: Float, beat: Float, accent: Int) {
        sp.color = Color.WHITE
        sp.strokeWidth = r * 0.13f
        rect.set(-r * 0.62f, -r * 0.62f, r * 0.62f, r * 0.62f)
        canvas.drawArc(rect, 180f, 180f, false, sp)
        val sc = 1f + beat * 0.08f + 0.03f * sin(t * 6f)
        p.color = accent
        rect.set(-r * 0.72f, -r * 0.04f, -r * 0.42f, r * 0.52f * sc)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        rect.set(r * 0.42f, -r * 0.04f, r * 0.72f, r * 0.52f * sc)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
    }

    private fun drawCpuChip(canvas: Canvas, r: Float, t: Float, accent: Int, label: String) {
        sp.color = 0xFFCBD5E1.toInt()
        sp.strokeWidth = r * 0.075f
        for (i in -1..1) {
            val o = i * r * 0.28f
            canvas.drawLine(o, -r * 0.76f, o, r * 0.76f, sp)
            canvas.drawLine(-r * 0.76f, o, r * 0.76f, o, sp)
        }
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.52f, -r * 0.52f, r * 0.52f, r * 0.52f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        sp.color = accent
        sp.strokeWidth = r * 0.07f
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, sp)
        if (label.isNotEmpty()) {
            drawTextCenter(canvas, label, 0f, 0f, r * 0.36f, Color.WHITE)
        }
        val glow = 0.5f + 0.5f * sin(t * 5f)
        p.color = Color.argb((glow * 120).toInt(), Color.red(accent), Color.green(accent), Color.blue(accent))
        canvas.drawCircle(0f, 0f, r * 0.18f, p)
    }

    private fun drawGpuCard(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = 0xFF1E293B.toInt()
        rect.set(-r * 0.80f, -r * 0.38f, r * 0.80f, r * 0.36f)
        canvas.drawRoundRect(rect, r * 0.12f, r * 0.12f, p)
        sp.color = accent
        sp.strokeWidth = r * 0.06f
        canvas.drawRoundRect(rect, r * 0.12f, r * 0.12f, sp)
        drawCoolingFan(canvas, r * 0.32f, -r * 0.01f, r * 0.28f, t, 0xFF34D399.toInt())
        drawCoolingFan(canvas, -r * 0.32f, -r * 0.01f, r * 0.28f, -t, 0xFF38BDF8.toInt())
        p.color = 0xFFFDE047.toInt()
        rect.set(-r * 0.45f, r * 0.36f, r * 0.45f, r * 0.50f)
        canvas.drawRect(rect, p)
    }

    private fun drawRamStick(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = 0xFF065F46.toInt()
        rect.set(-r * 0.82f, -r * 0.34f, r * 0.82f, r * 0.34f)
        canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, p)
        for (i in -1..1) {
            p.color = if ((i + (t * 3).toInt()) % 2 == 0) accent else 0xFF0F172A.toInt()
            rect.set(i * r * 0.48f - r * 0.17f, -r * 0.18f, i * r * 0.48f + r * 0.17f, r * 0.18f)
            canvas.drawRoundRect(rect, r * 0.05f, r * 0.05f, p)
        }
        p.color = 0xFFFDE047.toInt()
        for (i in -3..3) {
            rect.set(i * r * 0.20f - r * 0.06f, r * 0.24f, i * r * 0.20f + r * 0.06f, r * 0.42f)
            canvas.drawRect(rect, p)
        }
    }

    private fun drawSsdDrive(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = 0xFF1E293B.toInt()
        rect.set(-r * 0.78f, -r * 0.44f, r * 0.78f, r * 0.44f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        sp.color = accent
        sp.strokeWidth = r * 0.06f
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, sp)
        drawTextCenter(canvas, "SSD", -r * 0.16f, 0f, r * 0.34f, Color.WHITE)
        p.color = if (sin(t * 9f) > 0f) 0xFF34D399.toInt() else 0xFF065F46.toInt()
        canvas.drawCircle(r * 0.50f, 0f, r * 0.11f, p)
    }

    private fun drawSdCard(canvas: Canvas, r: Float, t: Float, accent: Int) {
        path.reset()
        path.moveTo(-r * 0.52f, -r * 0.70f); path.lineTo(r * 0.24f, -r * 0.70f)
        path.lineTo(r * 0.56f, -r * 0.36f); path.lineTo(r * 0.56f, r * 0.72f)
        path.lineTo(-r * 0.52f, r * 0.72f); path.close()
        p.color = 0xFF1E293B.toInt()
        canvas.drawPath(path, p)
        sp.color = accent; sp.strokeWidth = r * 0.06f; canvas.drawPath(path, sp)
        p.color = 0xFFFDE047.toInt()
        for (i in -2..1) {
            rect.set(i * r * 0.20f - r * 0.05f, -r * 0.52f, i * r * 0.20f + r * 0.05f, -r * 0.24f)
            canvas.drawRect(rect, p)
        }
        drawTextCenter(canvas, "SD", 0f, r * 0.22f, r * 0.38f, Color.WHITE)
        drawSparkle(canvas, r * 0.34f, r * 0.44f, r * (0.09f + 0.03f * sin(t * 5f)), 0xFF67E8F9.toInt())
    }

    private fun drawUsbDrive(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = 0xFFCBD5E1.toInt()
        rect.set(-r * 0.28f, -r * 0.74f, r * 0.28f, -r * 0.28f)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.16f, -r * 0.60f, -r * 0.06f, -r * 0.44f); canvas.drawRect(rect, p)
        rect.set(r * 0.06f, -r * 0.60f, r * 0.16f, -r * 0.44f); canvas.drawRect(rect, p)
        p.shader = LinearGradient(-r * 0.38f, -r * 0.3f, r * 0.38f, r * 0.7f, intArrayOf(accent, 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.38f, -r * 0.30f, r * 0.38f, r * 0.72f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
        p.shader = null
        p.color = if (sin(t * 8f) > 0f) 0xFF67E8F9.toInt() else Color.WHITE
        canvas.drawCircle(0f, r * 0.22f, r * 0.11f, p)
    }

    private fun drawMotherboard(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = 0xFF065F46.toInt()
        rect.set(-r * 0.72f, -r * 0.68f, r * 0.72f, r * 0.68f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        sp.color = 0xFFFDE047.toInt(); sp.strokeWidth = r * 0.055f
        canvas.drawLine(-r * 0.56f, -r * 0.28f, r * 0.56f, -r * 0.28f, sp)
        canvas.drawLine(-r * 0.20f, -r * 0.56f, -r * 0.20f, r * 0.56f, sp)
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.42f, -r * 0.42f, r * 0.12f, r * 0.12f); canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        p.color = accent
        canvas.drawCircle(r * 0.38f, r * 0.34f, r * (0.14f + 0.03f * sin(t * 6f)), p)
    }

    private fun drawCoolingFan(canvas: Canvas, r: Float, t: Float, accent: Int) {
        drawCoolingFan(canvas, 0f, 0f, r * 0.76f, t, accent)
    }

    private fun drawCoolingFan(canvas: Canvas, cx: Float, cy: Float, r: Float, t: Float, accent: Int) {
        canvas.save()
        canvas.translate(cx, cy)
        sp.color = accent
        sp.strokeWidth = r * 0.11f
        canvas.drawCircle(0f, 0f, r * 0.88f, sp)
        canvas.rotate(t * 220f)
        p.color = Color.WHITE
        for (i in 0 until 4) {
            canvas.rotate(90f)
            path.reset()
            path.moveTo(0f, 0f)
            path.quadTo(r * 0.55f, -r * 0.24f, r * 0.24f, -r * 0.72f)
            path.quadTo(-r * 0.16f, -r * 0.45f, 0f, 0f)
            path.close()
            canvas.drawPath(path, p)
        }
        p.color = accent
        canvas.drawCircle(0f, 0f, r * 0.22f, p)
        canvas.restore()
    }

    private fun drawDrone(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.08f
        canvas.drawLine(-r * 0.58f, -r * 0.38f, r * 0.58f, r * 0.38f, sp)
        canvas.drawLine(r * 0.58f, -r * 0.38f, -r * 0.58f, r * 0.38f, sp)
        val spin = sin(t * 28f) * r * 0.16f
        for ((x, y) in listOf(-r * 0.58f to -r * 0.38f, r * 0.58f to -r * 0.38f, -r * 0.58f to r * 0.38f, r * 0.58f to r * 0.38f)) {
            sp.color = accent; sp.strokeWidth = r * 0.06f
            canvas.drawCircle(x, y, r * 0.22f, sp)
            canvas.drawLine(x - spin, y, x + spin, y, sp)
        }
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.28f, -r * 0.20f, r * 0.28f, r * 0.20f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, p)
        p.color = 0xFF67E8F9.toInt(); canvas.drawCircle(0f, 0f, r * 0.10f, p)
    }

    private fun drawActionCam(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = 0xFF1E293B.toInt()
        rect.set(-r * 0.72f, -r * 0.46f, r * 0.72f, r * 0.52f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawCircle(r * 0.16f, r * 0.04f, r * 0.36f, p)
        p.shader = RadialGradient(r * 0.10f, -r * 0.04f, r * 0.30f, intArrayOf(Color.WHITE, accent, 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(r * 0.16f, r * 0.04f, r * 0.24f, p)
        p.shader = null
        // Blinking REC dot
        p.color = if (sin(t * 7f) > -0.2f) 0xFFEF4444.toInt() else 0xFF7F1D1D.toInt()
        canvas.drawCircle(-r * 0.44f, -r * 0.20f, r * 0.10f, p)
    }

    private fun drawGimbal(canvas: Canvas, r: Float, t: Float, accent: Int) {
        val tilt = sin(t * 3f) * 14f
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.11f
        canvas.drawLine(0f, r * 0.72f, 0f, r * 0.06f, sp)
        canvas.save()
        canvas.rotate(tilt, 0f, -r * 0.18f)
        sp.color = accent; sp.strokeWidth = r * 0.08f
        canvas.drawLine(-r * 0.42f, -r * 0.18f, r * 0.42f, -r * 0.18f, sp)
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.28f, -r * 0.56f, r * 0.28f, -r * 0.08f)
        canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, p)
        p.color = 0xFF67E8F9.toInt()
        rect.set(-r * 0.20f, -r * 0.48f, r * 0.20f, -r * 0.16f)
        canvas.drawRoundRect(rect, r * 0.05f, r * 0.05f, p)
        canvas.restore()
    }

    private fun drawCondenserMic(canvas: Canvas, r: Float, t: Float, beat: Float, accent: Int) {
        sp.color = accent; sp.strokeWidth = r * 0.09f
        rect.set(-r * 0.44f, -r * 0.30f, r * 0.44f, r * 0.38f)
        canvas.drawArc(rect, 0f, 180f, false, sp)
        canvas.drawLine(0f, r * 0.38f, 0f, r * 0.68f, sp)
        canvas.drawLine(-r * 0.34f, r * 0.68f, r * 0.34f, r * 0.68f, sp)
        p.shader = LinearGradient(-r * 0.25f, -r * 0.72f, r * 0.25f, r * 0.20f, intArrayOf(Color.WHITE, 0xFF94A3B8.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.26f, -r * 0.72f, r * 0.26f, r * 0.22f)
        canvas.drawRoundRect(rect, r * 0.26f, r * 0.26f, p)
        p.shader = null
        sp.color = 0xFF0F172A.toInt(); sp.strokeWidth = r * 0.04f
        for (i in 0..3) {
            val y = -r * 0.54f + i * r * 0.13f
            canvas.drawLine(-r * 0.16f, y, r * 0.16f, y, sp)
        }
        p.color = accent
        canvas.drawCircle(r * 0.52f, -r * 0.42f, r * (0.08f + beat * 0.05f + 0.03f * abs(sin(t * 7f))), p)
    }

    private fun drawWebcam(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = 0xFF475569.toInt()
        rect.set(-r * 0.48f, r * 0.48f, r * 0.48f, r * 0.68f)
        canvas.drawRoundRect(rect, r * 0.09f, r * 0.09f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawCircle(0f, -r * 0.08f, r * 0.54f, p)
        p.shader = RadialGradient(-r * 0.10f, -r * 0.18f, r * 0.42f, intArrayOf(Color.WHITE, accent, 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(0f, -r * 0.08f, r * 0.34f, p)
        p.shader = null
        p.color = if (sin(t * 5f) > 0f) 0xFF34D399.toInt() else 0xFF065F46.toInt()
        canvas.drawCircle(r * 0.30f, -r * 0.42f, r * 0.08f, p)
    }

    private fun drawWifiRouter(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.08f
        canvas.drawLine(-r * 0.44f, r * 0.12f, -r * 0.56f, -r * 0.58f, sp)
        canvas.drawLine(r * 0.44f, r * 0.12f, r * 0.56f, -r * 0.58f, sp)
        p.color = 0xFF1E293B.toInt()
        rect.set(-r * 0.76f, r * 0.10f, r * 0.76f, r * 0.56f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        for (i in 0..2) {
            p.color = if ((t * 5f).toInt() % 3 == i) 0xFF34D399.toInt() else accent
            canvas.drawCircle(-r * 0.38f + i * r * 0.24f, r * 0.33f, r * 0.075f, p)
        }
        sp.color = accent; sp.strokeWidth = r * 0.06f
        for (k in 1..2) {
            val rad = r * (0.18f + k * 0.15f)
            rect.set(-rad, -r * 0.32f - rad, rad, -r * 0.32f + rad)
            canvas.drawArc(rect, 215f, 110f, false, sp)
        }
    }

    private fun drawPowerBank(canvas: Canvas, r: Float, t: Float, beat: Float) {
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.54f, -r * 0.68f, r * 0.54f, r * 0.68f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
        val fill = 0.45f + 0.45f * abs(sin(t * 2f))
        p.color = 0xFF34D399.toInt()
        rect.set(-r * 0.36f, r * 0.50f - r * 0.96f * fill, r * 0.36f, r * 0.50f)
        canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, p)
        // Lightning bolt
        p.color = 0xFFFEF08A.toInt()
        path.reset()
        path.moveTo(r * 0.06f, -r * 0.38f); path.lineTo(-r * 0.20f, r * 0.06f)
        path.lineTo(0f, r * 0.06f); path.lineTo(-r * 0.08f, r * 0.40f)
        path.lineTo(r * 0.22f, -r * 0.06f); path.lineTo(0f, -r * 0.06f); path.close()
        canvas.scale(1f + beat * 0.08f, 1f + beat * 0.08f)
        canvas.drawPath(path, p)
    }

    private fun drawTypeCCharger(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = Color.WHITE
        rect.set(-r * 0.32f, -r * 0.68f, r * 0.32f, -r * 0.24f)
        canvas.drawRoundRect(rect, r * 0.12f, r * 0.12f, p)
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.20f, -r * 0.54f, r * 0.20f, -r * 0.38f)
        canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, p)
        p.color = accent
        rect.set(-r * 0.14f, -r * 0.24f, r * 0.14f, r * 0.28f)
        canvas.drawRoundRect(rect, r * 0.05f, r * 0.05f, p)
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.11f
        canvas.drawLine(0f, r * 0.28f, 0f, r * 0.72f, sp)
        drawSparkle(canvas, r * 0.46f, -r * 0.42f, r * (0.12f + 0.05f * sin(t * 9f)), 0xFFFEF08A.toInt())
    }

    // ---- Cat 3: Software, App & Coding ----
    private fun drawCodeBrackets(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.12f
        val pulse = r * 0.04f * sin(t * 4f)
        path.reset()
        path.moveTo(-r * 0.34f - pulse, -r * 0.38f); path.lineTo(-r * 0.72f - pulse, 0f); path.lineTo(-r * 0.34f - pulse, r * 0.38f)
        canvas.drawPath(path, sp)
        path.reset()
        path.moveTo(r * 0.34f + pulse, -r * 0.38f); path.lineTo(r * 0.72f + pulse, 0f); path.lineTo(r * 0.34f + pulse, r * 0.38f)
        canvas.drawPath(path, sp)
        sp.color = accent
        canvas.drawLine(r * 0.14f, -r * 0.48f, -r * 0.14f, r * 0.48f, sp)
    }

    private fun drawTerminal(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = 0xFF020617.toInt()
        rect.set(-r * 0.78f, -r * 0.56f, r * 0.78f, r * 0.56f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        sp.color = accent; sp.strokeWidth = r * 0.06f
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, sp)
        sp.color = 0xFF34D399.toInt(); sp.strokeWidth = r * 0.09f
        path.reset()
        path.moveTo(-r * 0.46f, -r * 0.20f); path.lineTo(-r * 0.16f, 0f); path.lineTo(-r * 0.46f, r * 0.20f)
        canvas.drawPath(path, sp)
        if (sin(t * 6f) > 0f) {
            canvas.drawLine(0f, r * 0.20f, r * 0.42f, r * 0.20f, sp)
        }
    }

    private fun drawBugIcon(canvas: Canvas, r: Float, t: Float, color: Int) {
        val wiggle = sin(t * 10f) * r * 0.05f
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.075f
        for (y in listOf(-r * 0.22f, 0f, r * 0.24f)) {
            canvas.drawLine(-r * 0.66f, y + wiggle, -r * 0.34f, y, sp)
            canvas.drawLine(r * 0.34f, y, r * 0.66f, y - wiggle, sp)
        }
        p.color = color
        rect.set(-r * 0.38f, -r * 0.42f, r * 0.38f, r * 0.54f)
        canvas.drawOval(rect, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(0f, -r * 0.44f, r * 0.20f, p)
        sp.color = 0xFF0F172A.toInt(); sp.strokeWidth = r * 0.055f
        canvas.drawLine(0f, -r * 0.20f, 0f, r * 0.50f, sp)
    }

    private fun drawApiNodes(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = accent; sp.strokeWidth = r * 0.07f
        canvas.drawLine(-r * 0.48f, -r * 0.30f, r * 0.48f, -r * 0.30f, sp)
        canvas.drawLine(-r * 0.48f, r * 0.30f, r * 0.48f, r * 0.30f, sp)
        canvas.drawLine(-r * 0.48f, -r * 0.30f, -r * 0.48f, r * 0.30f, sp)
        canvas.drawLine(r * 0.48f, -r * 0.30f, r * 0.48f, r * 0.30f, sp)
        drawTextCenter(canvas, "API", 0f, 0f, r * 0.42f, Color.WHITE)
        val dot = 0.5f + 0.5f * sin(t * 5f)
        p.color = 0xFFFEF08A.toInt()
        canvas.drawCircle(-r * 0.48f, -r * 0.30f, r * (0.10f + dot * 0.05f), p)
        canvas.drawCircle(r * 0.48f, r * 0.30f, r * (0.10f + dot * 0.05f), p)
    }

    private fun drawGitBranch(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.095f
        canvas.drawLine(-r * 0.32f, -r * 0.46f, -r * 0.32f, r * 0.46f, sp)
        path.reset()
        path.moveTo(r * 0.36f, -r * 0.24f); path.quadTo(r * 0.36f, r * 0.22f, -r * 0.32f, r * 0.22f)
        canvas.drawPath(path, sp)
        val p1 = 0.16f + 0.03f * sin(t * 5f)
        p.color = accent
        canvas.drawCircle(-r * 0.32f, -r * 0.46f, r * p1, p)
        canvas.drawCircle(-r * 0.32f, r * 0.46f, r * 0.16f, p)
        p.color = 0xFFFEF08A.toInt()
        canvas.drawCircle(r * 0.36f, -r * 0.26f, r * p1, p)
    }

    private fun drawDatabase(canvas: Canvas, r: Float, t: Float, accent: Int) {
        val w = r * 0.56f
        val h = r * 0.20f
        for (i in 1 downTo -1) {
            val cy = i * r * 0.34f
            p.color = if (i == -1) accent else 0xFF1E293B.toInt()
            rect.set(-w, cy - h, w, cy + h * 1.4f)
            canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
            sp.color = Color.WHITE; sp.strokeWidth = r * 0.05f
            rect.set(-w, cy - h, w, cy + h * 0.45f)
            canvas.drawOval(rect, sp)
            p.color = if (sin(t * 6f - i) > 0f) 0xFF34D399.toInt() else accent
            canvas.drawCircle(w * 0.60f, cy + h * 0.8f, r * 0.065f, p)
        }
    }

    private fun drawCloudServer(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = Color.WHITE
        canvas.drawCircle(-r * 0.28f, -r * 0.06f, r * 0.32f, p)
        canvas.drawCircle(r * 0.24f, -r * 0.12f, r * 0.34f, p)
        canvas.drawCircle(0f, -r * 0.32f, r * 0.32f, p)
        rect.set(-r * 0.56f, -r * 0.12f, r * 0.56f, r * 0.24f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        // Server rack bar below
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.52f, r * 0.32f, r * 0.52f, r * 0.64f)
        canvas.drawRoundRect(rect, r * 0.09f, r * 0.09f, p)
        p.color = if (sin(t * 7f) > 0f) 0xFF34D399.toInt() else accent
        canvas.drawCircle(-r * 0.30f, r * 0.48f, r * 0.08f, p)
        canvas.drawCircle(0f, r * 0.48f, r * 0.08f, p)
    }

    private fun drawFlowchart(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.06f
        canvas.drawLine(0f, -r * 0.38f, 0f, r * 0.38f, sp)
        canvas.drawLine(-r * 0.46f, r * 0.18f, r * 0.46f, r * 0.18f, sp)
        p.color = accent
        rect.set(-r * 0.38f, -r * 0.68f, r * 0.38f, -r * 0.32f)
        canvas.drawRoundRect(rect, r * 0.09f, r * 0.09f, p)
        p.color = 0xFFFEF08A.toInt()
        rect.set(-r * 0.68f, r * 0.02f, -r * 0.22f, r * 0.38f)
        canvas.drawRoundRect(rect, r * 0.09f, r * 0.09f, p)
        p.color = 0xFF34D399.toInt()
        rect.set(r * 0.22f, r * 0.02f, r * 0.68f, r * 0.38f)
        canvas.drawRoundRect(rect, r * 0.09f, r * 0.09f, p)
        drawSparkle(canvas, 0f, r * 0.54f, r * (0.10f + 0.03f * sin(t * 6f)), Color.WHITE)
    }

    private fun drawDownloadArrow(canvas: Canvas, r: Float, t: Float, accent: Int, label: String) {
        val bob = abs(sin(t * 5f)) * r * 0.10f
        p.color = Color.WHITE
        rect.set(-r * 0.14f, -r * 0.66f + bob, r * 0.14f, r * 0.06f + bob)
        canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        path.reset()
        path.moveTo(-r * 0.40f, -r * 0.04f + bob); path.lineTo(0f, r * 0.40f + bob); path.lineTo(r * 0.40f, -r * 0.04f + bob)
        path.close()
        canvas.drawPath(path, p)
        p.color = accent
        rect.set(-r * 0.66f, r * 0.48f, r * 0.66f, r * 0.68f)
        canvas.drawRoundRect(rect, r * 0.08f, r * 0.08f, p)
        if (label.isNotEmpty()) {
            drawTextCenter(canvas, label, 0f, -r * 0.46f, r * 0.22f, 0xFF0F172A.toInt())
        }
    }

    private fun drawInstallGear(canvas: Canvas, r: Float, t: Float, accent: Int) {
        drawSingleGear(canvas, 0f, 0f, r * 0.72f, 8, t * 48f, Color.WHITE)
        p.color = accent
        path.reset()
        path.moveTo(-r * 0.22f, -r * 0.04f); path.lineTo(0f, r * 0.24f); path.lineTo(r * 0.22f, -r * 0.04f)
        path.close()
        canvas.drawPath(path, p)
    }

    private fun drawUpdateRefresh(canvas: Canvas, r: Float, t: Float, accent: Int) {
        canvas.save()
        canvas.rotate(t * 85f)
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.14f
        rect.set(-r * 0.56f, -r * 0.56f, r * 0.56f, r * 0.56f)
        canvas.drawArc(rect, -40f, 260f, false, sp)
        p.color = accent
        path.reset()
        path.moveTo(r * 0.56f, -r * 0.56f); path.lineTo(r * 0.24f, -r * 0.28f); path.lineTo(r * 0.68f, -r * 0.14f)
        path.close()
        canvas.drawPath(path, p)
        canvas.restore()
    }

    private fun drawBell(canvas: Canvas, r: Float, t: Float, beat: Float) {
        canvas.save()
        canvas.rotate(sin(t * 11f) * (8f + beat * 8f))
        p.shader = LinearGradient(-r * 0.4f, -r * 0.6f, r * 0.4f, r * 0.4f,
            intArrayOf(0xFFFEF08A.toInt(), 0xFFF59E0B.toInt()), null, Shader.TileMode.CLAMP)
        path.reset()
        path.moveTo(0f, -r * 0.68f)
        path.quadTo(r * 0.44f, -r * 0.52f, r * 0.46f, r * 0.12f)
        path.lineTo(r * 0.64f, r * 0.36f); path.lineTo(-r * 0.64f, r * 0.36f)
        path.lineTo(-r * 0.46f, r * 0.12f); path.quadTo(-r * 0.44f, -r * 0.52f, 0f, -r * 0.68f)
        path.close()
        canvas.drawPath(path, p)
        p.shader = null
        p.color = 0xFF78350F.toInt(); canvas.drawCircle(0f, r * 0.50f, r * 0.15f, p)
        canvas.restore()
    }

    private fun drawPushMessage(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = Color.WHITE
        rect.set(-r * 0.72f, -r * 0.48f, r * 0.72f, r * 0.40f)
        canvas.drawRoundRect(rect, r * 0.22f, r * 0.22f, p)
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.50f, -r * 0.20f, r * 0.24f, -r * 0.04f); canvas.drawRoundRect(rect, r * 0.04f, r * 0.04f, p)
        rect.set(-r * 0.50f, r * 0.06f, r * 0.48f, r * 0.20f); canvas.drawRoundRect(rect, r * 0.04f, r * 0.04f, p)
        p.color = if (sin(t * 7f) > -0.2f) 0xFFEF4444.toInt() else accent
        canvas.drawCircle(r * 0.62f, -r * 0.42f, r * 0.20f, p)
    }

    private fun drawThemeToggle(canvas: Canvas, r: Float, t: Float) {
        val slide = 0.5f + 0.5f * sin(t * 2.5f)
        p.color = if (slide > 0.5f) 0xFF0F172A.toInt() else 0xFFFDE047.toInt()
        rect.set(-r * 0.76f, -r * 0.38f, r * 0.76f, r * 0.38f)
        canvas.drawRoundRect(rect, r * 0.38f, r * 0.38f, p)
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.06f
        canvas.drawRoundRect(rect, r * 0.38f, r * 0.38f, sp)
        val cx = -r * 0.38f + r * 0.76f * slide
        p.color = if (slide > 0.5f) 0xFF67E8F9.toInt() else 0xFFF97316.toInt()
        canvas.drawCircle(cx, 0f, r * 0.26f, p)
    }

    private fun drawSpinner(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = Color.argb(65, 255, 255, 255); sp.strokeWidth = r * 0.14f
        canvas.drawCircle(0f, 0f, r * 0.58f, sp)
        sp.color = accent
        rect.set(-r * 0.58f, -r * 0.58f, r * 0.58f, r * 0.58f)
        canvas.drawArc(rect, (t * 220f) % 360f, 110f, false, sp)
    }

    // ---- Cat 4: Cyber Security & Privacy ----
    private fun drawPadlock(canvas: Canvas, r: Float, t: Float, bodyColor: Int) {
        sp.color = 0xFFE2E8F0.toInt(); sp.strokeWidth = r * 0.16f
        rect.set(-r * 0.34f, -r * 0.70f, r * 0.34f, r * 0.04f)
        canvas.drawArc(rect, 180f, 180f, false, sp)
        p.shader = LinearGradient(-r * 0.5f, -r * 0.1f, r * 0.5f, r * 0.7f,
            intArrayOf(Color.WHITE, bodyColor, 0xFFB45309.toInt()), null, Shader.TileMode.CLAMP)
        rect.set(-r * 0.54f, -r * 0.10f, r * 0.54f, r * 0.68f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
        p.shader = null
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(0f, r * 0.20f, r * 0.13f, p)
        rect.set(-r * 0.07f, r * 0.22f, r * 0.07f, r * 0.48f); canvas.drawRoundRect(rect, r * 0.04f, r * 0.04f, p)
        drawSparkle(canvas, r * 0.42f, -r * 0.44f, r * (0.09f + 0.04f * sin(t * 5f)), Color.WHITE)
    }

    private fun drawShield(canvas: Canvas, r: Float, t: Float, color: Int, text: String) {
        path.reset()
        path.moveTo(0f, -r * 0.78f)
        path.lineTo(r * 0.66f, -r * 0.50f)
        path.quadTo(r * 0.64f, r * 0.22f, 0f, r * 0.78f)
        path.quadTo(-r * 0.64f, r * 0.22f, -r * 0.66f, -r * 0.50f)
        path.close()
        p.shader = LinearGradient(0f, -r * 0.78f, 0f, r * 0.78f,
            intArrayOf(color, 0xFF0F172A.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, p)
        p.shader = null
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.07f
        canvas.drawPath(path, sp)
        drawTextCenter(canvas, text, 0f, -r * 0.04f, if (text.length > 2) r * 0.30f else r * 0.56f, Color.WHITE)
        drawSparkle(canvas, -r * 0.32f, -r * 0.36f, r * (0.09f + 0.03f * sin(t * 6f)), Color.WHITE)
    }

    private fun drawFingerprint(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.06f
        for (i in 1..4) {
            val rad = r * (0.14f + i * 0.14f)
            rect.set(-rad * 0.85f, -rad, rad * 0.85f, rad)
            canvas.drawArc(rect, 190f + i * 8f, 200f - i * 10f, false, sp)
        }
        drawScanLine(canvas, -r * 0.68f, r * 0.68f, -r * 0.60f, r * 0.60f, t, accent)
    }

    private fun drawFaceId(canvas: Canvas, r: Float, t: Float, accent: Int) {
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.09f
        val s = r * 0.64f; val l = r * 0.24f
        canvas.drawLine(-s, -s, -s + l, -s, sp); canvas.drawLine(-s, -s, -s, -s + l, sp)
        canvas.drawLine(s, -s, s - l, -s, sp); canvas.drawLine(s, -s, s, -s + l, sp)
        canvas.drawLine(-s, s, -s + l, s, sp); canvas.drawLine(-s, s, -s, s - l, sp)
        canvas.drawLine(s, s, s - l, s, sp); canvas.drawLine(s, s, s, s - l, sp)
        p.color = Color.WHITE
        canvas.drawCircle(-r * 0.22f, -r * 0.16f, r * 0.08f, p)
        canvas.drawCircle(r * 0.22f, -r * 0.16f, r * 0.08f, p)
        sp.strokeWidth = r * 0.07f
        rect.set(-r * 0.24f, r * 0.02f, r * 0.24f, r * 0.34f)
        canvas.drawArc(rect, 20f, 140f, false, sp)
        drawScanLine(canvas, -s * 0.8f, s * 0.8f, -s * 0.7f, s * 0.7f, t, accent)
    }

    private fun drawIrisScanner(canvas: Canvas, r: Float, t: Float, accent: Int) {
        path.reset()
        path.moveTo(-r * 0.78f, 0f)
        path.quadTo(0f, -r * 0.58f, r * 0.78f, 0f)
        path.quadTo(0f, r * 0.58f, -r * 0.78f, 0f)
        path.close()
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.08f; canvas.drawPath(path, sp)
        p.color = accent; canvas.drawCircle(0f, 0f, r * 0.28f, p)
        p.color = 0xFF0F172A.toInt(); canvas.drawCircle(0f, 0f, r * 0.13f, p)
        drawScanLine(canvas, -r * 0.58f, r * 0.58f, -r * 0.36f, r * 0.36f, t, 0xFF67E8F9.toInt())
    }

    private fun drawTwoFaOtp(canvas: Canvas, r: Float, t: Float, accent: Int) {
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.78f, -r * 0.44f, r * 0.78f, r * 0.44f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        sp.color = accent; sp.strokeWidth = r * 0.07f; canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, sp)
        val digits = if (sin(t * 2f) > 0f) "4829" else "2FA"
        drawTextCenter(canvas, digits, 0f, 0f, r * 0.42f, 0xFFFEF08A.toInt())
    }

    private fun drawKey(canvas: Canvas, r: Float, t: Float, color: Int) {
        canvas.save()
        canvas.rotate(-35f + sin(t * 3f) * 8f)
        sp.color = color; sp.strokeWidth = r * 0.16f
        canvas.drawCircle(-r * 0.36f, 0f, r * 0.28f, sp)
        canvas.drawLine(-r * 0.06f, 0f, r * 0.68f, 0f, sp)
        canvas.drawLine(r * 0.34f, 0f, r * 0.34f, r * 0.28f, sp)
        canvas.drawLine(r * 0.62f, 0f, r * 0.62f, r * 0.24f, sp)
        canvas.restore()
    }

    private fun drawHacker(canvas: Canvas, r: Float, t: Float) {
        p.color = 0xFF0F172A.toInt()
        path.reset()
        path.moveTo(0f, -r * 0.74f)
        path.quadTo(r * 0.72f, -r * 0.32f, r * 0.66f, r * 0.66f)
        path.lineTo(-r * 0.66f, r * 0.66f)
        path.quadTo(-r * 0.72f, -r * 0.32f, 0f, -r * 0.74f)
        path.close()
        canvas.drawPath(path, p)
        sp.color = 0xFFFB7185.toInt(); sp.strokeWidth = r * 0.06f; canvas.drawPath(path, sp)
        p.color = 0xFF020617.toInt(); canvas.drawCircle(0f, -r * 0.14f, r * 0.30f, p)
        // Glowing menacing eyes
        val glow = if (sin(t * 6f) > -0.4f) 0xFFFF2A2A.toInt() else 0xFF991B1B.toInt()
        p.color = glow
        canvas.drawCircle(-r * 0.14f, -r * 0.14f, r * 0.07f, p)
        canvas.drawCircle(r * 0.14f, -r * 0.14f, r * 0.07f, p)
    }

    private fun drawVirus(canvas: Canvas, r: Float, t: Float) {
        canvas.save()
        canvas.rotate(t * 25f)
        sp.color = 0xFFFB7185.toInt(); sp.strokeWidth = r * 0.09f
        for (i in 0 until 8) {
            val a = i * (PI / 4.0)
            val ex = (cos(a) * r * 0.72f).toFloat()
            val ey = (sin(a) * r * 0.72f).toFloat()
            canvas.drawLine(0f, 0f, ex, ey, sp)
            p.color = 0xFFFEF08A.toInt()
            canvas.drawCircle(ex, ey, r * 0.09f, p)
        }
        p.color = 0xFFE11D48.toInt(); canvas.drawCircle(0f, 0f, r * 0.44f, p)
        p.color = 0xFFFFE4E6.toInt()
        canvas.drawCircle(-r * 0.16f, -r * 0.12f, r * 0.10f, p)
        canvas.drawCircle(r * 0.18f, r * 0.14f, r * 0.08f, p)
        canvas.restore()
    }

    private fun drawPhishing(canvas: Canvas, r: Float, t: Float) {
        canvas.save()
        canvas.rotate(sin(t * 4f) * 10f)
        sp.color = 0xFFFEF08A.toInt(); sp.strokeWidth = r * 0.12f
        canvas.drawLine(0f, -r * 0.72f, 0f, r * 0.24f, sp)
        rect.set(-r * 0.46f, -r * 0.08f, 0f, r * 0.62f)
        canvas.drawArc(rect, 0f, 180f, false, sp)
        p.color = 0xFFEF4444.toInt()
        path.reset()
        path.moveTo(-r * 0.46f, r * 0.10f); path.lineTo(-r * 0.66f, r * 0.30f); path.lineTo(-r * 0.34f, r * 0.34f)
        path.close()
        canvas.drawPath(path, p)
        canvas.restore()
    }

    private fun drawWarningTri(canvas: Canvas, r: Float, t: Float, beat: Float) {
        val sc = 1f + beat * 0.07f + 0.03f * abs(sin(t * 7f))
        canvas.save()
        canvas.scale(sc, sc)
        path.reset()
        path.moveTo(0f, -r * 0.72f); path.lineTo(r * 0.74f, r * 0.60f); path.lineTo(-r * 0.74f, r * 0.60f); path.close()
        p.shader = LinearGradient(0f, -r * 0.7f, 0f, r * 0.6f, intArrayOf(0xFFFEF08A.toInt(), 0xFFF59E0B.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, p); p.shader = null
        sp.color = Color.WHITE; sp.strokeWidth = r * 0.06f; canvas.drawPath(path, sp)
        p.color = 0xFF0F172A.toInt()
        rect.set(-r * 0.09f, -r * 0.28f, r * 0.09f, r * 0.20f); canvas.drawRoundRect(rect, r * 0.05f, r * 0.05f, p)
        canvas.drawCircle(0f, r * 0.38f, r * 0.10f, p)
        canvas.restore()
    }

    private fun drawFirewall(canvas: Canvas, r: Float, t: Float) {
        p.color = 0xFFDC2626.toInt()
        val rows = listOf(-r * 0.42f, -r * 0.06f, r * 0.30f)
        rows.forEachIndexed { idx, y ->
            val off = if (idx == 1) r * 0.22f else 0f
            rect.set(-r * 0.72f, y, -r * 0.04f + off * 0.3f, y + r * 0.28f)
            canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
            rect.set(r * 0.04f + off * 0.3f, y, r * 0.72f, y + r * 0.28f)
            canvas.drawRoundRect(rect, r * 0.06f, r * 0.06f, p)
        }
        val fl = 0.20f + 0.07f * sin(t * 9f)
        p.color = 0xFFFEF08A.toInt()
        canvas.drawCircle(0f, -r * 0.48f, r * fl, p)
    }

    private fun drawSpamBlock(canvas: Canvas, r: Float, t: Float) {
        val sc = 1f + 0.04f * sin(t * 6f)
        canvas.save()
        canvas.scale(sc, sc)
        sp.color = 0xFFFF4D4D.toInt(); sp.strokeWidth = r * 0.18f
        canvas.drawCircle(0f, 0f, r * 0.62f, sp)
        canvas.drawLine(-r * 0.44f, -r * 0.44f, r * 0.44f, r * 0.44f, sp)
        canvas.restore()
    }
}
