package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class SavedProjectSummary(
    val id: String,
    val name: String,
    val updatedAtMs: Long,
    val slideCount: Int,
    val aspectRatio: AspectRatioMode,
    val hasAudio: Boolean,
    val audioFileName: String
)

data class SavedProjectData(
    val id: String,
    val name: String,
    val updatedAtMs: Long,
    val scriptText: String,
    val slides: List<MotionSlide>,
    val aspectRatio: AspectRatioMode,
    val showCharacters: Boolean,
    val showDualSocialCta: Boolean,
    val showDesignGraphics: Boolean,
    val showCreatorDeskHost: Boolean,
    val showLiveBdMap: Boolean,
    val audioPath: String?,
    val audioFileName: String,
    val promoteApp: Boolean = false
)

/**
 * Local multi-project repository storing named projects as atomic JSON files under
 * `filesDir/projects/` along with isolated audio file copies under `filesDir/projects/audio/`.
 */
class ProjectRepository(context: Context) {
    private val appContext = context.applicationContext
    private val projectsDir: File
        get() = File(appContext.filesDir, "projects").apply { if (!exists()) mkdirs() }
    private val audioDir: File
        get() = File(projectsDir, "audio").apply { if (!exists()) mkdirs() }

    suspend fun listProjects(): List<SavedProjectSummary> = withContext(Dispatchers.IO) {
        val files = projectsDir.listFiles { f -> f.isFile && f.name.endsWith(".json") }
            ?: return@withContext emptyList()
        files.mapNotNull { file ->
            runCatching {
                val obj = JSONObject(file.readText(Charsets.UTF_8))
                val slidesArr = obj.optJSONArray("slides")
                val audioPath = obj.optString("audioPath", "").takeIf { it.isNotBlank() }
                val audioExists = audioPath != null && File(audioPath).exists()
                SavedProjectSummary(
                    id = obj.optString("id", file.nameWithoutExtension),
                    name = obj.optString("name", "Untitled Project"),
                    updatedAtMs = obj.optLong("updatedAtMs", file.lastModified()),
                    slideCount = slidesArr?.length() ?: 0,
                    aspectRatio = runCatching {
                        AspectRatioMode.valueOf(obj.optString("aspectRatio"))
                    }.getOrDefault(AspectRatioMode.PORTRAIT_9_16),
                    hasAudio = audioExists,
                    audioFileName = obj.optString("audioFileName", "")
                )
            }.getOrNull()
        }.sortedByDescending { it.updatedAtMs }
    }

    suspend fun saveProject(
        name: String,
        scriptText: String,
        slides: List<MotionSlide>,
        aspectRatio: AspectRatioMode,
        showCharacters: Boolean,
        showDualSocialCta: Boolean,
        showDesignGraphics: Boolean,
        showCreatorDeskHost: Boolean,
        showLiveBdMap: Boolean,
        sourceAudioFile: File?,
        audioFileName: String,
        existingId: String? = null,
        promoteApp: Boolean = false
    ): Result<SavedProjectSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val id = existingId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
            val cleanName = name.trim().ifBlank { "প্রজেক্ট ${System.currentTimeMillis() % 10000}" }
            val now = System.currentTimeMillis()

            // Isolate audio copy per project so deleting/loading another project never breaks it
            var storedAudioPath = ""
            if (sourceAudioFile != null && sourceAudioFile.exists() && sourceAudioFile.length() > 0L) {
                val ext = audioFileName.substringAfterLast('.', sourceAudioFile.extension.ifBlank { "mp3" })
                    .lowercase().filter { it.isLetterOrDigit() }.take(6).ifBlank { "mp3" }
                val dest = File(audioDir, "${id}.$ext")
                if (sourceAudioFile.absolutePath != dest.absolutePath) {
                    // Clean old audio files for this project id first
                    audioDir.listFiles { f -> f.nameWithoutExtension == id }?.forEach {
                        if (it.absolutePath != dest.absolutePath) runCatching { it.delete() }
                    }
                    sourceAudioFile.copyTo(dest, overwrite = true)
                }
                storedAudioPath = dest.absolutePath
            }

            val slidesArr = JSONArray()
            slides.forEach { slidesArr.put(it.toJson()) }

            val obj = JSONObject().apply {
                put("id", id)
                put("name", cleanName)
                put("updatedAtMs", now)
                put("scriptText", scriptText)
                put("slides", slidesArr)
                put("aspectRatio", aspectRatio.name)
                put("showCharacters", showCharacters)
                put("showDualSocialCta", showDualSocialCta)
                put("showDesignGraphics", showDesignGraphics)
                put("showCreatorDeskHost", showCreatorDeskHost)
                put("showLiveBdMap", showLiveBdMap)
                put("audioPath", storedAudioPath)
                put("audioFileName", if (storedAudioPath.isNotEmpty()) audioFileName else "")
                put("promote_app", promoteApp)
            }

            val target = File(projectsDir, "$id.json")
            val tmp = File(projectsDir, "$id.json.tmp")
            tmp.writeText(obj.toString(), Charsets.UTF_8)
            if (target.exists()) target.delete()
            if (!tmp.renameTo(target)) {
                target.writeText(obj.toString(), Charsets.UTF_8)
                tmp.delete()
            }

            SavedProjectSummary(
                id = id,
                name = cleanName,
                updatedAtMs = now,
                slideCount = slides.size,
                aspectRatio = aspectRatio,
                hasAudio = storedAudioPath.isNotEmpty(),
                audioFileName = if (storedAudioPath.isNotEmpty()) audioFileName else ""
            )
        }
    }

    suspend fun loadProject(id: String): Result<SavedProjectData> = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(projectsDir, "$id.json")
            require(file.exists()) { "প্রজেক্ট ফাইল পাওয়া যায়নি।" }
            val obj = JSONObject(file.readText(Charsets.UTF_8))
            val slidesArr = obj.optJSONArray("slides") ?: JSONArray()
            val slides = buildList {
                for (i in 0 until slidesArr.length()) {
                    add(MotionSlide.fromJson(slidesArr.getJSONObject(i)))
                }
            }
            val rawAudioPath = obj.optString("audioPath", "").takeIf { it.isNotBlank() }
            val validAudioPath = rawAudioPath?.takeIf { File(it).exists() && File(it).length() > 0L }
            SavedProjectData(
                id = obj.optString("id", id),
                name = obj.optString("name", "Untitled Project"),
                updatedAtMs = obj.optLong("updatedAtMs", file.lastModified()),
                scriptText = obj.optString("scriptText", ""),
                slides = slides,
                aspectRatio = runCatching {
                    AspectRatioMode.valueOf(obj.optString("aspectRatio"))
                }.getOrDefault(AspectRatioMode.PORTRAIT_9_16),
                showCharacters = obj.optBoolean("showCharacters", true),
                showDualSocialCta = obj.optBoolean("showDualSocialCta", true),
                showDesignGraphics = obj.optBoolean("showDesignGraphics", true),
                showCreatorDeskHost = obj.optBoolean("showCreatorDeskHost", true),
                showLiveBdMap = obj.optBoolean("showLiveBdMap", true),
                audioPath = validAudioPath,
                audioFileName = if (validAudioPath != null) obj.optString("audioFileName", "") else "",
                promoteApp = obj.optBoolean("promote_app", false)
            )
        }
    }

    suspend fun deleteProject(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(projectsDir, "$id.json")
            if (file.exists()) file.delete()
            File(projectsDir, "$id.json.tmp").delete()
            audioDir.listFiles { f -> f.nameWithoutExtension == id }?.forEach {
                runCatching { it.delete() }
            }
            Unit
        }
    }
}
