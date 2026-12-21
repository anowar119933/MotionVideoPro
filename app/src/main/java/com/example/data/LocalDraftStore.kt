package com.example.data

import android.content.Context
import org.json.JSONArray

class LocalDraftStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("motionvideo_pro_local_store", Context.MODE_PRIVATE)

    fun saveScript(script: String) {
        prefs.edit().putString(KEY_SCRIPT, script).apply()
    }

    fun loadScript(): String = prefs.getString(KEY_SCRIPT, "") ?: ""

    fun saveSlides(slides: List<MotionSlide>) {
        val arr = JSONArray()
        slides.forEach { arr.put(it.toJson()) }
        prefs.edit().putString(KEY_SLIDES, arr.toString()).apply()
    }

    fun loadSlides(): List<MotionSlide> {
        val raw = prefs.getString(KEY_SLIDES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    add(MotionSlide.fromJson(arr.getJSONObject(i)))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveAspectRatio(mode: AspectRatioMode) {
        prefs.edit().putString(KEY_ASPECT, mode.name).apply()
    }

    fun loadAspectRatio(): AspectRatioMode {
        val raw = prefs.getString(KEY_ASPECT, null) ?: return AspectRatioMode.PORTRAIT_9_16
        return runCatching { AspectRatioMode.valueOf(raw) }
            .getOrDefault(AspectRatioMode.PORTRAIT_9_16)
    }

    fun saveCharactersEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_CHARACTERS_ENABLED, enabled).apply()
    }

    fun loadCharactersEnabled(): Boolean = prefs.getBoolean(KEY_CHARACTERS_ENABLED, false)

    fun saveDualSocialCtaEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DUAL_SOCIAL_CTA, enabled).apply()
    }

    fun loadDualSocialCtaEnabled(): Boolean = prefs.getBoolean(KEY_DUAL_SOCIAL_CTA, true)

    fun saveDesignGraphicsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DESIGN_GRAPHICS, enabled).apply()
    }

    fun loadDesignGraphicsEnabled(): Boolean = prefs.getBoolean(KEY_DESIGN_GRAPHICS, true)

    fun saveCreatorDeskHostEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_CREATOR_DESK_HOST, enabled).apply()
    }

    fun loadCreatorDeskHostEnabled(): Boolean = prefs.getBoolean(KEY_CREATOR_DESK_HOST, true)

    fun saveSfxEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SFX_ENABLED, enabled).apply()
    }

    fun loadSfxEnabled(): Boolean = prefs.getBoolean(KEY_SFX_ENABLED, true)

    fun saveSfxVolume(vol: Float) {
        prefs.edit().putFloat(KEY_SFX_VOLUME, vol.coerceIn(0f, 1f)).apply()
    }

    fun loadSfxVolume(): Float = prefs.getFloat(KEY_SFX_VOLUME, 0.75f).coerceIn(0f, 1f)

    fun saveExportFps(fps: Int) {
        prefs.edit().putInt(KEY_EXPORT_FPS, if (fps >= 60) 60 else 30).apply()
    }

    fun loadExportFps(): Int = prefs.getInt(KEY_EXPORT_FPS, 30)

    fun saveExportIncludeAudio(include: Boolean) {
        prefs.edit().putBoolean(KEY_EXPORT_INCLUDE_AUDIO, include).apply()
    }

    fun loadExportIncludeAudio(): Boolean = prefs.getBoolean(KEY_EXPORT_INCLUDE_AUDIO, false)

    fun saveExportQuality(quality: ExportQuality) {
        prefs.edit().putString(KEY_EXPORT_QUALITY, quality.name).apply()
    }

    fun loadExportQuality(): ExportQuality {
        val raw = prefs.getString(KEY_EXPORT_QUALITY, null) ?: return ExportQuality.FAST_HD
        return runCatching { ExportQuality.valueOf(raw) }.getOrDefault(ExportQuality.FAST_HD)
    }

    fun saveExportCodec(codec: ExportCodec) {
        prefs.edit().putString(KEY_EXPORT_CODEC, codec.name).apply()
    }

    fun loadExportCodec(): ExportCodec {
        val raw = prefs.getString(KEY_EXPORT_CODEC, null) ?: return ExportCodec.H264_AVC
        return runCatching { ExportCodec.valueOf(raw) }.getOrDefault(ExportCodec.H264_AVC)
    }

    fun saveBrandName(name: String) {
        prefs.edit().putString(KEY_BRAND_NAME, name).apply()
    }

    fun loadBrandName(): String =
        prefs.getString(KEY_BRAND_NAME, DEFAULT_BRAND_NAME) ?: DEFAULT_BRAND_NAME

    fun saveBrandPhone(phone: String) {
        prefs.edit().putString(KEY_BRAND_PHONE, phone).apply()
    }

    fun loadBrandPhone(): String =
        prefs.getString(KEY_BRAND_PHONE, DEFAULT_BRAND_PHONE) ?: DEFAULT_BRAND_PHONE

    fun saveStudioWallLogoEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_STUDIO_WALL_LOGO, enabled).apply()
    }

    fun loadStudioWallLogoEnabled(): Boolean =
        prefs.getBoolean(KEY_SHOW_STUDIO_WALL_LOGO, true)

    fun clearAll() {
        val keepName = loadBrandName()
        val keepPhone = loadBrandPhone()
        val keepWallLogo = loadStudioWallLogoEnabled()
        prefs.edit().clear()
            .putString(KEY_BRAND_NAME, keepName)
            .putString(KEY_BRAND_PHONE, keepPhone)
            .putBoolean(KEY_SHOW_STUDIO_WALL_LOGO, keepWallLogo)
            .commit()
    }

    companion object {
        private const val KEY_SCRIPT = "draft_script"
        private const val KEY_SLIDES = "draft_slides"
        private const val KEY_ASPECT = "aspect_ratio"
        private const val KEY_CHARACTERS_ENABLED = "characters_enabled_v3_off"
        private const val KEY_DUAL_SOCIAL_CTA = "dual_social_cta_enabled"
        private const val KEY_DESIGN_GRAPHICS = "design_graphics_enabled"
        private const val KEY_CREATOR_DESK_HOST = "creator_desk_host_enabled"
        private const val KEY_SFX_ENABLED = "sfx_enabled"
        private const val KEY_SFX_VOLUME = "sfx_volume"
        private const val KEY_EXPORT_FPS = "export_fps"
        private const val KEY_EXPORT_INCLUDE_AUDIO = "export_include_audio_v1"
        private const val KEY_EXPORT_QUALITY = "export_quality_v1"
        private const val KEY_EXPORT_CODEC = "export_codec_v1"
        private const val KEY_BRAND_NAME = "studio_brand_name_v1"
        private const val KEY_BRAND_PHONE = "studio_brand_phone_v1"
        private const val KEY_SHOW_STUDIO_WALL_LOGO = "show_studio_wall_logo_v1"
        const val DEFAULT_BRAND_NAME = "মো: আনোয়ার বকসী"
        const val DEFAULT_BRAND_PHONE = "01601188166"
    }
}
