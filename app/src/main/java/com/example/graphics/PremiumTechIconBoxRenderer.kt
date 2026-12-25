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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import com.example.graphics.brta.portal.BrtaPortalScreens
import com.example.graphics.brta.exams.BrtaExamScenes
import com.example.graphics.brta.signs_mandatory.MandatorySignsRenderer
import com.example.graphics.brta.signs_warning.WarningSignsRenderer
import com.example.graphics.brta.signs_info_laws.InfoAndLawsRenderer
import com.example.graphics.politics.politics_characters.PoliticsCharactersRenderer
import com.example.graphics.politics.politics_corrupt_chars.CorruptCharactersRenderer
import com.example.graphics.politics.leader_ethics.LeaderEthicsRenderer
import com.example.graphics.politics.bd_party_symbols.BdPartySymbolsRenderer
import com.example.graphics.politics.public_rally.PublicRallyRenderer
import com.example.graphics.politics.public_interaction.PublicInteractionRenderer
import com.example.graphics.politics.social_development.SocialDevelopmentRenderer
import com.example.graphics.politics.july_revolution.JulyRevolutionRenderer
import com.example.graphics.politics.political_clashes.PoliticalClashesRenderer
import com.example.graphics.politics.legal_cases.LegalCasesRenderer
import com.example.graphics.politics.political_reality_split.PoliticalRealitySplitRenderer
import com.example.graphics.cyber_mfs.bd_mfs_logos.BdMfsLogosRenderer
import com.example.graphics.cyber_mfs.banking_hacking_shutdown.BankingHackingShutdownRenderer
import com.example.graphics.cyber_mfs.phone_call_acting.PhoneCallActingRenderer
import com.example.graphics.cyber_mfs.mobile_expressions.MobileExpressionsRenderer
import com.example.graphics.career2027.skills_career.SkillsCareer2027Renderer
import com.example.graphics.career2027.tools_marketplaces.ToolsMarketplacesRenderer
import com.example.graphics.career2027.success_stories.SuccessStoriesRenderer
import com.example.graphics.career2027.failure_laziness.FailureLazinessRenderer
import com.example.graphics.career2027.problems_solutions.ProblemsSolutionsRenderer

/**
 * Renders any of the 123 Premium Tech Icons inside a luxurious 3D glassmorphic
 * animated box (neon aura, metallic rim, sweeping sheen, corner brackets, micro-badge,
 * and live audio-synced motion physics).
 */
object PremiumTechIconBoxRenderer {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val rect = RectF()
    private val clipPath = Path()

    fun drawBoxedIcon(
        canvas: Canvas,
        spec: TechIconSpec,
        cx: Float,
        cy: Float,
        boxSize: Float,
        t: Float,
        beat: Float,
        showBadgePill: Boolean = true,
        phaseOffset: Float = 0f
    ) {
        drawMatchedBoxedIcon(
            canvas = canvas,
            icon = MatchedIcon.Tech(spec),
            cx = cx,
            cy = cy,
            boxSize = boxSize,
            t = t,
            beat = beat,
            showBadgePill = showBadgePill,
            phaseOffset = phaseOffset
        )
    }

    fun drawMatchedBoxedIcon(
        canvas: Canvas,
        icon: MatchedIcon,
        cx: Float,
        cy: Float,
        boxSize: Float,
        t: Float,
        beat: Float,
        showBadgePill: Boolean = true,
        phaseOffset: Float = 0f,
        badgeTypeface: Typeface? = null
    ) {
        val tt = t + phaseOffset
        val half = boxSize * 0.5f
        val corner = boxSize * 0.24f

        // Compute dynamic motion transform per icon category/motion type
        var tx = 0f
        var ty = 0f
        var rot = 0f
        var sx = 1f
        var sy = 1f
        val beatPulse = beat * 0.055f

        when (icon.motion) {
            TechIconMotion.FLOAT_PULSE -> {
                ty = sin(tt * 3.4f) * boxSize * 0.045f
                val s = 0.96f + 0.045f * sin(tt * 4.2f) + beatPulse
                sx = s; sy = s
            }
            TechIconMotion.ROTATE_SCAN -> {
                rot = sin(tt * 2.8f) * 5.5f
                val s = 0.97f + beatPulse
                sx = s; sy = s
            }
            TechIconMotion.BOUNCE_POP -> {
                ty = -abs(sin(tt * 4.4f)) * boxSize * 0.055f
                val s = 0.95f + 0.06f * abs(sin(tt * 4.4f)) + beatPulse
                sx = s; sy = s
            }
            TechIconMotion.WAVE_BEAT -> {
                val s = 0.95f + 0.065f * abs(sin(tt * 5.5f)) + beatPulse * 1.2f
                sx = s; sy = s
                rot = sin(tt * 3.5f) * 4f
            }
            TechIconMotion.SHIELD_GLOW -> {
                val s = 0.97f + 0.04f * sin(tt * 3.6f) + beatPulse
                sx = s; sy = s
            }
            TechIconMotion.SPIN_GEAR -> {
                val s = 0.96f + 0.04f * cos(tt * 3.8f) + beatPulse
                sx = s; sy = s
            }
            TechIconMotion.FLIP_3D -> {
                sx = 0.84f + 0.16f * abs(cos(tt * 2.4f)) + beatPulse * 0.5f
                sy = 0.98f + beatPulse * 0.5f
                ty = sin(tt * 3f) * boxSize * 0.03f
            }
            TechIconMotion.ROCKET_GLIDE -> {
                tx = sin(tt * 3.6f) * boxSize * 0.035f
                ty = -abs(cos(tt * 3.6f)) * boxSize * 0.04f
                rot = sin(tt * 3.6f) * 5f
            }
            TechIconMotion.ALERT_SHAKE -> {
                rot = sin(tt * 14f) * (5f + beat * 4f)
                val s = 0.97f + 0.05f * abs(sin(tt * 7f))
                sx = s; sy = s
            }
        }

        canvas.save()
        canvas.translate(cx + tx, cy + ty)
        canvas.rotate(rot)
        canvas.scale(sx, sy)

        // 1. Pulsing ambient neon glow behind the box
        val auraR = half * (1.38f + 0.12f * sin(tt * 4f) + beat * 0.16f)
        paint.shader = RadialGradient(
            0f, 0f, auraR,
            intArrayOf(
                withAlpha(icon.glowHex, (95 + beat * 65).toInt().coerceAtMost(175)),
                Color.TRANSPARENT
            ),
            floatArrayOf(0.25f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(0f, 0f, auraR, paint)
        paint.shader = null

        // 2. Crisp 3D cast drop shadow
        paint.color = 0x77000000
        rect.set(-half + boxSize * 0.04f, -half + boxSize * 0.08f, half + boxSize * 0.04f, half + boxSize * 0.08f)
        canvas.drawRoundRect(rect, corner, corner, paint)

        // 3. Glassmorphic 3D Box Background Gradient
        paint.shader = LinearGradient(
            -half, -half, half, half,
            intArrayOf(icon.topHex, icon.bottomHex),
            null, Shader.TileMode.CLAMP
        )
        rect.set(-half, -half, half, half)
        canvas.drawRoundRect(rect, corner, corner, paint)
        paint.shader = null

        // 4. Frosted upper specular highlight
        paint.shader = LinearGradient(
            0f, -half, 0f, 0f,
            intArrayOf(0x55FFFFFF, Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        rect.set(-half * 0.90f, -half * 0.90f, half * 0.90f, 0f)
        canvas.drawRoundRect(rect, corner * 0.72f, corner * 0.72f, paint)
        paint.shader = null

        // 5. Sweeping diagonal shimmer ray clipped strictly inside box
        canvas.save()
        clipPath.reset()
        rect.set(-half, -half, half, half)
        clipPath.addRoundRect(rect, corner, corner, Path.Direction.CW)
        canvas.clipPath(clipPath)
        val cycle = (tt * 0.65f) % 1.8f
        if (cycle < 1.0f) {
            val sxPos = -boxSize + cycle * boxSize * 2.2f
            paint.shader = LinearGradient(
                sxPos - boxSize * 0.25f, -half,
                sxPos + boxSize * 0.25f, half,
                intArrayOf(Color.TRANSPARENT, 0x33FFFFFF, Color.TRANSPARENT),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawRect(-half, -half, half, half, paint)
            paint.shader = null
        }
        canvas.restore()

        // 6. Luminous outer rim border + glowing inner depth line
        strokePaint.color = withAlpha(icon.rimHex, 235)
        strokePaint.strokeWidth = (boxSize * 0.042f).coerceIn(2f, 5f)
        rect.set(-half, -half, half, half)
        canvas.drawRoundRect(rect, corner, corner, strokePaint)

        strokePaint.color = withAlpha(icon.glowHex, 150)
        strokePaint.strokeWidth = (boxSize * 0.018f).coerceIn(1f, 2.5f)
        val inPad = boxSize * 0.065f
        rect.set(-half + inPad, -half + inPad, half - inPad, half - inPad)
        canvas.drawRoundRect(rect, corner * 0.75f, corner * 0.75f, strokePaint)

        // 7. Handcrafted Animated Vector Glyph centered inside box
        val glyphShiftY = if (showBadgePill && boxSize >= 56f) -boxSize * 0.065f else 0f
        val glyphR = if (showBadgePill && boxSize >= 56f) boxSize * 0.31f else boxSize * 0.36f
        canvas.save()
        canvas.translate(0f, glyphShiftY)
        when (icon) {
            is MatchedIcon.Tech -> {
                val drawnA = PremiumTechIconGlyphsA.draw(canvas, icon.spec.id, glyphR, tt, beat, icon.glowHex)
                if (!drawnA) {
                    PremiumTechIconGlyphsB.draw(canvas, icon.spec.id, glyphR, tt, beat, icon.glowHex)
                }
            }
            is MatchedIcon.Universal -> {
                val drawnA = UniversalIconGlyphsA.draw(canvas, icon.spec.id, glyphR, tt, beat, icon.glowHex)
                if (!drawnA) {
                    val drawnB = UniversalIconGlyphsB.draw(canvas, icon.spec.id, glyphR, tt, beat, icon.glowHex)
                    if (!drawnB) {
                        UniversalIconGlyphsC.draw(canvas, icon.spec.id, glyphR, tt, beat, icon.glowHex)
                    }
                }
            }
            is MatchedIcon.Brta -> {
                val id = icon.spec.id
                val ok = BrtaPortalScreens.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    BrtaExamScenes.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    MandatorySignsRenderer.drawSign(canvas, id, glyphR) ||
                    WarningSignsRenderer.drawSign(canvas, id, glyphR) ||
                    InfoAndLawsRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex)
                if (!ok) {
                    BrtaPortalScreens.drawBrtaLogo(canvas, 0f, 0f, glyphR * 0.85f)
                }
            }
            is MatchedIcon.Politics -> {
                val id = icon.spec.id
                val ok = PoliticsCharactersRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    CorruptCharactersRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    LeaderEthicsRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    BdPartySymbolsRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    PublicRallyRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    PublicInteractionRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    SocialDevelopmentRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    JulyRevolutionRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    PoliticalClashesRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    LegalCasesRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    PoliticalRealitySplitRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex)
                if (!ok) {
                    LeaderEthicsRenderer.drawBoxedGlyph(canvas, com.example.graphics.politics.PoliticsAssetId.ETHIC_PATRIOTISM, glyphR, tt, icon.glowHex)
                }
            }
            is MatchedIcon.CyberMfs -> {
                val id = icon.spec.id
                val ok = BdMfsLogosRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    BankingHackingShutdownRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    PhoneCallActingRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    MobileExpressionsRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex)
                if (!ok) {
                    BdMfsLogosRenderer.drawBoxedGlyph(canvas, com.example.graphics.cyber_mfs.CyberMfsAssetId.MFS_BKASH_LOGO, glyphR, tt, icon.glowHex)
                }
            }
            is MatchedIcon.Career2027 -> {
                val id = icon.spec.id
                val ok = SkillsCareer2027Renderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    ToolsMarketplacesRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    SuccessStoriesRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    FailureLazinessRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex) ||
                    ProblemsSolutionsRenderer.drawBoxedGlyph(canvas, id, glyphR, tt, icon.glowHex)
                if (!ok) {
                    SkillsCareer2027Renderer.drawBoxedGlyph(canvas, com.example.graphics.career2027.Career2027AssetId.ROADMAP_GOAL_2027, glyphR, tt, icon.glowHex)
                }
            }
            is MatchedIcon.Cashflow -> {
                com.example.graphics.cashflow.CashflowAssetsRenderer.drawBoxedGlyph(canvas, icon.spec.id, glyphR, tt, icon.glowHex)
            }
        }
        canvas.restore()

        // 8. Optional crisp micro-badge label pill on bottom rim (supports Bengali & English!)
        if (showBadgePill && boxSize >= 56f && icon.badgeText.isNotBlank()) {
            val pillH = (boxSize * 0.21f).coerceIn(12f, 26f)
            val isAscii = icon.badgeText.all { it.code < 128 }
            paint.typeface = if (!isAscii && badgeTypeface != null) {
                badgeTypeface
            } else {
                Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            paint.isFakeBoldText = !isAscii
            paint.textSize = pillH * (if (isAscii) 0.62f else 0.64f)
            val tw = (paint.measureText(icon.badgeText) + pillH * 0.9f).coerceAtMost(boxSize * 0.88f)
            val pillTop = half - pillH * 0.62f
            rect.set(-tw * 0.5f, pillTop, tw * 0.5f, pillTop + pillH)
            paint.color = 0xFF0F172A.toInt()
            canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, paint)
            strokePaint.color = icon.glowHex
            strokePaint.strokeWidth = (boxSize * 0.022f).coerceIn(1.2f, 2.5f)
            canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, strokePaint)
            paint.color = Color.WHITE
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(
                icon.badgeText,
                0f,
                rect.centerY() + paint.textSize * 0.34f,
                paint
            )
            paint.isFakeBoldText = false
        }

        canvas.restore()
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}
