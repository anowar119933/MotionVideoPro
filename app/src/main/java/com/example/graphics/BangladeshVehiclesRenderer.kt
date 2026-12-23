package com.example.graphics

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Original-Design Vector Vehicles Engine covering Land, Road, Rail, Water, Air & Space vehicles
 * requested for MotionVideoPro. Renders authentic animated vector drawings (rotating spoked
 * wheels, flashing emergency beacons, spinning rotors, water wakes, jet afterburners, rocket
 * exhaust, and Dhaka MRT/CNG/Rickshaw/Launch liveries) inside both Live Preview and MP4 Export.
 */
object BangladeshVehiclesRenderer {

    enum class Domain(val labelBn: String, val skyTop: Int, val skyBot: Int) {
        LAND("স্থলপথ", 0xFF0F172A.toInt(), 0xFF1E3A8A.toInt()),
        RAIL("রেলপথ", 0xFF064E3B.toInt(), 0xFF0F172A.toInt()),
        WATER("জলপথ", 0xFF0369A1.toInt(), 0xFF082F49.toInt()),
        AIR("আকাশপথ", 0xFF0284C7.toInt(), 0xFF1E3A8A.toInt()),
        SPACE("মহাকাশ", 0xFF020617.toInt(), 0xFF1E1B4B.toInt())
    }

    enum class Shape {
        RICKSHAW, CNG_AUTO, EASYBIKE_TEMPO, VAN_CART, BICYCLE_MOTO, SCOOTER_EBIKE,
        CAR_SUV, TAXI_MICRO, BUS_DOUBLE, TRUCK_PICKUP, TANKER_CONTAINER,
        AMBULANCE, FIRE_TRUCK, CONSTRUCTION, ANIMAL_CART, TRAIN_METRO,
        BOAT_TRADITIONAL, SPEEDBOAT_TRAWLER, LAUNCH_FERRY, SHIP_CARGO,
        YACHT_SAIL, JET_SKI, RAFT, SUBMARINE_WARSHIP,
        AEROPLANE, FIGHTER_JET, HELICOPTER, SEAPLANE, GLIDER_PARA,
        HOT_AIR_BALLOON, DRONE, ROCKET_SPACE
    }

    data class VehicleSpec(
        val key: String,
        val titleBn: String,
        val subtitleEn: String,
        val domain: Domain,
        val shape: Shape,
        val primaryHex: Int,
        val secondaryHex: Int,
        val accentHex: Int,
        val keywords: List<String>
    )

    val ALL_VEHICLES: List<VehicleSpec> = listOf(
        // ==================== ১. স্থলপথ ও রেলপথ ====================
        VehicleSpec("veh_rickshaw", "রিকশা / ব্যাটারিচালিত রিকশা", "DHAKA RICKSHAW & AUTO RICKSHAW", Domain.LAND, Shape.RICKSHAW,
            0xFFDC2626.toInt(), 0xFF15803D.toInt(), 0xFFFACC15.toInt(),
            listOf("ব্যাটারিচালিত রিকশা", "অটো রিকশা", "রিকশা", "রিক্সা", "rickshaw", "battery rickshaw")),
        VehicleSpec("veh_cng", "অটোরিকশা / সিএনজি / বেবি ট্যাক্সি", "BANGLADESH GREEN CNG AUTO", Domain.LAND, Shape.CNG_AUTO,
            0xFF059669.toInt(), 0xFF065F46.toInt(), 0xFFFDE047.toInt(),
            listOf("বেবি ট্যাক্সি", "অটোরিকশা", "অটোরিক্সা", "সিএনজি", "cng", "baby taxi", "auto rickshaw")),
        VehicleSpec("veh_easybike", "ইজিবাইক ও টেম্পু", "EASYBIKE • BATTERY TEMPO", Domain.LAND, Shape.EASYBIKE_TEMPO,
            0xFF0284C7.toInt(), 0xFF0369A1.toInt(), 0xFFFACC15.toInt(),
            listOf("ইজিবাইক", "ইজি বাইক", "টেম্পু", "লেগুনা", "easybike", "tempo")),
        VehicleSpec("veh_van_cart", "ভ্যান ও ঠেলাগাড়ি", "CARGO VAN & PUSHCART", Domain.LAND, Shape.VAN_CART,
            0xFFB45309.toInt(), 0xFF78350F.toInt(), 0xFFFDE68A.toInt(),
            listOf("ঠেলাগাড়ি", "ঠেলাগাড়ি", "ভ্যানগাড়ি", "ভ্যানগাড়ি", "ভ্যান", "pushcart", "paddle van")),
        VehicleSpec("veh_moto", "বাইসাইকেল ও মোটরসাইকেল", "BICYCLE & MOTORCYCLE", Domain.LAND, Shape.BICYCLE_MOTO,
            0xFFDC2626.toInt(), 0xFF0F172A.toInt(), 0xFF38BDF8.toInt(),
            listOf("মোটরসাইকেল", "মোটরবাইক", "বাইসাইকেল", "সাইকেল", "বাইক", "motorcycle", "motorbike", "bicycle", "bike")),
        VehicleSpec("veh_scooter", "স্কুটার ও ই-বাইক", "SCOOTER & ELECTRIC BIKE", Domain.LAND, Shape.SCOOTER_EBIKE,
            0xFF0EA5E9.toInt(), 0xFF1E3A8A.toInt(), 0xFF4ADE80.toInt(),
            listOf("স্কুটার", "ই-বাইক", "ইলেকট্রিক বাইক", "scooter", "e-bike", "ebike")),
        VehicleSpec("veh_car", "প্রাইভেট কার, সেডান ও এসইউভি", "PRIVATE CAR • SEDAN • SUV • JEEP", Domain.LAND, Shape.CAR_SUV,
            0xFF2563EB.toInt(), 0xFF1E3A8A.toInt(), 0xFFE0F2FE.toInt(),
            listOf("প্রাইভেট কার", "মোটর কার", "সেডান", "এসইউভি", "জিপ গাড়ি", "জিপ গাড়ি", "জিপ", "গাড়ি", "গাড়ি", "private car", "sedan", "suv", "jeep", "car")),
        VehicleSpec("veh_taxi_micro", "ট্যাক্সি ও মাইক্রোবাস", "TAXI CAB & MICROBUS", Domain.LAND, Shape.TAXI_MICRO,
            0xFFFACC15.toInt(), 0xFF0F172A.toInt(), 0xFFFFFFFF.toInt(),
            listOf("মাইক্রোবাস", "হাইয়েস", "ট্যাক্সি ক্যাব", "ট্যাক্সি", "taxi", "microbus", "hiace")),
        VehicleSpec("veh_bus", "বাস, মিনিবাস ও দোতলা বাস", "BUS • COACH • DOUBLE DECKER", Domain.LAND, Shape.BUS_DOUBLE,
            0xFFB91C1C.toInt(), 0xFF7F1D1D.toInt(), 0xFFFDE047.toInt(),
            listOf("দোতলা বাস", "ডাবল ডেকার", "মিনিবাস", "কোচ", "লোকাল বাস", "বাসে", "বাস", "double decker", "minibus", "coach", "bus")),
        VehicleSpec("veh_truck", "ট্রাক, কাভার্ড ভ্যান, লরি ও পিকআপ", "TRUCK • COVERED VAN • PICKUP", Domain.LAND, Shape.TRUCK_PICKUP,
            0xFF16A34A.toInt(), 0xFFDC2626.toInt(), 0xFFFACC15.toInt(),
            listOf("কাভার্ড ভ্যান", "ডাম্প ট্রাক", "পিকআপ", "লরি", "ট্রাক", "covered van", "dump truck", "pickup", "lorry", "truck")),
        VehicleSpec("veh_tanker", "ট্যাংকার ও কন্টেইনার ক্যারিয়ার", "OIL/WATER TANKER & CONTAINER", Domain.LAND, Shape.TANKER_CONTAINER,
            0xFF475569.toInt(), 0xFF0F172A.toInt(), 0xFFF97316.toInt(),
            listOf("কন্টেইনার ক্যারিয়ার", "কন্টেইনার", "ট্যাংকার", "তেলবাহী", "tanker", "container carrier")),
        VehicleSpec("veh_ambulance", "অ্যাম্বুলেন্স", "EMERGENCY AMBULANCE SERVICE", Domain.LAND, Shape.AMBULANCE,
            0xFFFFFFFF.toInt(), 0xFFE2E8F0.toInt(), 0xFFDC2626.toInt(),
            listOf("অ্যাম্বুলেন্স", "এম্বুলেন্স", "ambulance")),
        VehicleSpec("veh_firetruck", "ফায়ার সার্ভিসের গাড়ি", "FIRE SERVICE & RESCUE TRUCK", Domain.LAND, Shape.FIRE_TRUCK,
            0xFFDC2626.toInt(), 0xFF991B1B.toInt(), 0xFFFDE047.toInt(),
            listOf("ফায়ার সার্ভিসের গাড়ি", "ফায়ার সার্ভিসের গাড়ি", "ফায়ার ট্রাক", "দমকল গাড়ি", "fire truck", "fire engine")),
        VehicleSpec("veh_construction", "ট্র্যাক্টর, এক্সক্যাভেটর ও বুলডোজার", "HEAVY MACHINERY • CRANE • ROLLER", Domain.LAND, Shape.CONSTRUCTION,
            0xFFF59E0B.toInt(), 0xFF78350F.toInt(), 0xFF1E293B.toInt(),
            listOf("ট্র্যাক্টর", "এক্সক্যাভেটর", "বুলডোজার", "রোড রোলার", "ক্রেন", "ভেকু", "tractor", "excavator", "bulldozer", "road roller", "crane")),
        VehicleSpec("veh_animal_cart", "গরুর গাড়ি, ঘোড়ার গাড়ি ও মহিষের গাড়ি", "HERITAGE CART • BANGLADESH", Domain.LAND, Shape.ANIMAL_CART,
            0xFF92400E.toInt(), 0xFF78350F.toInt(), 0xFFFDE68A.toInt(),
            listOf("গরুর গাড়ি", "গরুর গাড়ি", "ঘোড়ার গাড়ি", "ঘোড়ার গাড়ি", "মহিষের গাড়ি", "মহিষের গাড়ি", "bullock cart", "horse cart")),
        VehicleSpec("veh_train", "রেলগাড়ি, মেট্রোরেল, বুলেট ট্রেন ও ট্রাম", "TRAIN • MRT METRO • BULLET • TRAM", Domain.RAIL, Shape.TRAIN_METRO,
            0xFF006A4E.toInt(), 0xFFF8FAFC.toInt(), 0xFFF42A41.toInt(),
            listOf("মেট্রোরেল", "বুলেট ট্রেন", "মালবাহী ট্রেন", "রেলগাড়ি", "রেলগাড়ি", "ট্রেন", "ট্রাম", "metro rail", "bullet train", "freight train", "train", "tram")),

        // ==================== ২. জলপথের যানবাহন ====================
        VehicleSpec("veh_boat", "নৌকা (ডিঙ্গি, কোষা, সাম্পান, বজরা, পানসি)", "TRADITIONAL BENGAL BOAT", Domain.WATER, Shape.BOAT_TRADITIONAL,
            0xFF78350F.toInt(), 0xFF92400E.toInt(), 0xFFFACC15.toInt(),
            listOf("সাম্পান", "ডিঙ্গি", "কোষা", "বজরা", "পানসি", "নৌকা", "boat", "sampan", "dinghy")),
        VehicleSpec("veh_speedboat", "ট্রলার ও স্পিডবোট", "TRAWLER & SPEEDBOAT", Domain.WATER, Shape.SPEEDBOAT_TRAWLER,
            0xFF0284C7.toInt(), 0xFFFFFFFF.toInt(), 0xFFF97316.toInt(),
            listOf("স্পিডবোট", "ট্রলার", "speedboat", "trawler")),
        VehicleSpec("veh_launch", "লঞ্চ, স্টিমার ও ফেরি", "RIVER LAUNCH • STEAMER • FERRY", Domain.WATER, Shape.LAUNCH_FERRY,
            0xFFFFFFFF.toInt(), 0xFF0369A1.toInt(), 0xFFEF4444.toInt(),
            listOf("লঞ্চ", "স্টিমার", "ফেরি", "launch", "steamer", "ferry")),
        VehicleSpec("veh_ship", "জাহাজ (কার্গো, কন্টেইনার, ক্রুজ, ট্যাংকার)", "CARGO • CONTAINER • CRUISE SHIP", Domain.WATER, Shape.SHIP_CARGO,
            0xFF1E3A8A.toInt(), 0xFFDC2626.toInt(), 0xFFFACC15.toInt(),
            listOf("কার্গো শিপ", "কন্টেইনার শিপ", "ক্রুজ শিপ", "অয়েল ট্যাংকার", "জাহাজ", "cargo ship", "container ship", "cruise ship", "ship")),
        VehicleSpec("veh_yacht", "ইয়ট ও পালতোলা নৌকা", "YACHT & SAILBOAT", Domain.WATER, Shape.YACHT_SAIL,
            0xFFFFFFFF.toInt(), 0xFF0EA5E9.toInt(), 0xFFFB923C.toInt(),
            listOf("পালতোলা নৌকা", "ইয়ট", "ইয়ট", "yacht", "sailboat")),
        VehicleSpec("veh_jetski", "জেট স্কি (Jet Ski)", "WATER SPORT JET SKI", Domain.WATER, Shape.JET_SKI,
            0xFFF97316.toInt(), 0xFF0F172A.toInt(), 0xFF38BDF8.toInt(),
            listOf("জেট স্কি", "jet ski", "jetski")),
        VehicleSpec("veh_raft", "ভেলা (Bamboo Raft)", "TRADITIONAL BAMBOO RAFT", Domain.WATER, Shape.RAFT,
            0xFFA16207.toInt(), 0xFF713F12.toInt(), 0xFFA3E635.toInt(),
            listOf("ভেলা", "কলাগাছের ভেলা", "বাঁশের ভেলা", "raft")),
        VehicleSpec("veh_sub", "সাবমেরিন ও যুদ্ধজাহাজ", "SUBMARINE & NAVAL WARSHIP", Domain.WATER, Shape.SUBMARINE_WARSHIP,
            0xFF334155.toInt(), 0xFF0F172A.toInt(), 0xFFFACC15.toInt(),
            listOf("ডুবোজাহাজ", "সাবমেরিন", "যুদ্ধজাহাজ", "submarine", "warship")),

        // ==================== ৩. আকাশপথ ও মহাকাশ ====================
        VehicleSpec("veh_plane", "উড়োজাহাজ / বিমান (Aeroplane)", "COMMERCIAL PASSENGER AIRCRAFT", Domain.AIR, Shape.AEROPLANE,
            0xFFFFFFFF.toInt(), 0xFF006A4E.toInt(), 0xFFF42A41.toInt(),
            listOf("উড়োজাহাজ", "উড়োজাহাজ", "বিমান", "প্লেন", "aeroplane", "airplane", "plane")),
        VehicleSpec("veh_fighter", "জেট বিমান ও ফাইটার জেট", "SUPERSONIC FIGHTER JET", Domain.AIR, Shape.FIGHTER_JET,
            0xFF475569.toInt(), 0xFF1E293B.toInt(), 0xFFF97316.toInt(),
            listOf("ফাইটার জেট", "যুদ্ধবিমান", "জেট বিমান", "fighter jet", "jet")),
        VehicleSpec("veh_heli", "হেলিকপ্টার (Helicopter)", "AIR RESCUE & TRANSPORT HELI", Domain.AIR, Shape.HELICOPTER,
            0xFF0284C7.toInt(), 0xFF0F172A.toInt(), 0xFFFACC15.toInt(),
            listOf("হেলিকপ্টার", "চপার", "helicopter")),
        VehicleSpec("veh_seaplane", "সিপ্লেন (Seaplane)", "AMPHIBIOUS WATER AIRCRAFT", Domain.AIR, Shape.SEAPLANE,
            0xFFF8FAFC.toInt(), 0xFF0284C7.toInt(), 0xFFEF4444.toInt(),
            listOf("সিপ্লেন", "seaplane")),
        VehicleSpec("veh_glider", "গ্লাইডার ও প্যারাগ্লাইডার", "GLIDER & PARAGLIDER", Domain.AIR, Shape.GLIDER_PARA,
            0xFFF97316.toInt(), 0xFFEC4899.toInt(), 0xFFFDE047.toInt(),
            listOf("প্যারাগ্লাইডার", "গ্লাইডার", "paraglider", "glider")),
        VehicleSpec("veh_balloon", "হট এয়ার বেলুন", "HOT AIR BALLOON", Domain.AIR, Shape.HOT_AIR_BALLOON,
            0xFFEF4444.toInt(), 0xFF3B82F6.toInt(), 0xFFFACC15.toInt(),
            listOf("হট এয়ার বেলুন", "হট এয়ার বেলুন", "hot air balloon")),
        VehicleSpec("veh_drone", "ড্রোন (মানবহীন বিমান)", "QUADCOPTER UAV DRONE", Domain.AIR, Shape.DRONE,
            0xFF1E293B.toInt(), 0xFF475569.toInt(), 0xFF22D3EE.toInt(),
            listOf("ড্রোন", "মানবহীন বিমান", "drone", "uav")),
        VehicleSpec("veh_rocket", "রকেট ও মহাকাশযান (Spacecraft)", "ROCKET LAUNCH & SPACECRAFT", Domain.SPACE, Shape.ROCKET_SPACE,
            0xFFF8FAFC.toInt(), 0xFFDC2626.toInt(), 0xFFFACC15.toInt(),
            listOf("মহাকাশযান", "রকেট লঞ্চ", "রকেট", "স্পেসশিপ", "spacecraft", "rocket"))
    )

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val rect = RectF()

    /**
     * Longest-keyword-first match so specific names like "ফায়ার সার্ভিসের গাড়ি" or "মেট্রোরেল"
     * always beat short generics. Note: excludes MFS word "রকেট" when banking context is present!
     */
    fun matchVehicle(text: String): VehicleSpec? {
        if (text.isBlank()) return null
        val lower = text.lowercase()
        val hasBankingWords = listOf("বিকাশ", "নগদ", "ব্যাংক", "ডাচ-বাংলা", "উপায়", "উপায়", "টাকা পাঠানো", "ক্যাশআউট", "পেমেন্ট", "send money", "dbbl", "mfs", "payment")
            .any { com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, it) }
        var best: VehicleSpec? = null
        var bestScore = 0
        for (spec in ALL_VEHICLES) {
            // Avoid mistaking Rocket MFS for Rocket spacecraft in banking contexts
            if (spec.key == "veh_rocket" && hasBankingWords && !lower.contains("মহাকাশ") && !lower.contains("space")) continue
            for (kw in spec.keywords) {
                val lk = kw.lowercase()
                if (com.example.data.BengaliKeywordMatcher.containsSmartWord(lower, lk)) {
                    val score = lk.length * 10 + (if (lk.contains(' ')) 15 else 0)
                    if (score > bestScore) {
                        bestScore = score
                        best = spec
                    }
                }
            }
        }
        return best
    }

    /**
     * Renders a rich animated Original-Design Vehicle card inside [area].
     */
    fun drawVehicleCard(
        canvas: Canvas,
        area: RectF,
        spec: VehicleSpec,
        typeface: Typeface,
        progress: Float,
        t: Float
    ) {
        val enter = DynamicMotionWidgets.easeOutBack((progress / 0.28f).coerceIn(0f, 1f))
        val pad = min(area.width(), area.height()) * 0.03f
        val w = (area.width() - pad * 2f).coerceAtLeast(145f)
        val h = (area.height() - pad * 2f).coerceAtLeast(100f)
        val cx = area.centerX()
        val cy = area.centerY()
        val card = RectF(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f)
        val corner = min(h * 0.12f, 16f)

        canvas.save()
        canvas.scale(0.86f + 0.14f * enter, 0.86f + 0.14f * enter, cx, cy)

        // Elevation shadow
        paint.shader = null
        paint.color = Color.argb(125, 2, 6, 23)
        rect.set(card.left + 4f, card.top + 8f, card.right + 4f, card.bottom + 10f)
        canvas.drawRoundRect(rect, corner, corner, paint)

        canvas.save()
        path.reset()
        path.addRoundRect(card, corner, corner, Path.Direction.CW)
        canvas.clipPath(path)

        // Domain Sky Gradient
        paint.shader = LinearGradient(
            card.left, card.top, card.left, card.bottom,
            intArrayOf(spec.domain.skyTop, spec.domain.skyBot), null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(card, paint)
        paint.shader = null

        val plateH = card.height() * 0.26f
        val stageBot = card.bottom - plateH
        val stageRect = RectF(card.left, card.top + card.height() * 0.18f, card.right, stageBot)

        // Animated Environment Background (Road / Track / Waves / Clouds / Stars)
        drawEnvironment(canvas, stageRect, spec.domain, t)

        // Authentic Vector Vehicle with live motion physics!
        val vehCx = stageRect.centerX() + sin(t * 2.1f) * (stageRect.width() * 0.04f)
        val vehCy = when (spec.domain) {
            Domain.WATER -> stageRect.bottom - stageRect.height() * 0.34f + sin(t * 3.8f) * 3f
            Domain.AIR, Domain.SPACE -> stageRect.centerY() + sin(t * 3.0f) * 5f
            else -> stageRect.bottom - stageRect.height() * 0.22f + sin(t * 14f) * 0.8f
        }
        val vehScale = (min(stageRect.width() * 0.62f, stageRect.height() * 0.90f) / 110f).coerceIn(0.65f, 1.45f)

        canvas.save()
        canvas.translate(vehCx, vehCy)
        canvas.scale(vehScale, vehScale)
        drawVehicleVector(canvas, spec, t)
        canvas.restore()

        // Top domain pill
        val topH = card.height() * 0.18f
        paint.color = Color.argb(180, 2, 6, 23)
        canvas.drawRect(card.left, card.top, card.right, card.top + topH, paint)
        paint.typeface = typeface
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.LEFT
        paint.color = spec.accentHex
        paint.textSize = (card.height() * 0.085f).coerceIn(8.5f, 12f)
        canvas.drawText("● ${spec.domain.labelBn} • অরিজিনাল ডিজাইন", card.left + 10f, card.top + topH * 0.68f, paint)

        // Bottom Nameplate
        paint.color = Color.argb(242, 15, 23, 42)
        canvas.drawRect(card.left, stageBot, card.right, card.bottom, paint)
        paint.color = spec.accentHex
        canvas.drawRect(card.left, stageBot, card.right, stageBot + 2.5f, paint)

        textPaint.typeface = typeface
        textPaint.isFakeBoldText = true
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = Color.WHITE
        textPaint.textSize = (card.height() * 0.115f).coerceIn(10f, 15f)
        val maxW = (card.width() - 16f).coerceAtLeast(80f)
        canvas.drawText(
            TextUtils.ellipsize(spec.titleBn, textPaint, maxW, TextUtils.TruncateAt.END).toString(),
            card.centerX(), stageBot + plateH * 0.45f, textPaint
        )
        textPaint.color = spec.accentHex
        textPaint.textSize = (card.height() * 0.078f).coerceIn(7.5f, 10.5f)
        canvas.drawText(
            TextUtils.ellipsize(spec.subtitleEn, textPaint, maxW, TextUtils.TruncateAt.END).toString(),
            card.centerX(), stageBot + plateH * 0.80f, textPaint
        )

        canvas.restore()

        stroke.color = spec.accentHex
        stroke.strokeWidth = 2.6f
        canvas.drawRoundRect(card, corner, corner, stroke)
        canvas.restore()
    }

    private fun drawEnvironment(canvas: Canvas, r: RectF, domain: Domain, t: Float) {
        when (domain) {
            Domain.LAND -> {
                val roadY = r.bottom - r.height() * 0.24f
                paint.color = 0xFF334155.toInt()
                canvas.drawRect(r.left, roadY, r.right, r.bottom, paint)
                stroke.color = 0xFFFACC15.toInt()
                stroke.strokeWidth = 2.5f
                stroke.pathEffect = DashPathEffect(floatArrayOf(12f, 10f), (t * 95f) % 22f)
                canvas.drawLine(r.left, (roadY + r.bottom) * 0.5f, r.right, (roadY + r.bottom) * 0.5f, stroke)
                stroke.pathEffect = null
            }
            Domain.RAIL -> {
                val trackY = r.bottom - r.height() * 0.22f
                paint.color = 0xFF475569.toInt()
                canvas.drawRect(r.left, trackY, r.right, r.bottom, paint)
                stroke.color = 0xFFE2E8F0.toInt()
                stroke.strokeWidth = 2.5f
                canvas.drawLine(r.left, trackY + 4f, r.right, trackY + 4f, stroke)
                val step = 14f
                val off = (t * 80f) % step
                var sx = r.left - off
                while (sx < r.right + step) {
                    canvas.drawRect(sx, trackY + 5f, sx + 4f, r.bottom - 2f, paint)
                    sx += step
                }
            }
            Domain.WATER -> {
                val wy = r.bottom - r.height() * 0.34f
                paint.color = 0xFF0284C7.toInt()
                canvas.drawRect(r.left, wy, r.right, r.bottom, paint)
                stroke.color = Color.argb(140, 224, 242, 254)
                stroke.strokeWidth = 2f
                for (row in 0..2) {
                    path.reset()
                    val y0 = wy + 6f + row * 9f
                    path.moveTo(r.left, y0)
                    var x = r.left
                    while (x <= r.right + 16f) {
                        path.lineTo(x, y0 + sin((x * 0.08f) + t * 5f + row) * 3f)
                        x += 12f
                    }
                    canvas.drawPath(path, stroke)
                }
            }
            Domain.AIR -> {
                paint.color = Color.argb(140, 255, 255, 255)
                for (i in 0..2) {
                    val cx = r.right - (((t * (28f + i * 10f)) + i * 85f) % (r.width() + 70f)) + 35f
                    val cy = r.top + 14f + i * 18f
                    canvas.drawCircle(cx, cy, 9f, paint)
                    canvas.drawCircle(cx + 10f, cy + 2f, 7f, paint)
                    canvas.drawCircle(cx - 10f, cy + 3f, 6f, paint)
                }
            }
            Domain.SPACE -> {
                paint.color = Color.WHITE
                for (i in 0..14) {
                    val sx = r.left + ((i * 53f) % r.width())
                    val sy = r.top + ((i * 29f + t * 18f) % r.height())
                    val sr = if (i % 3 == 0) 2.2f else 1.2f
                    canvas.drawCircle(sx, sy, sr, paint)
                }
            }
        }
    }

    private fun drawVehicleVector(canvas: Canvas, spec: VehicleSpec, t: Float) {
        val wheelAngle = t * 380f
        when (spec.shape) {
            Shape.RICKSHAW -> {
                // Dhaka colorful hood + seat + passenger footrest + big spoked wheels
                drawSpokedWheel(canvas, -32f, 6f, 15f, wheelAngle)
                drawSpokedWheel(canvas, 32f, 6f, 13f, wheelAngle)
                paint.color = spec.primaryHex
                canvas.drawRoundRect(RectF(-44f, -18f, -10f, 4f), 6f, 6f, paint)
                // Colorful pleated hood canopy
                path.reset()
                path.moveTo(-46f, -16f)
                path.quadTo(-48f, -44f, -8f, -40f)
                path.lineTo(-10f, -14f)
                path.close()
                paint.color = spec.accentHex
                canvas.drawPath(path, paint)
                stroke.color = spec.secondaryHex; stroke.strokeWidth = 3f; canvas.drawPath(path, stroke)
                // Handlebar & chassis frame
                stroke.color = 0xFF0F172A.toInt(); stroke.strokeWidth = 3.2f
                canvas.drawLine(-10f, 2f, 24f, 2f, stroke)
                canvas.drawLine(22f, -20f, 32f, 6f, stroke)
                canvas.drawLine(14f, -22f, 28f, -22f, stroke)
            }
            Shape.CNG_AUTO, Shape.EASYBIKE_TEMPO -> {
                drawWheel(canvas, -30f, 8f, 10f, wheelAngle)
                drawWheel(canvas, 30f, 8f, 10f, wheelAngle)
                // Iconic green CNG body
                paint.color = spec.primaryHex
                canvas.drawRoundRect(RectF(-44f, -18f, 42f, 8f), 10f, 10f, paint)
                // Yellow rounded canopy roof
                paint.color = spec.accentHex
                path.reset()
                path.moveTo(-42f, -18f)
                path.quadTo(0f, -42f, 36f, -18f)
                path.close()
                canvas.drawPath(path, paint)
                // Open side cab & driver grille
                paint.color = 0xFF0F172A.toInt()
                canvas.drawRoundRect(RectF(-28f, -26f, 16f, -6f), 4f, 4f, paint)
                // Headlight beam glow
                paint.color = 0xFFFFF59D.toInt()
                canvas.drawCircle(42f, -6f, 4.5f, paint)
            }
            Shape.VAN_CART -> {
                drawSpokedWheel(canvas, -28f, 8f, 13f, wheelAngle)
                drawSpokedWheel(canvas, 32f, 8f, 11f, wheelAngle)
                paint.color = spec.primaryHex
                canvas.drawRect(RectF(-46f, -8f, 20f, 2f), paint)
                stroke.color = 0xFF0F172A.toInt(); stroke.strokeWidth = 3f
                canvas.drawLine(18f, -2f, 32f, 8f, stroke)
                canvas.drawLine(18f, -22f, 30f, -22f, stroke)
                // Cargo sacks
                paint.color = spec.accentHex
                canvas.drawRoundRect(RectF(-40f, -22f, -16f, -8f), 5f, 5f, paint)
                canvas.drawRoundRect(RectF(-14f, -18f, 8f, -8f), 5f, 5f, paint)
            }
            Shape.BICYCLE_MOTO, Shape.SCOOTER_EBIKE -> {
                drawSpokedWheel(canvas, -30f, 6f, 14f, wheelAngle)
                drawSpokedWheel(canvas, 30f, 6f, 14f, wheelAngle)
                paint.color = spec.primaryHex
                canvas.drawRoundRect(RectF(-24f, -18f, 20f, 0f), 8f, 8f, paint)
                stroke.color = 0xFFE2E8F0.toInt(); stroke.strokeWidth = 3f
                canvas.drawLine(18f, -16f, 30f, 6f, stroke)
                canvas.drawLine(12f, -24f, 24f, -24f, stroke)
                paint.color = 0xFFFEF08A.toInt()
                canvas.drawCircle(24f, -14f, 4f, paint)
            }
            Shape.CAR_SUV, Shape.TAXI_MICRO -> {
                drawWheel(canvas, -30f, 8f, 11f, wheelAngle)
                drawWheel(canvas, 30f, 8f, 11f, wheelAngle)
                paint.color = spec.primaryHex
                canvas.drawRoundRect(RectF(-48f, -12f, 48f, 8f), 8f, 8f, paint)
                // Sleek greenhouse cabin
                path.reset()
                path.moveTo(-34f, -12f); path.lineTo(-22f, -30f); path.lineTo(22f, -30f); path.lineTo(36f, -12f); path.close()
                paint.color = spec.primaryHex; canvas.drawPath(path, paint)
                paint.color = 0xFFBAE6FD.toInt()
                canvas.drawRoundRect(RectF(-20f, -26f, 18f, -14f), 4f, 4f, paint)
                if (spec.shape == Shape.TAXI_MICRO) {
                    paint.color = 0xFF0F172A.toInt()
                    canvas.drawRect(-8f, -35f, 8f, -30f, paint)
                }
                paint.color = 0xFFFEF08A.toInt(); canvas.drawCircle(46f, -3f, 4f, paint)
            }
            Shape.BUS_DOUBLE -> {
                drawWheel(canvas, -34f, 10f, 10f, wheelAngle)
                drawWheel(canvas, 32f, 10f, 10f, wheelAngle)
                paint.color = spec.primaryHex
                canvas.drawRoundRect(RectF(-56f, -42f, 54f, 10f), 8f, 8f, paint)
                // Upper & lower deck windows
                paint.color = 0xFFE0F2FE.toInt()
                for (i in 0..4) {
                    canvas.drawRoundRect(RectF(-48f + i * 20f, -36f, -32f + i * 20f, -24f), 3f, 3f, paint)
                    canvas.drawRoundRect(RectF(-48f + i * 20f, -18f, -32f + i * 20f, -6f), 3f, 3f, paint)
                }
                paint.color = spec.accentHex
                canvas.drawRect(-56f, -22f, 54f, -19f, paint)
            }
            Shape.TRUCK_PICKUP, Shape.TANKER_CONTAINER -> {
                drawWheel(canvas, -34f, 10f, 11f, wheelAngle)
                drawWheel(canvas, 34f, 10f, 11f, wheelAngle)
                // Cab
                paint.color = spec.secondaryHex
                canvas.drawRoundRect(RectF(18f, -28f, 52f, 10f), 6f, 6f, paint)
                paint.color = 0xFFBAE6FD.toInt()
                canvas.drawRect(30f, -24f, 48f, -10f, paint)
                // Cargo box or cylindrical tanker
                paint.color = spec.primaryHex
                if (spec.shape == Shape.TANKER_CONTAINER) {
                    canvas.drawRoundRect(RectF(-56f, -30f, 14f, 2f), 14f, 14f, paint)
                } else {
                    canvas.drawRoundRect(RectF(-56f, -34f, 14f, 2f), 5f, 5f, paint)
                    paint.color = spec.accentHex
                    canvas.drawRect(-56f, -18f, 14f, -12f, paint)
                }
            }
            Shape.AMBULANCE -> {
                drawWheel(canvas, -30f, 8f, 10f, wheelAngle)
                drawWheel(canvas, 30f, 8f, 10f, wheelAngle)
                paint.color = Color.WHITE
                canvas.drawRoundRect(RectF(-48f, -28f, 48f, 8f), 8f, 8f, paint)
                // Red medical stripe & cross
                paint.color = 0xFFDC2626.toInt()
                canvas.drawRect(-48f, -4f, 48f, 2f, paint)
                canvas.drawRect(-18f, -22f, -12f, -6f, paint)
                canvas.drawRect(-23f, -17f, -7f, -11f, paint)
                // Flashing emergency siren strobe
                paint.color = if (sin(t * 14f) > 0f) 0xFFEF4444.toInt() else 0xFF38BDF8.toInt()
                canvas.drawCircle(12f, -32f, 5f, paint)
            }
            Shape.FIRE_TRUCK -> {
                drawWheel(canvas, -34f, 10f, 10f, wheelAngle)
                drawWheel(canvas, 34f, 10f, 10f, wheelAngle)
                paint.color = spec.primaryHex
                canvas.drawRoundRect(RectF(-54f, -28f, 52f, 10f), 6f, 6f, paint)
                // Extendable aerial ladder
                stroke.color = 0xFFE2E8F0.toInt(); stroke.strokeWidth = 3f
                canvas.drawLine(-46f, -32f, 24f, -44f, stroke)
                canvas.drawLine(-46f, -28f, 24f, -40f, stroke)
                paint.color = if (sin(t * 14f) > 0f) 0xFF38BDF8.toInt() else 0xFFFACC15.toInt()
                canvas.drawCircle(40f, -32f, 5f, paint)
            }
            Shape.CONSTRUCTION -> {
                drawWheel(canvas, -28f, 6f, 16f, wheelAngle)
                drawWheel(canvas, 22f, 10f, 10f, wheelAngle)
                paint.color = spec.primaryHex
                canvas.drawRoundRect(RectF(-38f, -26f, 18f, 4f), 6f, 6f, paint)
                // Excavator/Crane arm
                stroke.color = spec.accentHex; stroke.strokeWidth = 6f
                canvas.drawLine(14f, -16f, 38f, -38f, stroke)
                canvas.drawLine(38f, -38f, 52f, -16f, stroke)
                paint.color = 0xFF0F172A.toInt()
                canvas.drawCircle(52f, -12f, 6f, paint)
            }
            Shape.ANIMAL_CART -> {
                drawSpokedWheel(canvas, -20f, 6f, 18f, wheelAngle * 0.6f)
                paint.color = spec.primaryHex
                canvas.drawRoundRect(RectF(-46f, -14f, 18f, 2f), 5f, 5f, paint)
                // Bamboo hood
                paint.color = spec.accentHex
                canvas.drawArc(RectF(-44f, -34f, 4f, 2f), 180f, 180f, true, paint)
                stroke.color = spec.secondaryHex; stroke.strokeWidth = 3f
                canvas.drawLine(18f, -4f, 54f, -6f, stroke)
            }
            Shape.TRAIN_METRO -> {
                // Sleek Dhaka MRT Metro / Express Train
                paint.color = spec.secondaryHex
                canvas.drawRoundRect(RectF(-60f, -28f, 58f, 8f), 10f, 10f, paint)
                paint.color = spec.primaryHex
                canvas.drawRect(-60f, -10f, 58f, 0f, paint)
                paint.color = spec.accentHex
                canvas.drawRect(-60f, 0f, 58f, 4f, paint)
                paint.color = 0xFF0F172A.toInt()
                for (i in 0..3) {
                    canvas.drawRoundRect(RectF(-48f + i * 26f, -22f, -28f + i * 26f, -12f), 3f, 3f, paint)
                }
                // Bogie wheels
                drawWheel(canvas, -36f, 10f, 6f, wheelAngle)
                drawWheel(canvas, 36f, 10f, 6f, wheelAngle)
            }
            Shape.BOAT_TRADITIONAL, Shape.RAFT -> {
                // Curved Bengal wooden boat with bamboo canopy
                path.reset()
                path.moveTo(-54f, -8f); path.quadTo(0f, 22f, 54f, -8f); path.lineTo(42f, 2f); path.lineTo(-42f, 2f); path.close()
                paint.color = spec.primaryHex; canvas.drawPath(path, paint)
                if (spec.shape == Shape.BOAT_TRADITIONAL) {
                    paint.color = spec.accentHex
                    canvas.drawArc(RectF(-26f, -26f, 24f, 4f), 180f, 180f, true, paint)
                }
            }
            Shape.SPEEDBOAT_TRAWLER, Shape.JET_SKI -> {
                path.reset()
                path.moveTo(-46f, -4f); path.lineTo(48f, -10f); path.lineTo(36f, 8f); path.lineTo(-42f, 8f); path.close()
                paint.color = spec.primaryHex; canvas.drawPath(path, paint)
                paint.color = 0xFF0F172A.toInt()
                canvas.drawRoundRect(RectF(-16f, -20f, 16f, -4f), 4f, 4f, paint)
                // White wake foam
                paint.color = Color.argb(190, 255, 255, 255)
                canvas.drawCircle(-52f - (t * 25f) % 14f, 6f, 5f, paint)
            }
            Shape.LAUNCH_FERRY, Shape.SHIP_CARGO -> {
                // Multi-deck Sadarghat Launch / Cargo Ship
                paint.color = spec.secondaryHex
                canvas.drawRoundRect(RectF(-56f, -8f, 56f, 12f), 8f, 8f, paint)
                paint.color = spec.primaryHex
                canvas.drawRect(-42f, -26f, 42f, -8f, paint)
                canvas.drawRect(-28f, -40f, 24f, -26f, paint)
                paint.color = spec.accentHex
                canvas.drawRect(-10f, -52f, 4f, -40f, paint)
            }
            Shape.YACHT_SAIL -> {
                paint.color = spec.primaryHex
                path.reset(); path.moveTo(-46f, -2f); path.lineTo(48f, -4f); path.lineTo(32f, 10f); path.lineTo(-34f, 10f); path.close()
                canvas.drawPath(path, paint)
                // White billowing triangular sail
                path.reset(); path.moveTo(-2f, -4f); path.lineTo(-2f, -52f); path.quadTo(30f, -28f, 28f, -6f); path.close()
                paint.color = spec.secondaryHex; canvas.drawPath(path, paint)
            }
            Shape.SUBMARINE_WARSHIP -> {
                paint.color = spec.primaryHex
                canvas.drawRoundRect(RectF(-54f, -10f, 54f, 12f), 14f, 14f, paint)
                canvas.drawRect(-12f, -24f, 12f, -10f, paint)
                stroke.color = spec.accentHex; stroke.strokeWidth = 3f
                canvas.drawLine(0f, -24f, 0f, -38f, stroke)
                canvas.drawLine(0f, -38f, 8f, -38f, stroke)
            }
            Shape.AEROPLANE, Shape.FIGHTER_JET, Shape.SEAPLANE -> {
                // Fuselage
                paint.color = spec.primaryHex
                canvas.drawRoundRect(RectF(-56f, -10f, 54f, 10f), 12f, 12f, paint)
                // Tail fin
                path.reset(); path.moveTo(-54f, -8f); path.lineTo(-64f, -34f); path.lineTo(-34f, -8f); path.close()
                paint.color = spec.secondaryHex; canvas.drawPath(path, paint)
                // Wing
                path.reset(); path.moveTo(-14f, 0f); path.lineTo(-28f, 26f); path.lineTo(8f, 26f); path.lineTo(18f, 0f); path.close()
                paint.color = spec.accentHex; canvas.drawPath(path, paint)
                if (spec.shape == Shape.FIGHTER_JET) {
                    val flame = 16f + sin(t * 28f) * 8f
                    paint.color = 0xFFF97316.toInt()
                    canvas.drawOval(RectF(-56f - flame, -6f, -52f, 6f), paint)
                }
            }
            Shape.HELICOPTER -> {
                paint.color = spec.primaryHex
                canvas.drawRoundRect(RectF(-26f, -18f, 34f, 14f), 16f, 16f, paint)
                canvas.drawRect(-60f, -8f, -22f, 0f, paint)
                // Spinning main rotor blades
                val bladeW = 54f * (0.45f + 0.55f * abs(cos(t * 26f)))
                stroke.color = 0xFFE2E8F0.toInt(); stroke.strokeWidth = 4f
                canvas.drawLine(0f, -18f, 0f, -28f, stroke)
                canvas.drawLine(-bladeW, -28f, bladeW, -28f, stroke)
                // Landing skids
                canvas.drawLine(-16f, 20f, 26f, 20f, stroke)
            }
            Shape.HOT_AIR_BALLOON -> {
                paint.color = spec.primaryHex
                canvas.drawCircle(0f, -18f, 28f, paint)
                paint.color = spec.accentHex
                canvas.drawOval(RectF(-14f, -45f, 14f, 9f), paint)
                stroke.color = 0xFFE2E8F0.toInt(); stroke.strokeWidth = 1.6f
                canvas.drawLine(-8f, 8f, -6f, 22f, stroke); canvas.drawLine(8f, 8f, 6f, 22f, stroke)
                paint.color = 0xFF92400E.toInt()
                canvas.drawRoundRect(RectF(-10f, 22f, 10f, 34f), 3f, 3f, paint)
            }
            Shape.GLIDER_PARA -> {
                paint.color = spec.primaryHex
                canvas.drawArc(RectF(-44f, -38f, 44f, 10f), 180f, 180f, true, paint)
                stroke.color = Color.WHITE; stroke.strokeWidth = 1.5f
                canvas.drawLine(-34f, -14f, 0f, 20f, stroke); canvas.drawLine(34f, -14f, 0f, 20f, stroke)
                paint.color = spec.accentHex; canvas.drawCircle(0f, 22f, 6f, paint)
            }
            Shape.DRONE -> {
                paint.color = spec.primaryHex
                canvas.drawRoundRect(RectF(-18f, -6f, 18f, 8f), 6f, 6f, paint)
                stroke.color = spec.secondaryHex; stroke.strokeWidth = 4f
                canvas.drawLine(-42f, 0f, 42f, 0f, stroke)
                val pw = 16f * (0.35f + 0.65f * abs(cos(t * 28f)))
                stroke.color = spec.accentHex; stroke.strokeWidth = 3f
                canvas.drawLine(-42f - pw, -8f, -42f + pw, -8f, stroke)
                canvas.drawLine(42f - pw, -8f, 42f + pw, -8f, stroke)
                paint.color = 0xFF22D3EE.toInt(); canvas.drawCircle(0f, 6f, 4f, paint)
            }
            Shape.ROCKET_SPACE -> {
                // Vertical rocket with animated exhaust flame
                paint.color = spec.primaryHex
                canvas.drawRoundRect(RectF(-14f, -28f, 14f, 20f), 10f, 10f, paint)
                path.reset(); path.moveTo(-14f, -20f); path.lineTo(0f, -52f); path.lineTo(14f, -20f); path.close()
                paint.color = spec.secondaryHex; canvas.drawPath(path, paint)
                // Side fins
                path.reset(); path.moveTo(-14f, 4f); path.lineTo(-28f, 22f); path.lineTo(-14f, 20f); path.close()
                canvas.drawPath(path, paint)
                path.reset(); path.moveTo(14f, 4f); path.lineTo(28f, 22f); path.lineTo(14f, 20f); path.close()
                canvas.drawPath(path, paint)
                // Thruster flame
                val fh = 20f + sin(t * 30f) * 10f
                paint.color = 0xFFF97316.toInt()
                path.reset(); path.moveTo(-10f, 20f); path.lineTo(0f, 20f + fh); path.lineTo(10f, 20f); path.close()
                canvas.drawPath(path, paint)
            }
        }
    }

    private fun drawWheel(canvas: Canvas, cx: Float, cy: Float, r: Float, angle: Float) {
        paint.color = 0xFF0F172A.toInt()
        canvas.drawCircle(cx, cy, r, paint)
        paint.color = 0xFFCBD5E1.toInt()
        canvas.drawCircle(cx, cy, r * 0.48f, paint)
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(angle)
        stroke.color = 0xFF475569.toInt(); stroke.strokeWidth = 2f
        canvas.drawLine(-r * 0.4f, 0f, r * 0.4f, 0f, stroke)
        canvas.restore()
    }

    private fun drawSpokedWheel(canvas: Canvas, cx: Float, cy: Float, r: Float, angle: Float) {
        stroke.color = 0xFF0F172A.toInt(); stroke.strokeWidth = 3.2f
        canvas.drawCircle(cx, cy, r, stroke)
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(angle)
        stroke.color = 0xFFE2E8F0.toInt(); stroke.strokeWidth = 1.4f
        for (i in 0..3) {
            canvas.rotate(45f)
            canvas.drawLine(-r * 0.85f, 0f, r * 0.85f, 0f, stroke)
        }
        canvas.restore()
    }
}
