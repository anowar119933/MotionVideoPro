package com.example.data

import android.content.Context
import org.json.JSONArray
import java.io.File

class LocalDraftStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext
        .getSharedPreferences("motionvideo_pro_local_store", Context.MODE_PRIVATE)
    private val scriptFile: File
        get() = File(appContext.filesDir, SCRIPT_FILE_NAME)
    private val slidesFile: File
        get() = File(appContext.filesDir, SLIDES_FILE_NAME)

    fun saveScript(script: String) {
        runCatching {
            val target = scriptFile
            val tmp = File(appContext.filesDir, "$SCRIPT_FILE_NAME.tmp")
            tmp.writeText(script, Charsets.UTF_8)
            if (tmp.exists()) {
                if (target.exists()) target.delete()
                if (!tmp.renameTo(target)) {
                    target.writeText(script, Charsets.UTF_8)
                    tmp.delete()
                }
            }
            // Clear legacy copy once safely persisted to file so SharedPreferences stays tiny
            if (prefs.contains(KEY_SCRIPT)) {
                prefs.edit().remove(KEY_SCRIPT).apply()
            }
        }.onFailure {
            // Safe fallback if file write unexpectedly fails
            prefs.edit().putString(KEY_SCRIPT, script).apply()
        }
    }

    fun loadScript(): String {
        val file = scriptFile
        if (file.exists()) {
            val text = runCatching { file.readText(Charsets.UTF_8) }.getOrNull()
            if (text != null) return text
        }
        return prefs.getString(KEY_SCRIPT, "") ?: ""
    }

    fun saveSlides(slides: List<MotionSlide>) {
        val arr = JSONArray()
        slides.forEach { arr.put(it.toJson()) }
        val payload = arr.toString()
        runCatching {
            val target = slidesFile
            val tmp = File(appContext.filesDir, "$SLIDES_FILE_NAME.tmp")
            tmp.writeText(payload, Charsets.UTF_8)
            if (target.exists()) target.delete()
            if (!tmp.renameTo(target)) {
                target.writeText(payload, Charsets.UTF_8)
                tmp.delete()
            }
            if (prefs.contains(KEY_SLIDES)) {
                prefs.edit().remove(KEY_SLIDES).apply()
            }
        }.onFailure {
            prefs.edit().putString(KEY_SLIDES, payload).apply()
        }
    }

    fun loadSlides(): List<MotionSlide> {
        val raw = if (slidesFile.exists()) {
            runCatching { slidesFile.readText(Charsets.UTF_8) }.getOrNull()
        } else {
            null
        } ?: prefs.getString(KEY_SLIDES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    add(MotionSlide.fromJson(arr.getJSONObject(i)))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun savePersistedAudioMeta(filePath: String, displayName: String, originalUri: String = "") {
        prefs.edit()
            .putString(KEY_AUDIO_PATH, filePath)
            .putString(KEY_AUDIO_NAME, displayName)
            .putString(KEY_AUDIO_URI, originalUri)
            .apply()
    }

    fun loadPersistedAudioPath(): String = prefs.getString(KEY_AUDIO_PATH, "") ?: ""

    fun loadPersistedAudioName(): String = prefs.getString(KEY_AUDIO_NAME, "") ?: ""

    fun loadPersistedAudioUri(): String = prefs.getString(KEY_AUDIO_URI, "") ?: ""

    fun clearPersistedAudioMeta() {
        prefs.edit()
            .remove(KEY_AUDIO_PATH)
            .remove(KEY_AUDIO_NAME)
            .remove(KEY_AUDIO_URI)
            .apply()
    }

    fun saveActiveProjectMeta(id: String, name: String) {
        prefs.edit()
            .putString(KEY_ACTIVE_PROJECT_ID, id)
            .putString(KEY_ACTIVE_PROJECT_NAME, name)
            .apply()
    }

    fun loadActiveProjectId(): String = prefs.getString(KEY_ACTIVE_PROJECT_ID, "") ?: ""

    fun loadActiveProjectName(): String = prefs.getString(KEY_ACTIVE_PROJECT_NAME, "") ?: ""

    fun clearActiveProjectMeta() {
        prefs.edit()
            .remove(KEY_ACTIVE_PROJECT_ID)
            .remove(KEY_ACTIVE_PROJECT_NAME)
            .apply()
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

    fun loadCharactersEnabled(): Boolean = prefs.getBoolean(KEY_CHARACTERS_ENABLED, true)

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

    fun saveLiveBdMapEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LIVE_BD_MAP, enabled).apply()
    }

    fun loadLiveBdMapEnabled(): Boolean = prefs.getBoolean(KEY_LIVE_BD_MAP, true)

    fun saveSfxEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SFX_ENABLED, enabled).apply()
    }

    fun loadSfxEnabled(): Boolean = prefs.getBoolean(KEY_SFX_ENABLED, true)

    fun saveSfxVolume(vol: Float) {
        prefs.edit().putFloat(KEY_SFX_VOLUME, vol.coerceIn(0f, 1.5f)).apply()
    }

    fun loadSfxVolume(): Float = prefs.getFloat(KEY_SFX_VOLUME, 0.80f).coerceIn(0f, 1.5f)

    fun saveVoiceVolume(vol: Float) {
        prefs.edit().putFloat(KEY_VOICE_VOLUME, vol.coerceIn(0f, 3.0f)).apply()
    }

    fun loadVoiceVolume(): Float = prefs.getFloat(KEY_VOICE_VOLUME, 1.0f).coerceIn(0f, 3.0f)

    fun saveAutoBoostVoice(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_BOOST_VOICE, enabled).apply()
    }

    fun loadAutoBoostVoice(): Boolean = prefs.getBoolean(KEY_AUTO_BOOST_VOICE, true)

    fun saveBgmEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BGM_ENABLED, enabled).apply()
    }

    fun loadBgmEnabled(): Boolean = prefs.getBoolean(KEY_BGM_ENABLED, true)

    fun saveBgmVolume(vol: Float) {
        prefs.edit().putFloat(KEY_BGM_VOLUME, vol.coerceIn(0f, 1.5f)).apply()
    }

    fun loadBgmVolume(): Float = prefs.getFloat(KEY_BGM_VOLUME, 0.55f).coerceIn(0f, 1.5f)

    fun saveAutoDuckingEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_DUCKING, enabled).apply()
    }

    fun loadAutoDuckingEnabled(): Boolean = prefs.getBoolean(KEY_AUTO_DUCKING, true)

    fun saveDuckDepth(depth: Float) {
        prefs.edit().putFloat(KEY_DUCK_DEPTH, depth.coerceIn(0.08f, 0.60f)).apply()
    }

    fun loadDuckDepth(): Float = prefs.getFloat(KEY_DUCK_DEPTH, 0.24f).coerceIn(0.08f, 0.60f)

    fun saveExportFps(fps: Int) {
        val safeFps = when {
            fps >= 60 -> 60
            fps <= 24 -> 24
            else -> 30
        }
        prefs.edit().putInt(KEY_EXPORT_FPS, safeFps).apply()
    }

    fun loadExportFps(): Int = prefs.getInt(KEY_EXPORT_FPS, 24)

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

    fun loadBrandName(): String {
        val saved = prefs.getString(KEY_BRAND_NAME, DEFAULT_BRAND_NAME)?.trim().orEmpty()
        val lower = saved.lowercase()
        return if (
            saved.isBlank() ||
            saved.contains("ক্যাশফ্লো") ||
            lower.contains("cashflow") ||
            saved.contains("আনোয়ার") ||
            saved.contains("আনোয়ার") ||
            saved.contains("বকসি") ||
            saved.contains("বকসী")
        ) {
            DEFAULT_BRAND_NAME
        } else {
            saved
        }
    }

    fun saveBrandPhone(phone: String) {
        prefs.edit().putString(KEY_BRAND_PHONE, phone).apply()
    }

    fun loadBrandPhone(): String =
        prefs.getString(KEY_BRAND_PHONE, DEFAULT_BRAND_PHONE) ?: DEFAULT_BRAND_PHONE

    fun saveStudioWallLogoEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_STUDIO_WALL_LOGO, enabled).apply()
    }

    fun loadStudioWallLogoEnabled(): Boolean = false

    fun saveCashflowCornerLogoEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_CASHFLOW_CORNER_LOGO, false).apply()
    }

    fun loadCashflowCornerLogoEnabled(): Boolean = false

    fun savePromoteApp(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PROMOTE_APP, enabled).apply()
    }

    fun loadPromoteApp(): Boolean =
        prefs.getBoolean(KEY_PROMOTE_APP, false)

    fun savePhpStudioMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PHP_STUDIO_MODE, enabled).apply()
    }

    fun loadPhpStudioMode(): Boolean =
        prefs.getBoolean(KEY_PHP_STUDIO_MODE, true)

    fun savePhpStudioTheme(themeKey: String) {
        prefs.edit().putString(KEY_PHP_STUDIO_THEME, themeKey).apply()
    }

    fun loadPhpStudioTheme(): String =
        prefs.getString(KEY_PHP_STUDIO_THEME, "gold_dark") ?: "gold_dark"

    fun clearAll() {
        val keepName = loadBrandName()
        val keepPhone = loadBrandPhone()
        val keepWallLogo = loadStudioWallLogoEnabled()
        val keepCornerLogo = loadCashflowCornerLogoEnabled()
        runCatching {
            if (scriptFile.exists()) scriptFile.delete()
            File(appContext.filesDir, "$SCRIPT_FILE_NAME.tmp").delete()
            if (slidesFile.exists()) slidesFile.delete()
            File(appContext.filesDir, "$SLIDES_FILE_NAME.tmp").delete()
        }
        prefs.edit().clear()
            .putString(KEY_BRAND_NAME, keepName)
            .putString(KEY_BRAND_PHONE, keepPhone)
            .putBoolean(KEY_SHOW_STUDIO_WALL_LOGO, keepWallLogo)
            .putBoolean(KEY_SHOW_CASHFLOW_CORNER_LOGO, keepCornerLogo)
            .commit()
    }

    companion object {
        private const val SCRIPT_FILE_NAME = "draft_script.txt"
        private const val SLIDES_FILE_NAME = "draft_slides.json"
        private const val KEY_AUDIO_PATH = "persisted_audio_path_v1"
        private const val KEY_AUDIO_NAME = "persisted_audio_name_v1"
        private const val KEY_AUDIO_URI = "persisted_audio_uri_v1"
        private const val KEY_ACTIVE_PROJECT_ID = "active_project_id_v1"
        private const val KEY_ACTIVE_PROJECT_NAME = "active_project_name_v1"
        private const val KEY_SCRIPT = "draft_script"
        private const val KEY_SLIDES = "draft_slides"
        private const val KEY_ASPECT = "aspect_ratio"
        private const val KEY_CHARACTERS_ENABLED = "characters_enabled_v5_restored"
        private const val KEY_DUAL_SOCIAL_CTA = "dual_social_cta_enabled"
        private const val KEY_DESIGN_GRAPHICS = "design_graphics_enabled"
        private const val KEY_CREATOR_DESK_HOST = "creator_desk_host_enabled"
        private const val KEY_LIVE_BD_MAP = "live_bd_map_enabled_v1"
        private const val KEY_SFX_ENABLED = "sfx_enabled"
        private const val KEY_SFX_VOLUME = "sfx_volume"
        private const val KEY_VOICE_VOLUME = "voice_volume_v1"
        private const val KEY_AUTO_BOOST_VOICE = "auto_boost_voice_v1"
        private const val KEY_BGM_ENABLED = "bgm_enabled_v1"
        private const val KEY_BGM_VOLUME = "bgm_volume_v1"
        private const val KEY_AUTO_DUCKING = "auto_ducking_v1"
        private const val KEY_DUCK_DEPTH = "duck_depth_v1"
        private const val KEY_EXPORT_FPS = "export_fps"
        private const val KEY_EXPORT_INCLUDE_AUDIO = "export_include_audio_v1"
        private const val KEY_EXPORT_QUALITY = "export_quality_v1"
        private const val KEY_EXPORT_CODEC = "export_codec_v1"
        private const val KEY_BRAND_NAME = "studio_brand_name_v1"
        private const val KEY_BRAND_PHONE = "studio_brand_phone_v1"
        private const val KEY_SHOW_STUDIO_WALL_LOGO = "show_studio_wall_logo_v1"
        private const val KEY_SHOW_CASHFLOW_CORNER_LOGO = "show_cashflow_corner_logo_v1"
        private const val KEY_PROMOTE_APP = "promote_app_v1"
        private const val KEY_PHP_STUDIO_MODE = "php_studio_mode_v1"
        private const val KEY_PHP_STUDIO_THEME = "php_studio_theme_v1"
        const val DEFAULT_BRAND_NAME = ""
        const val DEFAULT_BRAND_PHONE = "01601188166"
    }
}
