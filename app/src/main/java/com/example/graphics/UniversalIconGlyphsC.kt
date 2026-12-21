package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Handcrafted animated 3D vector glyphs for:
 * - Category 5: People, Roles, Emotions & Actions (28 icons)
 * - Category 6: Election, Voting & Symbols (24 icons)
 * - Category 7: Daily Life, Documents & Neutral Editorial (24 icons)
 */
object UniversalIconGlyphsC {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val s = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val rect = RectF()
    private val path = Path()

    fun draw(canvas: Canvas, id: UniversalIconId, r: Float, t: Float, beat: Float, accent: Int): Boolean {
        when (id) {
            // ==================== PEOPLE, ROLES & EMOTIONS ====================
            UniversalIconId.PPL_PERSON -> drawPerson(canvas, r, 0xFF93C5FD.toInt(), 0xFF4F46E5.toInt())
            UniversalIconId.PPL_MAN -> drawPerson(canvas, r, 0xFFFDE68A.toInt(), 0xFF0284C7.toInt(), tie = true)
            UniversalIconId.PPL_WOMAN -> drawPerson(canvas, r, 0xFFFDE68A.toInt(), 0xFFEC4899.toInt(), hijab = true)
            UniversalIconId.PPL_CHILD -> drawPerson(canvas, r * 0.84f, 0xFFFDE68A.toInt(), 0xFFF97316.toInt())
            UniversalIconId.PPL_ELDER -> drawPerson(canvas, r, 0xFFE2E8F0.toInt(), 0xFF64748B.toInt(), glasses = true)
            UniversalIconId.PPL_FAMILY -> drawGroup(canvas, r, 3, 0xFF6EE7B7.toInt(), 0xFF059669.toInt())
            UniversalIconId.PPL_CROWD -> drawGroup(canvas, r, 4, 0xFFC4B5FD.toInt(), 0xFF6D28D9.toInt())
            UniversalIconId.PPL_DOCTOR -> drawPerson(canvas, r, 0xFFFDE68A.toInt(), Color.WHITE, steth = true)
            UniversalIconId.PPL_NURSE -> drawPerson(canvas, r, 0xFFFDE68A.toInt(), 0xFFFBCFE8.toInt(), cap = Color.WHITE, cross = true)
            UniversalIconId.PPL_TEACHER -> drawPerson(canvas, r, 0xFFFDE68A.toInt(), 0xFF0F766E.toInt(), glasses = true, tie = true)
            UniversalIconId.PPL_STUDENT -> drawStudent(canvas, r)
            UniversalIconId.PPL_POLICE -> drawPerson(canvas, r, 0xFFFDE68A.toInt(), 0xFF1E3A8A.toInt(), cap = 0xFF1D4ED8.toInt(), badge = true)
            UniversalIconId.PPL_LAWYER_JUDGE -> drawGavel(canvas, r, t)
            UniversalIconId.PPL_FARMER -> drawPerson(canvas, r, 0xFFFDE68A.toInt(), 0xFF16A34A.toInt(), hat = 0xFFFACC15.toInt())
            UniversalIconId.PPL_WORKER -> drawPerson(canvas, r, 0xFFFDE68A.toInt(), 0xFFEA580C.toInt(), cap = 0xFFFACC15.toInt())
            UniversalIconId.PPL_ENGINEER -> drawPerson(canvas, r, 0xFFFDE68A.toInt(), 0xFF0284C7.toInt(), cap = Color.WHITE)
            UniversalIconId.PPL_BUSINESS -> drawBriefcase(canvas, r, accent)
            UniversalIconId.PPL_JOURNALIST -> drawNewspaper(canvas, r)
            UniversalIconId.PPL_DRIVER -> drawSteeringWheel(canvas, r, t, accent)
            UniversalIconId.PPL_EXPAT -> drawGlobePlane(canvas, r, t)
            UniversalIconId.PPL_IMAM -> drawPerson(canvas, r, 0xFFFDE68A.toInt(), 0xFF047857.toInt(), cap = Color.WHITE)
            UniversalIconId.EMO_HAPPY -> drawEmoji(canvas, r, 0xFFFACC15.toInt(), mood = 0)
            UniversalIconId.EMO_SAD -> drawEmoji(canvas, r, 0xFF93C5FD.toInt(), mood = 1)
            UniversalIconId.EMO_ANGRY -> drawEmoji(canvas, r, 0xFFEF4444.toInt(), mood = 2)
            UniversalIconId.EMO_THINKING -> drawEmoji(canvas, r, 0xFFD8B4FE.toInt(), mood = 3)
            UniversalIconId.ACT_HANDSHAKE -> drawHandshake(canvas, r, t)
            UniversalIconId.ACT_WALK_RUN -> drawRunner(canvas, r, t, accent)
            UniversalIconId.ACT_CLAP_PRAY -> drawPrayHands(canvas, r, t)

            // ==================== ELECTION, VOTING & SYMBOLS ====================
            UniversalIconId.ELC_BALLOT_BOX -> drawBallotBox(canvas, r, t)
            UniversalIconId.ELC_BALLOT_PAPER -> drawBallotPaper(canvas, r, t)
            UniversalIconId.ELC_POLLING_CENTER -> drawPollingCenter(canvas, r)
            UniversalIconId.ELC_INKED_FINGER -> drawInkedFinger(canvas, r, t)
            UniversalIconId.ELC_EVM -> drawEvmMachine(canvas, r, t)
            UniversalIconId.ELC_BOAT_SYMBOL -> drawSimpleBoatSymbol(canvas, r, t)
            UniversalIconId.ELC_PADDY_SYMBOL -> drawPaddySheaf(canvas, r, t)
            UniversalIconId.ELC_PLOUGH_SYMBOL -> drawPlough(canvas, r)
            UniversalIconId.ELC_SCALE_SYMBOL -> drawBalanceScale(canvas, r, t)
            UniversalIconId.ELC_FAN_SYMBOL -> drawHandFan(canvas, r, t)
            UniversalIconId.ELC_MEGAPHONE -> drawMegaphone(canvas, r, t)
            UniversalIconId.ELC_RALLY -> drawFlagRally(canvas, r, t)
            UniversalIconId.ELC_POSTER -> drawPoster(canvas, r)
            UniversalIconId.ELC_CANDIDATE -> drawPerson(canvas, r, 0xFFFDE68A.toInt(), 0xFF006A4E.toInt(), tie = true, badge = true)
            UniversalIconId.ELC_RESULT_COUNT -> drawBarResult(canvas, r, t)
            UniversalIconId.ELC_PARLIAMENT -> drawParliament(canvas, r)
            UniversalIconId.ELC_CONSTITUTION -> drawBook(canvas, r, 0xFF047857.toInt(), 0xFFFDE047.toInt())
            UniversalIconId.ELC_VICTORY -> drawVictoryV(canvas, r, t)
            UniversalIconId.ELC_ROSE_SYMBOL -> drawFlower(canvas, r, 0xFFF43F5E.toInt())
            UniversalIconId.ELC_CANDLE_SYMBOL -> drawCandle(canvas, r, t)
            UniversalIconId.ELC_STAR_SYMBOL -> drawStar(canvas, r, 0xFFFDE047.toInt(), t)
            UniversalIconId.ELC_UMBRELLA_SYMBOL -> drawUmbrella(canvas, r)
            UniversalIconId.ELC_APPLE_SYMBOL -> drawApple(canvas, r)
            UniversalIconId.ELC_CLOCK_SYMBOL -> drawClock(canvas, r, t)

            // ==================== DAILY LIFE, DOCS & EDITORIAL ====================
            UniversalIconId.DAY_CHECK_RIGHT -> drawCheck(canvas, r, 0xFF4ADE80.toInt())
            UniversalIconId.DAY_CROSS_WRONG -> drawCross(canvas, r, 0xFFF87171.toInt())
            UniversalIconId.DAY_WARNING -> drawWarning(canvas, r, t)
            UniversalIconId.DAY_INFO -> drawCircleMark(canvas, r, 0xFF38BDF8.toInt(), "i")
            UniversalIconId.DAY_IDEA_BULB -> drawBulb(canvas, r, t)
            UniversalIconId.DAY_QUESTION -> drawCircleMark(canvas, r, 0xFFC084FC.toInt(), "?")
            UniversalIconId.DAY_CLOCK -> drawClock(canvas, r, t)
            UniversalIconId.DAY_CALENDAR -> drawCalendar(canvas, r)
            UniversalIconId.DAY_HOME -> drawHome(canvas, r)
            UniversalIconId.DAY_SHOP_MARKET -> drawShop(canvas, r)
            UniversalIconId.DAY_FOOD -> drawFoodBowl(canvas, r, t)
            UniversalIconId.DAY_WATER -> drawWaterDrop(canvas, r, t)
            UniversalIconId.DAY_FIRE -> drawFlame(canvas, r, t)
            UniversalIconId.DAY_HOSPITAL -> drawHospitalCross(canvas, r)
            UniversalIconId.DAY_SCHOOL_BOOK -> drawBook(canvas, r, 0xFF2563EB.toInt(), 0xFFFEF08A.toInt())
            UniversalIconId.DAY_NID_CARD -> drawIdCard(canvas, r, 0xFF006A4E.toInt(), "NID")
            UniversalIconId.DAY_PASSPORT -> drawPassport(canvas, r)
            UniversalIconId.DAY_DRIVING_LICENSE -> drawIdCard(canvas, r, 0xFF0284C7.toInt(), "DL")
            UniversalIconId.DAY_BIRTH_CERT -> drawDocument(canvas, r)
            UniversalIconId.DAY_SIM_CARD -> drawSimCard(canvas, r, accent)
            UniversalIconId.DAY_ELECTRICITY -> drawBolt(canvas, r, t)
            UniversalIconId.DAY_WEATHER_RAIN -> drawRainCloud(canvas, r, t)
            UniversalIconId.DAY_MOSQUE -> drawMosque(canvas, r)
            UniversalIconId.DAY_TROPHY -> drawTrophy(canvas, r, t)

            else -> return false
        }
        return true
    }

    // ==================== PEOPLE HELPERS ====================

    private fun drawPerson(
        canvas: Canvas, r: Float, skin: Int, shirt: Int,
        tie: Boolean = false, hijab: Boolean = false, glasses: Boolean = false,
        steth: Boolean = false, cap: Int? = null, cross: Boolean = false,
        hat: Int? = null, badge: Boolean = false
    ) {
        if (hijab) {
            p.color = shirt
            canvas.drawCircle(0f, -r * 0.28f, r * 0.44f, p)
        }
        // Shoulders
        p.color = shirt
        canvas.drawArc(RectF(-r * 0.72f, r * 0.08f, r * 0.72f, r * 1.24f), 180f, 180f, true, p)
        // Head
        p.color = skin
        canvas.drawCircle(0f, -r * 0.28f, r * 0.34f, p)
        if (tie) {
            p.color = 0xFFEF4444.toInt()
            path.reset()
            path.moveTo(0f, r * 0.14f); path.lineTo(-r * 0.10f, r * 0.54f); path.lineTo(0f, r * 0.68f); path.lineTo(r * 0.10f, r * 0.54f); path.close()
            canvas.drawPath(path, p)
        }
        if (glasses) {
            s.color = 0xFF0F172A.toInt(); s.strokeWidth = r * 0.06f
            canvas.drawCircle(-r * 0.13f, -r * 0.28f, r * 0.10f, s)
            canvas.drawCircle(r * 0.13f, -r * 0.28f, r * 0.10f, s)
            canvas.drawLine(-r * 0.03f, -r * 0.28f, r * 0.03f, -r * 0.28f, s)
        }
        if (steth) {
            s.color = 0xFF0284C7.toInt(); s.strokeWidth = r * 0.08f
            canvas.drawArc(RectF(-r * 0.30f, r * 0.06f, r * 0.30f, r * 0.54f), 0f, 180f, false, s)
        }
        if (cap != null) {
            p.color = cap
            canvas.drawArc(RectF(-r * 0.36f, -r * 0.70f, r * 0.36f, -r * 0.20f), 180f, 180f, true, p)
            if (cross) {
                p.color = 0xFFDC2626.toInt()
                canvas.drawRect(-r * 0.05f, -r * 0.62f, r * 0.05f, -r * 0.42f, p)
                canvas.drawRect(-r * 0.10f, -r * 0.57f, r * 0.10f, -r * 0.47f, p)
            }
        }
        if (hat != null) {
            p.color = hat
            canvas.drawOval(RectF(-r * 0.62f, -r * 0.56f, r * 0.62f, -r * 0.36f), p)
            canvas.drawArc(RectF(-r * 0.32f, -r * 0.76f, r * 0.32f, -r * 0.42f), 180f, 180f, true, p)
        }
        if (badge) {
            p.color = 0xFFFDE047.toInt()
            canvas.drawCircle(r * 0.28f, r * 0.38f, r * 0.11f, p)
        }
    }

    private fun drawGroup(canvas: Canvas, r: Float, count: Int, skin: Int, shirt: Int) {
        val offsets = if (count == 3) listOf(-0.44f, 0.44f, 0f) else listOf(-0.56f, -0.18f, 0.18f, 0.56f)
        for (ox in offsets) {
            canvas.save()
            canvas.translate(r * ox, if (ox == 0f) -r * 0.06f else r * 0.04f)
            val sc = if (ox == 0f) 0.62f else 0.52f
            p.color = shirt
            canvas.drawArc(RectF(-r * sc * 0.85f, r * 0.12f, r * sc * 0.85f, r * 0.90f), 180f, 180f, true, p)
            p.color = skin
            canvas.drawCircle(0f, -r * 0.16f, r * sc * 0.48f, p)
            canvas.restore()
        }
    }

    private fun drawStudent(canvas: Canvas, r: Float) {
        p.color = Color.WHITE
        canvas.drawArc(RectF(-r * 0.62f, r * 0.16f, r * 0.62f, r * 1.10f), 180f, 180f, true, p)
        p.color = 0xFFFDE68A.toInt()
        canvas.drawCircle(0f, -r * 0.18f, r * 0.30f, p)
        // Graduation cap
        p.color = 0xFF0F172A.toInt()
        path.reset()
        path.moveTo(0f, -r * 0.78f); path.lineTo(r * 0.68f, -r * 0.48f); path.lineTo(0f, -r * 0.24f); path.lineTo(-r * 0.68f, -r * 0.48f); path.close()
        canvas.drawPath(path, p)
        s.color = 0xFFFACC15.toInt(); s.strokeWidth = r * 0.06f
        canvas.drawLine(r * 0.58f, -r * 0.46f, r * 0.58f, -r * 0.04f, s)
    }

    private fun drawGavel(canvas: Canvas, r: Float, t: Float) {
        val hit = sin(t * 5f) * 14f
        canvas.save()
        canvas.rotate(-22f + hit)
        s.color = 0xFFFDE68A.toInt(); s.strokeWidth = r * 0.16f
        canvas.drawLine(-r * 0.66f, r * 0.56f, r * 0.24f, -r * 0.24f, s)
        p.color = 0xFFD97706.toInt()
        rect.set(-r * 0.14f, -r * 0.54f, r * 0.56f, -r * 0.06f)
        canvas.drawRoundRect(rect, r * 0.12f, r * 0.12f, p)
        canvas.restore()
        p.color = 0xFFFDE047.toInt()
        canvas.drawRoundRect(RectF(-r * 0.64f, r * 0.54f, r * 0.64f, r * 0.74f), r * 0.08f, r * 0.08f, p)
    }

    private fun drawBriefcase(canvas: Canvas, r: Float, accent: Int) {
        s.color = accent; s.strokeWidth = r * 0.12f
        canvas.drawRoundRect(RectF(-r * 0.30f, -r * 0.66f, r * 0.30f, -r * 0.24f), r * 0.12f, r * 0.12f, s)
        p.color = 0xFFD97706.toInt()
        rect.set(-r * 0.80f, -r * 0.36f, r * 0.80f, r * 0.58f)
        canvas.drawRoundRect(rect, r * 0.18f, r * 0.18f, p)
        p.color = 0xFFFDE047.toInt()
        canvas.drawRect(-r * 0.14f, r * 0.02f, r * 0.14f, r * 0.26f, p)
    }

    private fun drawNewspaper(canvas: Canvas, r: Float) {
        p.color = Color.WHITE
        rect.set(-r * 0.76f, -r * 0.66f, r * 0.76f, r * 0.66f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        p.color = 0xFFDC2626.toInt()
        canvas.drawRect(-r * 0.56f, -r * 0.48f, r * 0.56f, -r * 0.18f, p)
        s.color = 0xFF475569.toInt(); s.strokeWidth = r * 0.08f
        canvas.drawLine(-r * 0.54f, r * 0.04f, r * 0.54f, r * 0.04f, s)
        canvas.drawLine(-r * 0.54f, r * 0.24f, r * 0.54f, r * 0.24f, s)
        canvas.drawLine(-r * 0.54f, r * 0.44f, r * 0.18f, r * 0.44f, s)
    }

    private fun drawSteeringWheel(canvas: Canvas, r: Float, t: Float, accent: Int) {
        canvas.save()
        canvas.rotate(sin(t * 3f) * 28f)
        s.color = accent; s.strokeWidth = r * 0.18f
        canvas.drawCircle(0f, 0f, r * 0.68f, s)
        canvas.drawLine(-r * 0.64f, 0f, r * 0.64f, 0f, s)
        canvas.drawLine(0f, 0f, 0f, r * 0.64f, s)
        p.color = Color.WHITE
        canvas.drawCircle(0f, 0f, r * 0.18f, p)
        canvas.restore()
    }

    private fun drawGlobePlane(canvas: Canvas, r: Float, t: Float) {
        s.color = 0xFF38BDF8.toInt(); s.strokeWidth = r * 0.09f
        canvas.drawCircle(0f, 0f, r * 0.68f, s)
        canvas.drawOval(RectF(-r * 0.34f, -r * 0.68f, r * 0.34f, r * 0.68f), s)
        canvas.drawLine(-r * 0.66f, 0f, r * 0.66f, 0f, s)
        val a = t * 2.2f
        p.color = 0xFFFDE047.toInt()
        canvas.drawCircle((cos(a) * r * 0.72f).toFloat(), (sin(a) * r * 0.72f).toFloat(), r * 0.14f, p)
    }

    private fun drawEmoji(canvas: Canvas, r: Float, color: Int, mood: Int) {
        p.color = color
        canvas.drawCircle(0f, 0f, r * 0.80f, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawCircle(-r * 0.28f, -r * 0.18f, r * 0.10f, p)
        canvas.drawCircle(r * 0.28f, -r * 0.18f, r * 0.10f, p)
        s.color = 0xFF0F172A.toInt(); s.strokeWidth = r * 0.11f
        when (mood) {
            0 -> canvas.drawArc(RectF(-r * 0.42f, -r * 0.10f, r * 0.42f, r * 0.50f), 15f, 150f, false, s)
            1 -> canvas.drawArc(RectF(-r * 0.38f, r * 0.18f, r * 0.38f, r * 0.72f), 200f, 140f, false, s)
            2 -> {
                canvas.drawLine(-r * 0.42f, -r * 0.38f, -r * 0.12f, -r * 0.26f, s)
                canvas.drawLine(r * 0.42f, -r * 0.38f, r * 0.12f, -r * 0.26f, s)
                canvas.drawArc(RectF(-r * 0.34f, r * 0.18f, r * 0.34f, r * 0.64f), 200f, 140f, false, s)
            }
            else -> canvas.drawLine(-r * 0.28f, r * 0.26f, r * 0.28f, r * 0.16f, s)
        }
    }

    private fun drawHandshake(canvas: Canvas, r: Float, t: Float) {
        val bob = sin(t * 5f) * r * 0.05f
        canvas.save()
        canvas.translate(0f, bob)
        p.color = 0xFFFDE68A.toInt()
        canvas.drawRoundRect(RectF(-r * 0.78f, -r * 0.20f, r * 0.24f, r * 0.32f), r * 0.20f, r * 0.20f, p)
        p.color = 0xFFFDBA74.toInt()
        canvas.drawRoundRect(RectF(-r * 0.24f, -r * 0.26f, r * 0.78f, r * 0.26f), r * 0.20f, r * 0.20f, p)
        s.color = 0xFF0F172A.toInt(); s.strokeWidth = r * 0.06f
        canvas.drawLine(-r * 0.08f, -r * 0.18f, r * 0.18f, r * 0.22f, s)
        canvas.restore()
    }

    private fun drawRunner(canvas: Canvas, r: Float, t: Float, accent: Int) {
        val sw = sin(t * 9f) * r * 0.26f
        p.color = accent
        canvas.drawCircle(r * 0.22f, -r * 0.54f, r * 0.20f, p)
        s.color = accent; s.strokeWidth = r * 0.16f
        canvas.drawLine(r * 0.10f, -r * 0.32f, -r * 0.10f, r * 0.16f, s)
        canvas.drawLine(-r * 0.10f, r * 0.16f, -r * 0.44f - sw * 0.5f, r * 0.68f, s)
        canvas.drawLine(-r * 0.10f, r * 0.16f, r * 0.38f + sw * 0.5f, r * 0.66f, s)
        canvas.drawLine(r * 0.06f, -r * 0.16f, r * 0.48f - sw * 0.4f, r * 0.08f, s)
    }

    private fun drawPrayHands(canvas: Canvas, r: Float, t: Float) {
        val sc = 1f + 0.05f * sin(t * 5f)
        canvas.save()
        canvas.scale(sc, sc)
        p.color = 0xFFFDE68A.toInt()
        path.reset()
        path.moveTo(-r * 0.04f, -r * 0.68f); path.lineTo(-r * 0.48f, r * 0.56f); path.lineTo(-r * 0.04f, r * 0.56f); path.close()
        canvas.drawPath(path, p)
        path.reset()
        path.moveTo(r * 0.04f, -r * 0.68f); path.lineTo(r * 0.48f, r * 0.56f); path.lineTo(r * 0.04f, r * 0.56f); path.close()
        canvas.drawPath(path, p)
        canvas.restore()
    }

    // ==================== ELECTION HELPERS ====================

    private fun drawBallotBox(canvas: Canvas, r: Float, t: Float) {
        val drop = sin(t * 4f) * r * 0.10f
        // Ballot paper dropping in
        p.color = Color.WHITE
        canvas.drawRoundRect(RectF(-r * 0.28f, -r * 0.84f + drop, r * 0.28f, -r * 0.14f + drop), r * 0.06f, r * 0.06f, p)
        p.color = 0xFF16A34A.toInt()
        canvas.drawCircle(0f, -r * 0.50f + drop, r * 0.10f, p)
        // Box
        p.color = 0xFF10B981.toInt()
        rect.set(-r * 0.78f, -r * 0.18f, r * 0.78f, r * 0.74f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        p.color = 0xFF064E3B.toInt()
        canvas.drawRoundRect(RectF(-r * 0.46f, -r * 0.08f, r * 0.46f, r * 0.08f), r * 0.05f, r * 0.05f, p)
        p.color = Color.WHITE
        p.textAlign = Paint.Align.CENTER
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textSize = r * 0.34f
        canvas.drawText("VOTE", 0f, r * 0.48f, p)
    }

    private fun drawBallotPaper(canvas: Canvas, r: Float, t: Float) {
        p.color = Color.WHITE
        rect.set(-r * 0.62f, -r * 0.78f, r * 0.62f, r * 0.78f)
        canvas.drawRoundRect(rect, r * 0.12f, r * 0.12f, p)
        drawCheck(canvas, r * 0.42f, 0xFF059669.toInt())
        s.color = 0xFF94A3B8.toInt(); s.strokeWidth = r * 0.08f
        canvas.drawLine(-r * 0.38f, r * 0.48f, r * 0.38f, r * 0.48f, s)
    }

    private fun drawPollingCenter(canvas: Canvas, r: Float) {
        p.color = 0xFFFDE047.toInt()
        canvas.drawRect(-r * 0.74f, -r * 0.60f, r * 0.74f, -r * 0.34f, p)
        p.color = Color.WHITE
        canvas.drawRect(-r * 0.64f, -r * 0.34f, r * 0.64f, r * 0.66f, p)
        p.color = 0xFF047857.toInt()
        canvas.drawRect(-r * 0.24f, r * 0.12f, r * 0.24f, r * 0.66f, p)
        p.color = 0xFFEF4444.toInt()
        canvas.drawCircle(0f, -r * 0.10f, r * 0.14f, p)
    }

    private fun drawInkedFinger(canvas: Canvas, r: Float, t: Float) {
        val sc = 1f + 0.04f * sin(t * 5f)
        canvas.save()
        canvas.scale(sc, sc)
        p.color = 0xFFFDE68A.toInt()
        rect.set(-r * 0.24f, -r * 0.74f, r * 0.24f, r * 0.68f)
        canvas.drawRoundRect(rect, r * 0.24f, r * 0.24f, p)
        p.color = 0xFF4338CA.toInt()
        canvas.drawRect(-r * 0.24f, -r * 0.56f, r * 0.24f, -r * 0.22f, p)
        canvas.restore()
    }

    private fun drawEvmMachine(canvas: Canvas, r: Float, t: Float) {
        p.color = 0xFFE2E8F0.toInt()
        rect.set(-r * 0.64f, -r * 0.78f, r * 0.64f, r * 0.78f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        for (i in 0..2) {
            val yy = -r * 0.44f + i * r * 0.42f
            p.color = if ((t * 3f).toInt() % 3 == i) 0xFF22C55E.toInt() else 0xFF64748B.toInt()
            canvas.drawCircle(r * 0.34f, yy, r * 0.12f, p)
            p.color = 0xFF1D4ED8.toInt()
            canvas.drawRect(-r * 0.44f, yy - r * 0.08f, r * 0.12f, yy + r * 0.08f, p)
        }
    }

    private fun drawSimpleBoatSymbol(canvas: Canvas, r: Float, t: Float) {
        val rock = sin(t * 4f) * 6f
        canvas.save()
        canvas.rotate(rock)
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-r * 0.86f, -r * 0.04f)
        path.lineTo(r * 0.86f, -r * 0.04f)
        path.lineTo(r * 0.54f, r * 0.46f)
        path.lineTo(-r * 0.54f, r * 0.46f)
        path.close()
        canvas.drawPath(path, p)
        p.color = 0xFFFDE047.toInt()
        canvas.drawRect(-r * 0.30f, -r * 0.38f, r * 0.30f, -r * 0.04f, p)
        canvas.restore()
    }

    private fun drawPaddySheaf(canvas: Canvas, r: Float, t: Float) {
        val sway = sin(t * 3.5f) * 5f
        canvas.save()
        canvas.rotate(sway)
        s.color = 0xFFFDE047.toInt(); s.strokeWidth = r * 0.10f
        for (i in -2..2) {
            path.reset()
            path.moveTo(0f, r * 0.68f)
            path.quadTo(i * r * 0.18f, 0f, i * r * 0.28f, -r * 0.68f + kotlin.math.abs(i) * r * 0.10f)
            canvas.drawPath(path, s)
        }
        p.color = 0xFF16A34A.toInt()
        canvas.drawRoundRect(RectF(-r * 0.22f, r * 0.16f, r * 0.22f, r * 0.34f), r * 0.08f, r * 0.08f, p)
        canvas.restore()
    }

    private fun drawPlough(canvas: Canvas, r: Float) {
        s.color = 0xFFFEF08A.toInt(); s.strokeWidth = r * 0.16f
        canvas.drawLine(-r * 0.72f, -r * 0.26f, r * 0.58f, r * 0.24f, s)
        canvas.drawLine(-r * 0.10f, -r * 0.64f, -r * 0.44f, r * 0.56f, s)
        canvas.drawLine(-r * 0.44f, r * 0.56f, r * 0.34f, r * 0.56f, s)
    }

    private fun drawBalanceScale(canvas: Canvas, r: Float, t: Float) {
        val tilt = sin(t * 3.5f) * 8f
        s.color = 0xFFFDE047.toInt(); s.strokeWidth = r * 0.10f
        canvas.drawLine(0f, -r * 0.66f, 0f, r * 0.66f, s)
        canvas.drawLine(-r * 0.40f, r * 0.66f, r * 0.40f, r * 0.66f, s)
        canvas.save()
        canvas.translate(0f, -r * 0.44f)
        canvas.rotate(tilt)
        canvas.drawLine(-r * 0.68f, 0f, r * 0.68f, 0f, s)
        canvas.drawLine(-r * 0.64f, 0f, -r * 0.64f, r * 0.44f, s)
        canvas.drawLine(r * 0.64f, 0f, r * 0.64f, r * 0.44f, s)
        p.color = Color.WHITE
        canvas.drawArc(RectF(-r * 0.84f, r * 0.34f, -r * 0.44f, r * 0.58f), 0f, 180f, true, p)
        canvas.drawArc(RectF(r * 0.44f, r * 0.34f, r * 0.84f, r * 0.58f), 0f, 180f, true, p)
        canvas.restore()
    }

    private fun drawHandFan(canvas: Canvas, r: Float, t: Float) {
        val sway = sin(t * 5f) * 10f
        canvas.save()
        canvas.rotate(sway)
        p.color = 0xFF7DD3FC.toInt()
        canvas.drawArc(RectF(-r * 0.72f, -r * 0.78f, r * 0.72f, r * 0.52f), 195f, 150f, true, p)
        s.color = 0xFFFDE047.toInt(); s.strokeWidth = r * 0.14f
        canvas.drawLine(0f, -r * 0.10f, 0f, r * 0.78f, s)
        canvas.restore()
    }

    private fun drawMegaphone(canvas: Canvas, r: Float, t: Float) {
        val shake = sin(t * 10f) * 6f
        canvas.save()
        canvas.rotate(shake)
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-r * 0.68f, -r * 0.18f)
        path.lineTo(r * 0.48f, -r * 0.62f)
        path.lineTo(r * 0.48f, r * 0.46f)
        path.lineTo(-r * 0.68f, r * 0.08f)
        path.close()
        canvas.drawPath(path, p)
        p.color = 0xFFFDE047.toInt()
        canvas.drawRect(-r * 0.42f, r * 0.06f, -r * 0.22f, r * 0.62f, p)
        canvas.restore()
        s.color = 0xFFFDE047.toInt(); s.strokeWidth = r * 0.09f
        canvas.drawLine(r * 0.64f, -r * 0.34f, r * 0.84f, -r * 0.46f, s)
        canvas.drawLine(r * 0.66f, 0f, r * 0.88f, 0f, s)
        canvas.drawLine(r * 0.64f, r * 0.34f, r * 0.84f, r * 0.46f, s)
    }

    private fun drawFlagRally(canvas: Canvas, r: Float, t: Float) {
        val wave = sin(t * 6f) * r * 0.08f
        s.color = Color.WHITE; s.strokeWidth = r * 0.12f
        canvas.drawLine(-r * 0.56f, -r * 0.78f, -r * 0.56f, r * 0.78f, s)
        p.color = 0xFF006A4E.toInt()
        path.reset()
        path.moveTo(-r * 0.50f, -r * 0.70f)
        path.lineTo(r * 0.72f, -r * 0.56f + wave)
        path.lineTo(r * 0.72f, r * 0.08f + wave)
        path.lineTo(-r * 0.50f, -r * 0.04f)
        path.close()
        canvas.drawPath(path, p)
        p.color = 0xFFF42A41.toInt()
        canvas.drawCircle(r * 0.06f, -r * 0.32f + wave * 0.5f, r * 0.20f, p)
    }

    private fun drawPoster(canvas: Canvas, r: Float) {
        p.color = Color.WHITE
        rect.set(-r * 0.66f, -r * 0.78f, r * 0.66f, r * 0.78f)
        canvas.drawRoundRect(rect, r * 0.10f, r * 0.10f, p)
        p.color = 0xFF7C3AED.toInt()
        canvas.drawRect(-r * 0.48f, -r * 0.58f, r * 0.48f, 0f, p)
        s.color = 0xFF475569.toInt(); s.strokeWidth = r * 0.10f
        canvas.drawLine(-r * 0.46f, r * 0.24f, r * 0.46f, r * 0.24f, s)
        canvas.drawLine(-r * 0.46f, r * 0.48f, r * 0.22f, r * 0.48f, s)
    }

    private fun drawBarResult(canvas: Canvas, r: Float, t: Float) {
        val h1 = r * (0.65f + 0.15f * sin(t * 4f))
        val h2 = r * (1.10f + 0.15f * sin(t * 4f + 1f))
        val h3 = r * (0.85f + 0.15f * sin(t * 4f + 2f))
        p.color = 0xFF38BDF8.toInt()
        canvas.drawRoundRect(RectF(-r * 0.66f, r * 0.68f - h1, -r * 0.28f, r * 0.68f), r * 0.08f, r * 0.08f, p)
        p.color = 0xFF4ADE80.toInt()
        canvas.drawRoundRect(RectF(-r * 0.19f, r * 0.68f - h2, r * 0.19f, r * 0.68f), r * 0.08f, r * 0.08f, p)
        p.color = 0xFFFDE047.toInt()
        canvas.drawRoundRect(RectF(r * 0.28f, r * 0.68f - h3, r * 0.66f, r * 0.68f), r * 0.08f, r * 0.08f, p)
    }

    private fun drawParliament(canvas: Canvas, r: Float) {
        p.color = Color.WHITE
        canvas.drawArc(RectF(-r * 0.56f, -r * 0.72f, r * 0.56f, r * 0.16f), 180f, 180f, true, p)
        canvas.drawRect(-r * 0.78f, -r * 0.24f, r * 0.78f, r * 0.62f, p)
        p.color = 0xFF006A4E.toInt()
        canvas.drawCircle(0f, r * 0.18f, r * 0.20f, p)
        p.color = 0xFFFDE047.toInt()
        canvas.drawRect(-r * 0.86f, r * 0.60f, r * 0.86f, r * 0.76f, p)
    }

    private fun drawVictoryV(canvas: Canvas, r: Float, t: Float) {
        val sc = 1f + 0.06f * sin(t * 6f)
        canvas.save()
        canvas.scale(sc, sc)
        s.color = 0xFFFDE047.toInt(); s.strokeWidth = r * 0.24f
        canvas.drawLine(-r * 0.50f, -r * 0.54f, 0f, r * 0.58f, s)
        canvas.drawLine(r * 0.50f, -r * 0.54f, 0f, r * 0.58f, s)
        canvas.restore()
    }

    private fun drawFlower(canvas: Canvas, r: Float, color: Int) {
        p.color = color
        for (i in 0 until 6) {
            val a = i * (PI / 3.0)
            canvas.drawCircle((cos(a) * r * 0.36f).toFloat(), (sin(a) * r * 0.36f).toFloat(), r * 0.30f, p)
        }
        p.color = 0xFFFDE047.toInt()
        canvas.drawCircle(0f, 0f, r * 0.22f, p)
    }

    private fun drawCandle(canvas: Canvas, r: Float, t: Float) {
        val f = sin(t * 14f) * r * 0.04f
        p.color = 0xFFFDE047.toInt()
        canvas.drawOval(RectF(-r * 0.20f + f, -r * 0.82f, r * 0.20f + f, -r * 0.24f), p)
        p.color = Color.WHITE
        canvas.drawRoundRect(RectF(-r * 0.24f, -r * 0.24f, r * 0.24f, r * 0.72f), r * 0.10f, r * 0.10f, p)
    }

    private fun drawStar(canvas: Canvas, r: Float, color: Int, t: Float) {
        val rot = sin(t * 3f) * 10f
        canvas.save()
        canvas.rotate(rot)
        p.color = color
        path.reset()
        for (i in 0 until 10) {
            val a = (-90 + i * 36) * PI / 180.0
            val rad = if (i % 2 == 0) r * 0.84f else r * 0.38f
            val px = (cos(a) * rad).toFloat()
            val py = (sin(a) * rad).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        canvas.drawPath(path, p)
        canvas.restore()
    }

    private fun drawUmbrella(canvas: Canvas, r: Float) {
        p.color = 0xFF38BDF8.toInt()
        canvas.drawArc(RectF(-r * 0.84f, -r * 0.66f, r * 0.84f, r * 0.42f), 180f, 180f, true, p)
        s.color = Color.WHITE; s.strokeWidth = r * 0.11f
        canvas.drawLine(0f, -r * 0.12f, 0f, r * 0.64f, s)
        canvas.drawArc(RectF(-r * 0.28f, r * 0.48f, 0f, r * 0.76f), 0f, 180f, false, s)
    }

    private fun drawApple(canvas: Canvas, r: Float) {
        p.color = 0xFFEF4444.toInt()
        canvas.drawCircle(-r * 0.20f, r * 0.10f, r * 0.46f, p)
        canvas.drawCircle(r * 0.20f, r * 0.10f, r * 0.46f, p)
        s.color = 0xFF78350F.toInt(); s.strokeWidth = r * 0.11f
        canvas.drawLine(0f, -r * 0.32f, r * 0.10f, -r * 0.72f, s)
        p.color = 0xFF22C55E.toInt()
        canvas.drawOval(RectF(r * 0.06f, -r * 0.72f, r * 0.50f, -r * 0.40f), p)
    }

    // ==================== DAILY LIFE & EDITORIAL HELPERS ====================

    private fun drawCheck(canvas: Canvas, r: Float, color: Int) {
        p.color = color
        canvas.drawCircle(0f, 0f, r * 0.82f, p)
        s.color = Color.WHITE; s.strokeWidth = r * 0.20f
        path.reset()
        path.moveTo(-r * 0.38f, r * 0.04f); path.lineTo(-r * 0.08f, r * 0.34f); path.lineTo(r * 0.42f, -r * 0.28f)
        canvas.drawPath(path, s)
    }

    private fun drawCross(canvas: Canvas, r: Float, color: Int) {
        p.color = color
        canvas.drawCircle(0f, 0f, r * 0.82f, p)
        s.color = Color.WHITE; s.strokeWidth = r * 0.20f
        canvas.drawLine(-r * 0.34f, -r * 0.34f, r * 0.34f, r * 0.34f, s)
        canvas.drawLine(r * 0.34f, -r * 0.34f, -r * 0.34f, r * 0.34f, s)
    }

    private fun drawWarning(canvas: Canvas, r: Float, t: Float) {
        val sc = 1f + 0.05f * sin(t * 10f)
        canvas.save()
        canvas.scale(sc, sc)
        p.color = 0xFFFACC15.toInt()
        path.reset()
        path.moveTo(0f, -r * 0.82f); path.lineTo(r * 0.86f, r * 0.68f); path.lineTo(-r * 0.86f, r * 0.68f); path.close()
        canvas.drawPath(path, p)
        p.color = 0xFF0F172A.toInt()
        canvas.drawRoundRect(RectF(-r * 0.09f, -r * 0.32f, r * 0.09f, r * 0.26f), r * 0.06f, r * 0.06f, p)
        canvas.drawCircle(0f, r * 0.48f, r * 0.10f, p)
        canvas.restore()
    }

    private fun drawCircleMark(canvas: Canvas, r: Float, color: Int, ch: String) {
        p.color = color
        canvas.drawCircle(0f, 0f, r * 0.82f, p)
        p.color = Color.WHITE
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = r * 1.10f
        canvas.drawText(ch, 0f, p.textSize * 0.34f, p)
    }

    private fun drawBulb(canvas: Canvas, r: Float, t: Float) {
        val glow = 0.7f + 0.3f * sin(t * 6f)
        p.color = Color.argb((glow * 255).toInt(), 253, 224, 71)
        canvas.drawCircle(0f, -r * 0.16f, r * 0.56f, p)
        p.color = 0xFF94A3B8.toInt()
        canvas.drawRoundRect(RectF(-r * 0.28f, r * 0.34f, r * 0.28f, r * 0.72f), r * 0.10f, r * 0.10f, p)
    }

    private fun drawClock(canvas: Canvas, r: Float, t: Float) {
        p.color = Color.WHITE
        canvas.drawCircle(0f, 0f, r * 0.80f, p)
        s.color = 0xFF0F172A.toInt(); s.strokeWidth = r * 0.11f
        canvas.drawCircle(0f, 0f, r * 0.72f, s)
        val a = t * 1.8f
        canvas.drawLine(0f, 0f, (sin(a) * r * 0.44f), (-cos(a) * r * 0.44f), s)
        canvas.drawLine(0f, 0f, r * 0.34f, 0f, s)
    }

    private fun drawCalendar(canvas: Canvas, r: Float) {
        p.color = Color.WHITE
        rect.set(-r * 0.78f, -r * 0.62f, r * 0.78f, r * 0.72f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        p.color = 0xFFEF4444.toInt()
        rect.set(-r * 0.78f, -r * 0.62f, r * 0.78f, -r * 0.18f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        p.color = 0xFF0F172A.toInt()
        p.textAlign = Paint.Align.CENTER
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textSize = r * 0.54f
        canvas.drawText("31", 0f, r * 0.44f, p)
    }

    private fun drawHome(canvas: Canvas, r: Float) {
        p.color = 0xFFFDE047.toInt()
        path.reset()
        path.moveTo(0f, -r * 0.78f); path.lineTo(r * 0.86f, -r * 0.08f); path.lineTo(-r * 0.86f, -r * 0.08f); path.close()
        canvas.drawPath(path, p)
        p.color = Color.WHITE
        canvas.drawRect(-r * 0.60f, -r * 0.08f, r * 0.60f, r * 0.72f, p)
        p.color = 0xFF0F766E.toInt()
        canvas.drawRect(-r * 0.20f, r * 0.20f, r * 0.20f, r * 0.72f, p)
    }

    private fun drawShop(canvas: Canvas, r: Float) {
        p.color = Color.WHITE
        canvas.drawRect(-r * 0.72f, -r * 0.16f, r * 0.72f, r * 0.70f, p)
        p.color = 0xFFEF4444.toInt()
        rect.set(-r * 0.84f, -r * 0.62f, r * 0.84f, -r * 0.12f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        p.color = 0xFF38BDF8.toInt()
        canvas.drawRect(-r * 0.42f, r * 0.12f, r * 0.42f, r * 0.54f, p)
    }

    private fun drawFoodBowl(canvas: Canvas, r: Float, t: Float) {
        val steam = sin(t * 5f) * r * 0.06f
        s.color = Color.WHITE; s.strokeWidth = r * 0.09f
        canvas.drawLine(-r * 0.28f, -r * 0.26f + steam, -r * 0.28f, -r * 0.62f + steam, s)
        canvas.drawLine(0f, -r * 0.26f - steam, 0f, -r * 0.68f - steam, s)
        canvas.drawLine(r * 0.28f, -r * 0.26f + steam, r * 0.28f, -r * 0.62f + steam, s)
        p.color = 0xFFFDE047.toInt()
        canvas.drawArc(RectF(-r * 0.76f, -r * 0.26f, r * 0.76f, r * 0.68f), 0f, 180f, true, p)
    }

    private fun drawWaterDrop(canvas: Canvas, r: Float, t: Float) {
        val bob = sin(t * 4.5f) * r * 0.05f
        canvas.save()
        canvas.translate(0f, bob)
        p.color = 0xFF38BDF8.toInt()
        path.reset()
        path.moveTo(0f, -r * 0.80f)
        path.cubicTo(r * 0.68f, r * 0.02f, r * 0.62f, r * 0.78f, 0f, r * 0.78f)
        path.cubicTo(-r * 0.62f, r * 0.78f, -r * 0.68f, r * 0.02f, 0f, -r * 0.80f)
        canvas.drawPath(path, p)
        canvas.restore()
    }

    private fun drawFlame(canvas: Canvas, r: Float, t: Float) {
        val sc = 0.94f + 0.08f * sin(t * 11f)
        canvas.save()
        canvas.scale(sc, sc)
        p.color = 0xFFEF4444.toInt()
        path.reset()
        path.moveTo(0f, -r * 0.82f)
        path.cubicTo(r * 0.72f, -r * 0.04f, r * 0.64f, r * 0.76f, 0f, r * 0.76f)
        path.cubicTo(-r * 0.64f, r * 0.76f, -r * 0.72f, -r * 0.04f, 0f, -r * 0.82f)
        canvas.drawPath(path, p)
        p.color = 0xFFFDE047.toInt()
        canvas.drawCircle(0f, r * 0.30f, r * 0.30f, p)
        canvas.restore()
    }

    private fun drawHospitalCross(canvas: Canvas, r: Float) {
        p.color = Color.WHITE
        canvas.drawCircle(0f, 0f, r * 0.82f, p)
        p.color = 0xFFDC2626.toInt()
        canvas.drawRoundRect(RectF(-r * 0.18f, -r * 0.54f, r * 0.18f, r * 0.54f), r * 0.08f, r * 0.08f, p)
        canvas.drawRoundRect(RectF(-r * 0.54f, -r * 0.18f, r * 0.54f, r * 0.18f), r * 0.08f, r * 0.08f, p)
    }

    private fun drawBook(canvas: Canvas, r: Float, cover: Int, trim: Int) {
        p.color = cover
        rect.set(-r * 0.68f, -r * 0.76f, r * 0.68f, r * 0.76f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        p.color = trim
        canvas.drawRect(-r * 0.42f, -r * 0.48f, r * 0.42f, -r * 0.24f, p)
        s.color = Color.WHITE; s.strokeWidth = r * 0.08f
        canvas.drawLine(-r * 0.50f, -r * 0.76f, -r * 0.50f, r * 0.76f, s)
    }

    private fun drawIdCard(canvas: Canvas, r: Float, color: Int, tag: String) {
        p.color = Color.WHITE
        rect.set(-r * 0.88f, -r * 0.58f, r * 0.88f, r * 0.58f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        p.color = color
        rect.set(-r * 0.88f, -r * 0.58f, r * 0.88f, -r * 0.22f)
        canvas.drawRoundRect(rect, r * 0.16f, r * 0.16f, p)
        p.color = 0xFF94A3B8.toInt()
        canvas.drawRoundRect(RectF(-r * 0.72f, -r * 0.10f, -r * 0.28f, r * 0.40f), r * 0.08f, r * 0.08f, p)
        p.color = color
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        p.textSize = r * 0.36f
        canvas.drawText(tag, r * 0.28f, r * 0.22f, p)
    }

    private fun drawPassport(canvas: Canvas, r: Float) {
        p.color = 0xFF00553E.toInt()
        rect.set(-r * 0.62f, -r * 0.78f, r * 0.62f, r * 0.78f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        s.color = 0xFFFACC15.toInt(); s.strokeWidth = r * 0.08f
        canvas.drawCircle(0f, -r * 0.06f, r * 0.30f, s)
        canvas.drawLine(-r * 0.36f, r * 0.44f, r * 0.36f, r * 0.44f, s)
    }

    private fun drawDocument(canvas: Canvas, r: Float) {
        p.color = Color.WHITE
        rect.set(-r * 0.64f, -r * 0.78f, r * 0.64f, r * 0.78f)
        canvas.drawRoundRect(rect, r * 0.14f, r * 0.14f, p)
        s.color = 0xFF0F766E.toInt(); s.strokeWidth = r * 0.10f
        canvas.drawLine(-r * 0.40f, -r * 0.38f, r * 0.40f, -r * 0.38f, s)
        canvas.drawLine(-r * 0.40f, -r * 0.06f, r * 0.40f, -r * 0.06f, s)
        canvas.drawLine(-r * 0.40f, r * 0.26f, r * 0.12f, r * 0.26f, s)
        p.color = 0xFFEF4444.toInt()
        canvas.drawCircle(r * 0.34f, r * 0.42f, r * 0.18f, p)
    }

    private fun drawSimCard(canvas: Canvas, r: Float, accent: Int) {
        p.color = Color.WHITE
        path.reset()
        path.moveTo(-r * 0.56f, -r * 0.74f)
        path.lineTo(r * 0.24f, -r * 0.74f)
        path.lineTo(r * 0.56f, -r * 0.42f)
        path.lineTo(r * 0.56f, r * 0.74f)
        path.lineTo(-r * 0.56f, r * 0.74f)
        path.close()
        canvas.drawPath(path, p)
        p.color = 0xFFFACC15.toInt()
        canvas.drawRoundRect(RectF(-r * 0.32f, -r * 0.12f, r * 0.32f, r * 0.48f), r * 0.08f, r * 0.08f, p)
        s.color = accent; s.strokeWidth = r * 0.06f
        canvas.drawLine(0f, -r * 0.12f, 0f, r * 0.48f, s)
    }

    private fun drawBolt(canvas: Canvas, r: Float, t: Float) {
        val sc = 0.94f + 0.08f * sin(t * 10f)
        canvas.save()
        canvas.scale(sc, sc)
        p.color = 0xFFFDE047.toInt()
        path.reset()
        path.moveTo(r * 0.14f, -r * 0.84f)
        path.lineTo(-r * 0.46f, r * 0.06f)
        path.lineTo(r * 0.04f, r * 0.06f)
        path.lineTo(-r * 0.16f, r * 0.84f)
        path.lineTo(r * 0.48f, -r * 0.12f)
        path.lineTo(-r * 0.02f, -r * 0.12f)
        path.close()
        canvas.drawPath(path, p)
        canvas.restore()
    }

    private fun drawRainCloud(canvas: Canvas, r: Float, t: Float) {
        p.color = 0xFFE2E8F0.toInt()
        canvas.drawCircle(-r * 0.34f, -r * 0.08f, r * 0.34f, p)
        canvas.drawCircle(0f, -r * 0.30f, r * 0.40f, p)
        canvas.drawCircle(r * 0.34f, -r * 0.08f, r * 0.32f, p)
        canvas.drawRect(-r * 0.34f, -r * 0.08f, r * 0.34f, r * 0.24f, p)
        val dy = ((t * 1.4f) % 1f) * r * 0.28f
        s.color = 0xFF38BDF8.toInt(); s.strokeWidth = r * 0.10f
        canvas.drawLine(-r * 0.30f, r * 0.36f + dy, -r * 0.38f, r * 0.56f + dy, s)
        canvas.drawLine(0f, r * 0.42f + dy, -r * 0.08f, r * 0.62f + dy, s)
        canvas.drawLine(r * 0.30f, r * 0.36f + dy, r * 0.22f, r * 0.56f + dy, s)
    }

    private fun drawMosque(canvas: Canvas, r: Float) {
        p.color = 0xFFFDE047.toInt()
        canvas.drawCircle(0f, -r * 0.68f, r * 0.12f, p)
        p.color = Color.WHITE
        canvas.drawArc(RectF(-r * 0.56f, -r * 0.56f, r * 0.56f, r * 0.22f), 180f, 180f, true, p)
        canvas.drawRect(-r * 0.64f, -r * 0.12f, r * 0.64f, r * 0.68f, p)
        canvas.drawRect(-r * 0.84f, -r * 0.42f, -r * 0.66f, r * 0.68f, p)
        canvas.drawRect(r * 0.66f, -r * 0.42f, r * 0.84f, r * 0.68f, p)
        p.color = 0xFF047857.toInt()
        canvas.drawArc(RectF(-r * 0.22f, r * 0.20f, r * 0.22f, r * 0.90f), 180f, 180f, true, p)
    }

    private fun drawTrophy(canvas: Canvas, r: Float, t: Float) {
        val sc = 1f + 0.05f * sin(t * 5f)
        canvas.save()
        canvas.scale(sc, sc)
        p.color = 0xFFFACC15.toInt()
        canvas.drawArc(RectF(-r * 0.58f, -r * 0.78f, r * 0.58f, r * 0.34f), 0f, 180f, true, p)
        canvas.drawRect(-r * 0.58f, -r * 0.68f, r * 0.58f, -r * 0.20f, p)
        canvas.drawRect(-r * 0.14f, r * 0.28f, r * 0.14f, r * 0.58f, p)
        canvas.drawRoundRect(RectF(-r * 0.42f, r * 0.56f, r * 0.42f, r * 0.76f), r * 0.08f, r * 0.08f, p)
        canvas.restore()
    }
}
