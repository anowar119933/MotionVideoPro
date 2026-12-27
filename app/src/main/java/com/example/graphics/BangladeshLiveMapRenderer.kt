package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import com.example.data.BangladeshGeoData
import com.example.data.BdDivisionEntry
import com.example.data.BdLocationLevel
import com.example.data.MotionSlide
import com.example.data.ResolvedBdLocation
import com.example.data.toBengaliDigits
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Live Animated Bangladesh Map Renderer ("আঁক টেনে টেনে" real-time line drawing!).
 * - Renders authentic Bangladesh silhouette + 8 color-coded division regions + major rivers
 * - Plots all 64 district markers cleanly
 * - When the audio-synced script mentions ANY division, district, upazila, or metro thana:
 *     1. Gently zooms & spotlights the matching division region with pulse glow
 *     2. Uses PathMeasure to LIVE-DRAW animated glowing lines step-by-step:
 *        (Dhaka Hub / Previous Stop -> Division -> District -> Thana/Metro Thana)
 *     3. Drops animated 3D pins with radar shockwaves at every stop
 *     4. Displays the Division Logo emblem & full Bengali breadcrumb banner!
 * - Renders identically in live Compose Preview AND offline 1080p/4K MP4 export!
 */
object BangladeshLiveMapRenderer {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val subPath = Path()
    private val rect = RectF()

    // Authentic simplified Bangladesh outer border polygon in normalized [0..1] space
    private val bdOutline = listOf(
        0.18f to 0.05f, 0.24f to 0.06f, 0.30f to 0.11f, 0.37f to 0.10f, 0.43f to 0.14f,
        0.44f to 0.22f, 0.48f to 0.25f, 0.56f to 0.27f, 0.65f to 0.25f, 0.77f to 0.26f,
        0.84f to 0.30f, 0.80f to 0.37f, 0.77f to 0.43f, 0.71f to 0.45f, 0.66f to 0.47f,
        0.66f to 0.55f, 0.70f to 0.61f, 0.77f to 0.56f, 0.84f to 0.57f, 0.90f to 0.65f,
        0.91f to 0.76f, 0.87f to 0.86f, 0.82f to 0.92f, 0.79f to 0.88f, 0.75f to 0.78f,
        0.68f to 0.73f, 0.62f to 0.72f, 0.58f to 0.78f, 0.54f to 0.83f, 0.50f to 0.86f,
        0.43f to 0.86f, 0.38f to 0.83f, 0.31f to 0.84f, 0.23f to 0.82f, 0.19f to 0.73f,
        0.21f to 0.64f, 0.15f to 0.56f, 0.17f to 0.47f, 0.11f to 0.37f, 0.16f to 0.29f,
        0.19f to 0.21f, 0.13f to 0.14f, 0.15f to 0.08f
    )

    // Stylized division regions inside Bangladesh (clipped cleanly to bdOutline)
    private val divisionPolygons: Map<String, List<Pair<Float, Float>>> = mapOf(
        "rangpur" to listOf(
            0.09f to 0.03f, 0.45f to 0.03f, 0.45f to 0.28f, 0.34f to 0.29f, 0.22f to 0.25f, 0.09f to 0.25f
        ),
        "mymensingh" to listOf(
            0.40f to 0.23f, 0.62f to 0.23f, 0.62f to 0.38f, 0.40f to 0.39f
        ),
        "sylhet" to listOf(
            0.61f to 0.22f, 0.90f to 0.22f, 0.90f to 0.46f, 0.62f to 0.45f
        ),
        "rajshahi" to listOf(
            0.08f to 0.25f, 0.41f to 0.25f, 0.41f to 0.51f, 0.10f to 0.52f
        ),
        "dhaka" to listOf(
            0.36f to 0.38f, 0.63f to 0.38f, 0.60f to 0.66f, 0.38f to 0.67f, 0.35f to 0.51f
        ),
        "khulna" to listOf(
            0.12f to 0.51f, 0.40f to 0.51f, 0.42f to 0.88f, 0.15f to 0.88f
        ),
        "barishal" to listOf(
            0.40f to 0.66f, 0.61f to 0.65f, 0.61f to 0.89f, 0.40f to 0.89f
        ),
        "chattogram" to listOf(
            0.57f to 0.45f, 0.95f to 0.45f, 0.95f to 0.95f, 0.56f to 0.95f
        )
    )

    // Major Bangladesh river polylines (Jamuna, Padma, Meghna, Karnaphuli)
    private val rivers = listOf(
        // Jamuna (Brahmaputra)
        listOf(0.40f to 0.14f, 0.40f to 0.28f, 0.39f to 0.40f, 0.41f to 0.51f),
        // Padma (Ganges)
        listOf(0.15f to 0.40f, 0.28f to 0.48f, 0.41f to 0.51f, 0.48f to 0.57f, 0.54f to 0.65f, 0.57f to 0.78f),
        // Meghna
        listOf(0.68f to 0.31f, 0.62f to 0.42f, 0.58f to 0.52f, 0.55f to 0.63f, 0.59f to 0.78f),
        // Karnaphuli
        listOf(0.84f to 0.64f, 0.79f to 0.70f, 0.74f to 0.74f)
    )

    /**
     * Full Live Bangladesh Map panel for `MAP_LOCATION_PIN` slides & the Map Explorer screen.
     */
    fun drawLiveMapPanel(
        canvas: Canvas,
        area: RectF,
        slide: MotionSlide?,
        typeface: Typeface,
        progress: Float,
        t: Float,
        forcedLocations: List<ResolvedBdLocation>? = null,
        showAllDivisionLabels: Boolean = true,
        compactHeader: Boolean = false
    ) {
        if (area.width() < 60f || area.height() < 60f) return
        val locations = forcedLocations ?: slide?.let {
            val scan = "${it.text} ${it.settingDetails} ${it.phoneSubtitle}"
            BangladeshGeoData.matchLocationsInText(scan, maxResults = 5)
        }.orEmpty()

        val activeLocation = locations.firstOrNull()
        val activeDiv = activeLocation?.division

        val cornerR = (min(area.width(), area.height()) * 0.08f).coerceIn(14f, 28f)
        canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(area, cornerR, cornerR, Path.Direction.CW) })

        // Deep tactical ocean / map backdrop
        fill.shader = LinearGradient(
            area.left, area.top, area.right, area.bottom,
            intArrayOf(0xFF071A2F.toInt(), 0xFF0A2440.toInt(), 0xFF061526.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(area, fill)
        fill.shader = null

        // Subtle radar latitude/longitude grid
        stroke.color = 0x1A38BDF8
        stroke.strokeWidth = 1f
        val gridCols = 6
        val gridRows = 5
        for (i in 1 until gridCols) {
            val gx = area.left + area.width() * (i.toFloat() / gridCols)
            canvas.drawLine(gx, area.top, gx, area.bottom, stroke)
        }
        for (j in 1 until gridRows) {
            val gy = area.top + area.height() * (j.toFloat() / gridRows)
            canvas.drawLine(area.left, gy, area.right, gy, stroke)
        }

        // Compute centered square-ish map box inside panel
        val headerReserve = if (compactHeader) 24f else (area.height() * 0.14f).coerceIn(26f, 44f)
        val footerReserve = if (locations.isNotEmpty()) {
            (area.height() * 0.19f).coerceIn(34f, 56f)
        } else {
            (area.height() * 0.12f).coerceIn(24f, 38f)
        }
        val availH = (area.height() - headerReserve - footerReserve).coerceAtLeast(40f)
        val availW = (area.width() - 18f).coerceAtLeast(40f)
        val mapSide = min(availW, availH * 1.18f)
        val mapLeft = area.centerX() - mapSide * 0.5f
        val mapTop = area.top + headerReserve + (availH - mapSide * 0.94f) * 0.5f
        val mapW = mapSide
        val mapH = mapSide * 0.94f

        // Smooth camera zoom toward matched location (stays subtle so whole BD map context remains readable!)
        val zoomEase = easeOutCubic((progress / 0.55f).coerceIn(0f, 1f))
        val targetZoom = when {
            locations.size >= 2 -> 1.04f
            activeLocation?.level == BdLocationLevel.THANA || activeLocation?.level == BdLocationLevel.METRO_THANA -> 1.24f
            activeLocation?.level == BdLocationLevel.DISTRICT -> 1.16f
            activeLocation?.level == BdLocationLevel.DIVISION -> 1.10f
            else -> 1.0f
        }
        val zoom = 1f + (targetZoom - 1f) * zoomEase
        val focusX = activeLocation?.let { mapLeft + it.targetX * mapW } ?: (mapLeft + mapW * 0.5f)
        val focusY = activeLocation?.let { mapTop + it.targetY * mapH } ?: (mapTop + mapH * 0.5f)
        val pivotX = lerp(area.centerX(), focusX, 0.55f)
        val pivotY = lerp(mapTop + mapH * 0.5f, focusY, 0.55f)

        canvas.save()
        canvas.scale(zoom, zoom, pivotX, pivotY)

        // Build Bangladesh outline Path
        val outlinePath = buildPolygonPath(bdOutline, mapLeft, mapTop, mapW, mapH)

        // Outer neon map glow
        stroke.color = withAlpha(activeDiv?.accentHex ?: 0xFF22D3EE.toInt(), 90)
        stroke.strokeWidth = 7f
        canvas.drawPath(outlinePath, stroke)

        // Base Bangladesh landmass fill + 8 colored division regions clipped cleanly inside outline
        canvas.save()
        canvas.clipPath(outlinePath)
        fill.color = 0xFF0E3A3D.toInt()
        canvas.drawRect(mapLeft, mapTop, mapLeft + mapW, mapTop + mapH, fill)

        BangladeshGeoData.allDivisions.forEach { div ->
            val poly = divisionPolygons[div.id] ?: return@forEach
            val divPath = buildPolygonPath(poly, mapLeft, mapTop, mapW, mapH)
            val isHighlighted = locations.any { it.division.id == div.id }
            val pulse = 0.5f + 0.5f * sin(t * 4f)
            fill.color = when {
                isHighlighted -> withAlpha(div.colorHex, (185 + pulse * 55).toInt())
                activeLocation == null -> withAlpha(div.colorHex, 150)
                else -> withAlpha(div.colorHex, 78)
            }
            canvas.drawPath(divPath, fill)

            stroke.color = if (isHighlighted) withAlpha(div.accentHex, 230) else 0x55E2E8F0
            stroke.strokeWidth = if (isHighlighted) 2.2f else 1.0f
            canvas.drawPath(divPath, stroke)
        }

        // Animated flowing rivers inside Bangladesh
        rivers.forEachIndexed { rIdx, riverPts ->
            val rPath = buildOpenPath(riverPts, mapLeft, mapTop, mapW, mapH)
            stroke.color = 0x9938BDF8.toInt()
            stroke.strokeWidth = (mapW * 0.011f).coerceIn(1.2f, 3.2f)
            stroke.strokeCap = Paint.Cap.ROUND
            stroke.strokeJoin = Paint.Join.ROUND
            canvas.drawPath(rPath, stroke)

            // Shimmer highlight traveling down river
            stroke.color = 0x88BAE6FD.toInt()
            stroke.strokeWidth = (mapW * 0.005f).coerceIn(0.8f, 1.8f)
            stroke.pathEffect = DashPathEffect(floatArrayOf(10f, 14f), -t * 18f + rIdx * 6f)
            canvas.drawPath(rPath, stroke)
            stroke.pathEffect = null
        }
        canvas.restore()

        // Crisp Bangladesh international border stroke
        stroke.color = if (activeLocation != null) 0xCCFFFFFF.toInt() else 0xFF34D399.toInt()
        stroke.strokeWidth = 2.0f
        stroke.strokeJoin = Paint.Join.ROUND
        canvas.drawPath(outlinePath, stroke)

        // Saint Martin island dot (bottom tip)
        fill.color = 0xFF34D399.toInt()
        canvas.drawCircle(mapLeft + 0.84f * mapW, mapTop + 0.945f * mapH, (mapW * 0.009f).coerceIn(1.8f, 3.5f), fill)

        // Draw all 64 district nodes across Bangladesh
        val activeDistrictIds = locations.mapNotNull { it.district?.id }.toSet()
        BangladeshGeoData.allDistricts.forEach { dist ->
            val dx = mapLeft + dist.x * mapW
            val dy = mapTop + dist.y * mapH
            val isTarget = dist.id in activeDistrictIds
            val div = BangladeshGeoData.getDivision(dist.divisionId)
            val dotR = when {
                isTarget -> (mapW * 0.016f).coerceIn(3.2f, 6.2f)
                dist.isMetroCity -> (mapW * 0.010f).coerceIn(2.1f, 3.8f)
                else -> (mapW * 0.0068f).coerceIn(1.4f, 2.7f)
            }
            fill.color = if (isTarget) (div?.accentHex ?: 0xFFFACC15.toInt()) else 0xAAFFFFFF.toInt()
            canvas.drawCircle(dx, dy, dotR, fill)
        }

        // Subtle division labels (when whole map visible or on larger panels)
        if (showAllDivisionLabels && mapW >= 145f) {
            textPaint.typeface = typeface
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.isFakeBoldText = true
            BangladeshGeoData.allDivisions.forEach { div ->
                val isSelected = locations.any { it.division.id == div.id }
                val lx = mapLeft + div.centerX * mapW
                val ly = mapTop + div.centerY * mapH + (mapH * 0.055f)
                textPaint.textSize = (mapW * (if (isSelected) 0.052f else 0.041f)).coerceIn(8.5f, 16f)
                textPaint.style = Paint.Style.FILL
                textPaint.clearShadowLayer()
                val labelW = textPaint.measureText(div.nameBn) + 10f
                val labelH = textPaint.textSize * 1.38f
                fill.color = if (isSelected) 0xFF0F172A.toInt() else 0xFF1E293B.toInt()
                rect.set(lx - labelW * 0.5f, ly - textPaint.textSize * 0.96f, lx + labelW * 0.5f, ly - textPaint.textSize * 0.96f + labelH)
                canvas.drawRoundRect(rect, labelH * 0.5f, labelH * 0.5f, fill)
                textPaint.color = if (isSelected) 0xFFFFFFFF.toInt() else 0xFFF1F5F9.toInt()
                canvas.drawText(div.nameBn, lx, ly, textPaint)
            }
        }

        // LIVE "আঁক টেনে টেনে" animated drawing lines & pins for matched locations!
        if (locations.isNotEmpty()) {
            drawAnimatedLocationSequence(
                canvas = canvas,
                locations = locations,
                mapLeft = mapLeft,
                mapTop = mapTop,
                mapW = mapW,
                mapH = mapH,
                typeface = typeface,
                progress = progress,
                t = t,
                zoomCompensation = 1f / zoom
            )
        } else {
            // Subtle idle Dhaka hub beacon so even default map feels alive
            val dhx = mapLeft + 0.50f * mapW
            val dhy = mapTop + 0.51f * mapH
            val pR = 5f + (t * 16f) % 18f
            stroke.color = withAlpha(0xFF22D3EE.toInt(), (180 - pR * 7f).toInt().coerceIn(20, 180))
            stroke.strokeWidth = 2f
            canvas.drawCircle(dhx, dhy, pR, stroke)
            fill.color = 0xFFF42A41.toInt()
            canvas.drawCircle(dhx, dhy, (mapW * 0.017f).coerceIn(3f, 6f), fill)
        }

        canvas.restore() // end zoom transform

        // Top Bar: "● LIVE BD MAP" + Active Division Logo Emblem
        drawMapTopHeader(
            canvas = canvas,
            area = area,
            activeLocation = activeLocation,
            totalStops = locations.size,
            typeface = typeface,
            t = t,
            compact = compactHeader
        )

        // Bottom Breadcrumb Strip showing exact Division › District › Thana + Division Logo
        if (activeLocation != null) {
            drawMapBottomBreadcrumb(
                canvas = canvas,
                area = area,
                locations = locations,
                typeface = typeface,
                t = t
            )
        } else {
            val pillH = (area.height() * 0.095f).coerceIn(20f, 30f)
            rect.set(area.left + 10f, area.bottom - pillH - 8f, area.right - 10f, area.bottom - 8f)
            fill.color = 0xD90B1222.toInt()
            canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, fill)
            textPaint.typeface = typeface
            textPaint.style = Paint.Style.FILL
            textPaint.isFakeBoldText = true
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.color = 0xFF34D399.toInt()
            textPaint.textSize = (pillH * 0.52f).coerceIn(9.5f, 14f)
            canvas.drawText(
                "৮ বিভাগ • ৬৪ জেলা • সকল থানা ও মহানগর",
                rect.centerX(),
                rect.centerY() + textPaint.textSize * 0.34f,
                textPaint
            )
        }

        canvas.restore() // end clip

        // Outer neon card border
        stroke.color = activeDiv?.accentHex ?: 0xFF22D3EE.toInt()
        stroke.strokeWidth = 3.2f
        canvas.drawRoundRect(area, cornerR, cornerR, stroke)
    }

    /**
     * Compact floating Live Map overlay rendered cleanly inside the stage corner
     * whenever ANY audio-script slide mentions a BD division/district/thana (even on Character slides!).
     */
    fun drawFloatingLiveMapCard(
        canvas: Canvas,
        stageRect: RectF,
        locations: List<ResolvedBdLocation>,
        typeface: Typeface,
        progress: Float,
        t: Float
    ) {
        if (locations.isEmpty() || stageRect.width() < 120f || stageRect.height() < 100f) return
        val cardW = (stageRect.width() * 0.46f).coerceIn(138f, 260f)
        val cardH = (stageRect.height() * 0.52f).coerceIn(124f, 224f)
        val cardRect = RectF(
            stageRect.right - cardW - 8f,
            stageRect.top + 8f,
            stageRect.right - 8f,
            stageRect.top + 8f + cardH
        )
        // Entry pop-slide animation
        val enter = easeOutBack((progress / 0.22f).coerceIn(0f, 1f))
        canvas.save()
        canvas.translate(cardRect.centerX(), cardRect.centerY())
        canvas.scale(0.75f + 0.25f * enter, 0.75f + 0.25f * enter)
        canvas.translate(-cardRect.centerX(), -cardRect.centerY())

        // Soft drop shadow
        fill.color = 0x77000000
        rect.set(cardRect.left + 3f, cardRect.top + 6f, cardRect.right + 3f, cardRect.bottom + 6f)
        canvas.drawRoundRect(rect, 18f, 18f, fill)

        drawLiveMapPanel(
            canvas = canvas,
            area = cardRect,
            slide = null,
            typeface = typeface,
            progress = progress,
            t = t,
            forcedLocations = locations,
            showAllDivisionLabels = false,
            compactHeader = true
        )
        canvas.restore()
    }

    /**
     * Animates step-by-step glowing line drawing ("আঁক টেনে টেনে") using PathMeasure:
     * - Single location: draws from Dhaka Hub -> Division Center -> District -> Thana/Metro Thana
     * - Multiple locations: draws connected route line Stop 1 -> Stop 2 -> Stop 3 with moving spark & numbered pins!
     */
    private fun drawAnimatedLocationSequence(
        canvas: Canvas,
        locations: List<ResolvedBdLocation>,
        mapLeft: Float,
        mapTop: Float,
        mapW: Float,
        mapH: Float,
        typeface: Typeface,
        progress: Float,
        t: Float,
        zoomCompensation: Float
    ) {
        val drawPhase = ((progress - 0.04f) / 0.74f).coerceIn(0f, 1f)
        val nodes = mutableListOf<Triple<Float, Float, Int>>() // x, y, color

        if (locations.size == 1) {
            val loc = locations.first()
            val div = loc.division
            val accent = div.accentHex
            // Build hierarchical trace path: Dhaka hub (if far) -> Division -> District -> Thana
            val dhx = mapLeft + 0.50f * mapW
            val dhy = mapTop + 0.51f * mapH
            val divX = mapLeft + div.centerX * mapW
            val divY = mapTop + div.centerY * mapH
            if (div.id != "dhaka") {
                nodes.add(Triple(dhx, dhy, 0xFF38BDF8.toInt()))
            }
            nodes.add(Triple(divX, divY, accent))
            if (loc.district != null) {
                val distX = mapLeft + loc.district.x * mapW
                val distY = mapTop + loc.district.y * mapH
                nodes.add(Triple(distX, distY, accent))
                if (!loc.thanaNameBn.isNullOrBlank()) {
                    val tx = mapLeft + loc.targetX * mapW
                    val ty = mapTop + loc.targetY * mapH
                    nodes.add(Triple(tx, ty, 0xFFF42A41.toInt()))
                }
            }
        } else {
            // Multi-stop audio-synced route line!
            locations.forEach { loc ->
                nodes.add(Triple(mapLeft + loc.targetX * mapW, mapTop + loc.targetY * mapH, loc.division.accentHex))
            }
        }

        if (nodes.size >= 2) {
            // Build smooth curved path through nodes
            path.reset()
            path.moveTo(nodes[0].first, nodes[0].second)
            for (i in 1 until nodes.size) {
                val prev = nodes[i - 1]
                val curr = nodes[i]
                val mx = (prev.first + curr.first) * 0.5f
                val my = (prev.second + curr.second) * 0.5f - (if (i % 2 == 0) 10f else -10f) * zoomCompensation
                path.quadTo(mx, my, curr.first, curr.second)
            }

            // Use PathMeasure to animate line drawing continuously ("আঁক টেনে টেনে")!
            val pm = PathMeasure(path, false)
            val totalLen = pm.length
            // Make sure line starts drawing right away & loops smoothly when paused
            val animFrac = if (progress > 0.01f) easeOutCubic(drawPhase) else ((t * 0.45f) % 1f)
            val drawnLen = totalLen * animFrac.coerceIn(0.02f, 1f)

            subPath.reset()
            pm.getSegment(0f, drawnLen, subPath, true)

            // Outer glowing trail
            stroke.color = withAlpha(0xFFFACC15.toInt(), 110)
            stroke.strokeWidth = 6.5f * zoomCompensation
            stroke.strokeCap = Paint.Cap.ROUND
            stroke.strokeJoin = Paint.Join.ROUND
            canvas.drawPath(subPath, stroke)

            // Core crisp animated laser line
            stroke.color = 0xFFFFFFFF.toInt()
            stroke.strokeWidth = 2.6f * zoomCompensation
            canvas.drawPath(subPath, stroke)

            // Bright moving spark pen tip while drawing!
            val pos = FloatArray(2)
            val tan = FloatArray(2)
            if (pm.getPosTan(drawnLen, pos, tan)) {
                fill.shader = RadialGradient(
                    pos[0], pos[1], 11f * zoomCompensation,
                    intArrayOf(0xFFFFFFFF.toInt(), 0xFFFACC15.toInt(), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(pos[0], pos[1], 11f * zoomCompensation, fill)
                fill.shader = null

                // Tiny arrowhead chevron along tangent direction
                val angle = atan2(tan[1].toDouble(), tan[0].toDouble())
                val ah = 6.5f * zoomCompensation
                fill.color = 0xFFFACC15.toInt()
                subPath.reset()
                subPath.moveTo(
                    pos[0] + (cos(angle) * ah).toFloat(),
                    pos[1] + (sin(angle) * ah).toFloat()
                )
                subPath.lineTo(
                    pos[0] + (cos(angle + 2.4) * ah).toFloat(),
                    pos[1] + (sin(angle + 2.4) * ah).toFloat()
                )
                subPath.lineTo(
                    pos[0] + (cos(angle - 2.4) * ah).toFloat(),
                    pos[1] + (sin(angle - 2.4) * ah).toFloat()
                )
                subPath.close()
                canvas.drawPath(subPath, fill)
            }
        }

        // Draw numbered/pulsing target pins at each resolved location
        val labelFontSize = (mapW * 0.048f * zoomCompensation).coerceIn(8.5f, 13.5f)
        locations.forEachIndexed { idx, loc ->
            val appearStart = if (locations.size == 1) 0.14f else idx * 0.18f
            val localPop = easeOutBack(((progress - appearStart) / 0.25f).coerceIn(0.18f, 1f))
            val px = mapLeft + loc.targetX * mapW
            val py = mapTop + loc.targetY * mapH
            val isPrimary = idx == locations.lastIndex

            // Concentric expanding radar pulse rings
            val pulseR = (8f + (t * 22f + idx * 9f) % 24f) * zoomCompensation
            stroke.color = withAlpha(
                if (isPrimary) 0xFFF42A41.toInt() else loc.division.accentHex,
                (200 - (pulseR / zoomCompensation) * 6.5f).toInt().coerceIn(25, 200)
            )
            stroke.strokeWidth = 2.0f * zoomCompensation
            canvas.drawCircle(px, py, pulseR, stroke)

            // Secondary ring for active Thana/Metro precision lock
            if (loc.level == BdLocationLevel.THANA || loc.level == BdLocationLevel.METRO_THANA) {
                stroke.color = withAlpha(0xFFFFFFFF.toInt(), 180)
                stroke.strokeWidth = 1.2f * zoomCompensation
                stroke.pathEffect = DashPathEffect(floatArrayOf(4f * zoomCompensation, 4f * zoomCompensation), t * 14f)
                canvas.drawCircle(px, py, 12f * zoomCompensation, stroke)
                stroke.pathEffect = null
            }

            // Dropping 3D location pin
            val pinDropY = py - (1f - localPop) * 28f * zoomCompensation
            val pinR = (if (isPrimary) 9.5f else 7.5f) * zoomCompensation * (0.7f + 0.3f * localPop)
            fill.color = if (isPrimary) 0xFFDC2626.toInt() else loc.division.colorHex
            canvas.drawCircle(px, pinDropY - pinR * 1.15f, pinR, fill)
            subPath.reset()
            subPath.moveTo(px - pinR * 0.72f, pinDropY - pinR * 0.65f)
            subPath.lineTo(px + pinR * 0.72f, pinDropY - pinR * 0.65f)
            subPath.lineTo(px, pinDropY + pinR * 0.25f)
            subPath.close()
            canvas.drawPath(subPath, fill)
            stroke.color = 0xFFFFFFFF.toInt()
            stroke.strokeWidth = 1.3f * zoomCompensation
            canvas.drawCircle(px, pinDropY - pinR * 1.15f, pinR, stroke)

            if (locations.size > 1) {
                textPaint.typeface = typeface
                textPaint.style = Paint.Style.FILL
                textPaint.isFakeBoldText = true
                textPaint.textAlign = Paint.Align.CENTER
                textPaint.color = 0xFFFFFFFF.toInt()
                textPaint.textSize = pinR * 1.05f
                canvas.drawText(toBengaliDigits(idx + 1), px, pinDropY - pinR * 0.80f, textPaint)
            } else {
                fill.color = 0xFFFFFFFF.toInt()
                canvas.drawCircle(px, pinDropY - pinR * 1.15f, pinR * 0.38f, fill)
            }

            // Crisp floating Bengali name pill right beside pin
            val tagText = when (loc.level) {
                BdLocationLevel.THANA, BdLocationLevel.METRO_THANA -> loc.thanaNameBn ?: loc.division.nameBn
                BdLocationLevel.DISTRICT -> loc.district?.nameBn ?: loc.division.nameBn
                BdLocationLevel.DIVISION -> loc.division.nameBn
            }
            textPaint.typeface = typeface
            textPaint.style = Paint.Style.FILL
            textPaint.isFakeBoldText = true
            textPaint.textSize = labelFontSize
            textPaint.textAlign = Paint.Align.CENTER
            val tw = textPaint.measureText(tagText) + 12f * zoomCompensation
            val th = labelFontSize * 1.48f
            val labelShiftY = pinDropY - pinR * 2.45f - th * 0.5f
            val clampedCx = px.coerceIn(mapLeft + tw * 0.5f, mapLeft + mapW - tw * 0.5f)
            rect.set(clampedCx - tw * 0.5f, labelShiftY - th * 0.5f, clampedCx + tw * 0.5f, labelShiftY + th * 0.5f)

            fill.color = 0xEE091326.toInt()
            canvas.drawRoundRect(rect, th * 0.45f, th * 0.45f, fill)
            stroke.color = if (isPrimary) 0xFFFACC15.toInt() else loc.division.accentHex
            stroke.strokeWidth = 1.4f * zoomCompensation
            canvas.drawRoundRect(rect, th * 0.45f, th * 0.45f, stroke)
            textPaint.color = 0xFFFFFFFF.toInt()
            canvas.drawText(tagText, rect.centerX(), rect.centerY() + labelFontSize * 0.34f, textPaint)
        }
    }

    private fun drawMapTopHeader(
        canvas: Canvas,
        area: RectF,
        activeLocation: ResolvedBdLocation?,
        totalStops: Int,
        typeface: Typeface,
        t: Float,
        compact: Boolean
    ) {
        val barH = if (compact) 20f else (area.height() * 0.11f).coerceIn(22f, 34f)
        val top = area.top + 6f
        val left = area.left + 8f

        // Live blinking dot + "LIVE MAP" pill
        val blink = 0.5f + 0.5f * sin(t * 7f)
        val liveW = if (compact) 68f else 90f
        rect.set(left, top, left + liveW, top + barH)
        fill.color = 0xDD0B1222.toInt()
        canvas.drawRoundRect(rect, barH * 0.5f, barH * 0.5f, fill)
        stroke.color = withAlpha(0xFFEF4444.toInt(), (160 + blink * 95).toInt())
        stroke.strokeWidth = 1.5f
        canvas.drawRoundRect(rect, barH * 0.5f, barH * 0.5f, stroke)

        fill.color = Color.argb((150 + blink * 105).toInt(), 239, 68, 68)
        canvas.drawCircle(rect.left + barH * 0.48f, rect.centerY(), barH * 0.19f, fill)

        textPaint.typeface = typeface
        textPaint.style = Paint.Style.FILL
        textPaint.isFakeBoldText = true
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = 0xFFFFFFFF.toInt()
        textPaint.textSize = (barH * 0.48f).coerceIn(8.5f, 13f)
        canvas.drawText(if (compact) "LIVE BD" else "LIVE MAP", rect.left + barH * 0.85f, rect.centerY() + textPaint.textSize * 0.34f, textPaint)

        // Division logo emblem on top-right
        val div = activeLocation?.division
        if (div != null) {
            val lr = barH * 0.52f
            BangladeshDivisionLogos.drawDivisionLogo(
                canvas = canvas,
                division = div,
                cx = area.right - lr - 9f,
                cy = top + barH * 0.5f,
                radius = lr,
                t = t,
                showPulseRing = true
            )
            if (!compact && totalStops > 1) {
                val badgeText = "${toBengaliDigits(totalStops)} স্থান"
                textPaint.textSize = (barH * 0.46f).coerceIn(9f, 12f)
                textPaint.textAlign = Paint.Align.RIGHT
                textPaint.color = 0xFFFACC15.toInt()
                canvas.drawText(badgeText, area.right - lr * 2f - 15f, top + barH * 0.66f, textPaint)
            }
        }
    }

    private fun drawMapBottomBreadcrumb(
        canvas: Canvas,
        area: RectF,
        locations: List<ResolvedBdLocation>,
        typeface: Typeface,
        t: Float
    ) {
        val barH = (area.height() * 0.155f).coerceIn(28f, 44f)
        val margin = 8f
        rect.set(area.left + margin, area.bottom - barH - margin, area.right - margin, area.bottom - margin)
        fill.color = 0xEE0B1222.toInt()
        canvas.drawRoundRect(rect, barH * 0.42f, barH * 0.42f, fill)

        val primary = locations.last()
        stroke.color = primary.division.accentHex
        stroke.strokeWidth = 1.8f
        canvas.drawRoundRect(rect, barH * 0.42f, barH * 0.42f, stroke)

        val logoR = barH * 0.38f
        BangladeshDivisionLogos.drawDivisionLogo(
            canvas = canvas,
            division = primary.division,
            cx = rect.left + logoR + 6f,
            cy = rect.centerY(),
            radius = logoR,
            t = t,
            showPulseRing = false
        )

        val textX = rect.left + logoR * 2f + 13f
        val availTextW = (rect.right - textX - 8f).coerceAtLeast(30f)

        val headline = if (locations.size == 1) {
            primary.breadcrumbBn
        } else {
            locations.joinToString(" → ") { it.thanaNameBn ?: it.district?.nameBn ?: it.division.nameBn }
        }
        val clipped = TextUtils.ellipsize(
            headline,
            TextPaint(textPaint).apply {
                this.typeface = typeface
                isFakeBoldText = true
                textSize = (barH * 0.42f).coerceIn(9.5f, 15.5f)
            },
            availTextW,
            TextUtils.TruncateAt.END
        ).toString()

        textPaint.typeface = typeface
        textPaint.style = Paint.Style.FILL
        textPaint.isFakeBoldText = true
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = 0xFFFFFFFF.toInt()
        textPaint.textSize = (barH * 0.42f).coerceIn(9.5f, 15.5f)
        canvas.drawText(clipped, textX, rect.centerY() + textPaint.textSize * 0.34f, textPaint)
    }

    private fun buildPolygonPath(pts: List<Pair<Float, Float>>, left: Float, top: Float, w: Float, h: Float): Path {
        val p = Path()
        pts.forEachIndexed { idx, (nx, ny) ->
            val x = left + nx * w
            val y = top + ny * h
            if (idx == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        return p
    }

    private fun buildOpenPath(pts: List<Pair<Float, Float>>, left: Float, top: Float, w: Float, h: Float): Path {
        val p = Path()
        pts.forEachIndexed { idx, (nx, ny) ->
            val x = left + nx * w
            val y = top + ny * h
            if (idx == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        return p
    }

    private fun lerp(a: Float, b: Float, f: Float): Float = a + (b - a) * f.coerceIn(0f, 1f)

    private fun easeOutCubic(x: Float): Float {
        val t = x.coerceIn(0f, 1f)
        val inv = 1f - t
        return 1f - inv * inv * inv
    }

    private fun easeOutBack(x: Float): Float {
        val t = x.coerceIn(0f, 1f)
        val c1 = 1.70158f
        val c3 = c1 + 1f
        val m = t - 1f
        return 1f + c3 * m * m * m + c1 * m * m
    }

    private fun withAlpha(color: Int, alpha: Int): Int = Color.argb(
        alpha.coerceIn(0, 255),
        Color.red(color),
        Color.green(color),
        Color.blue(color)
    )
}
