package com.example.media

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AspectRatioMode
import com.example.data.ExportCodec
import com.example.data.ExportQuality
import com.example.data.ExportState
import com.example.data.MotionSlide
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

/**
 * Foreground Service keeping MP4 video export alive even when the app is minimized,
 * showing a live ongoing progress bar notification with a Cancel action.
 */
class VideoExportService : Service() {

    data class ExportRequest(
        val slides: List<MotionSlide>,
        val aspectRatio: AspectRatioMode,
        val audioFile: File?,
        val waveform: FloatArray,
        val totalDurationMs: Long,
        val showCharacters: Boolean,
        val showDualSocialCta: Boolean,
        val showDesignGraphics: Boolean,
        val showCreatorDeskHost: Boolean,
        val showLiveBdMap: Boolean,
        val brandName: String,
        val brandPhone: String,
        val showStudioWallLogo: Boolean,
        val showCashflowCornerLogo: Boolean,
        val studioBgVersion: Int,
        val exportFps: Int,
        val exportQuality: ExportQuality,
        val exportCodec: ExportCodec,
        val includeAudio: Boolean,
        val sfxEnabled: Boolean,
        val sfxVolume: Float,
        val voiceVolume: Float,
        val autoBoostVoice: Boolean,
        val bgmEnabled: Boolean,
        val bgmVolume: Float,
        val autoDuckingEnabled: Boolean,
        val duckDepth: Float,
        val promoteApp: Boolean = false,
        val excludedAudioRangesMs: List<Pair<Long, Long>> = emptyList(),
        val phpStudioMode: Boolean = false,
        val phpStudioThemeKey: String = "gold_dark"
    )

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var activeJob: Job? = null
    private lateinit var notificationManager: NotificationManager

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL -> {
                cancelActiveExport()
                stopSelf(startId)
                return START_NOT_STICKY
            }
            ACTION_START -> {
                val request = pendingRequest
                if (request == null) {
                    stopSelf(startId)
                    return START_NOT_STICKY
                }
                pendingRequest = null
                startForegroundSafe(buildProgressNotification(1, "ভিডিও এক্সপোর্ট শুরু হচ্ছে..."))
                runExport(request, startId)
                return START_NOT_STICKY
            }
            else -> {
                stopSelf(startId)
                return START_NOT_STICKY
            }
        }
    }

    private fun runExport(request: ExportRequest, startId: Int) {
        activeJob?.cancel()
        val exporter = VideoExporter(applicationContext)
        activeJob = serviceScope.launch {
            var lastNotifiedPct = -1
            var lastNotifyTimeMs = 0L

            val initText = if (request.includeAudio) {
                "ভিডিও + অডিও • ${request.exportQuality.badge} ${request.exportCodec.label} (${request.exportFps} FPS)..."
            } else {
                "শুধু ভিডিও • ${request.exportQuality.badge} ${request.exportCodec.label} (${request.exportFps} FPS)..."
            }
            _exportState.value = ExportState.Rendering(0.01f, initText)

            val result = exporter.exportToMp4(
                slides = request.slides,
                aspectRatio = request.aspectRatio,
                audioFile = request.audioFile,
                waveform = request.waveform,
                totalDurationMs = request.totalDurationMs,
                showCharacters = request.showCharacters,
                showDualSocialCta = request.showDualSocialCta,
                showDesignGraphics = request.showDesignGraphics,
                showCreatorDeskHost = request.showCreatorDeskHost,
                showLiveBdMap = request.showLiveBdMap,
                brandName = request.brandName,
                brandPhone = request.brandPhone,
                showStudioWallLogo = request.showStudioWallLogo,
                showCashflowCornerLogo = request.showCashflowCornerLogo,
                studioBgVersion = request.studioBgVersion,
                exportFps = request.exportFps,
                exportQuality = request.exportQuality,
                exportCodec = request.exportCodec,
                includeAudio = request.includeAudio,
                sfxEnabled = request.sfxEnabled,
                sfxVolume = request.sfxVolume,
                voiceVolume = request.voiceVolume,
                autoBoostVoice = request.autoBoostVoice,
                bgmEnabled = request.bgmEnabled,
                bgmVolume = request.bgmVolume,
                autoDuckingEnabled = request.autoDuckingEnabled,
                duckDepth = request.duckDepth,
                promoteApp = request.promoteApp,
                excludedAudioRangesMs = request.excludedAudioRangesMs,
                phpStudioMode = request.phpStudioMode,
                phpStudioTheme = com.example.phpstudio.PhpStudioTheme.fromKey(request.phpStudioThemeKey),
                onProgress = { prog, msg ->
                    _exportState.value = ExportState.Rendering(prog, msg)
                    val pct = (prog * 100f).toInt().coerceIn(0, 100)
                    val now = System.currentTimeMillis()
                    if (pct != lastNotifiedPct && (pct == 100 || pct - lastNotifiedPct >= 2 || now - lastNotifyTimeMs > 600L)) {
                        lastNotifiedPct = pct
                        lastNotifyTimeMs = now
                        runCatching {
                            notificationManager.notify(
                                NOTIFICATION_ID,
                                buildProgressNotification(pct, msg)
                            )
                        }
                    }
                }
            )

            result.onSuccess { res ->
                val fsTag = if (res.fastStartApplied) " • FastStart" else ""
                val ramNote = res.downgradeNote?.let { "\n$it" }.orEmpty()
                val note = (if (res.includesAudio) {
                    "সিঙ্কড ভিডিও + অডিও (${res.codecLabel} ${res.width}×${res.height}$fsTag) সেভ হয়েছে!"
                } else {
                    "স্মুথ শুধু ভিডিও (${res.codecLabel} ${res.width}×${res.height}$fsTag) সেভ হয়েছে!"
                }) + ramNote
                _lastExportResult.value = res
                _lastNotice.value = note
                _exportState.value = ExportState.Success(res.uri, res.fileName, res.sizeBytes)
                postFinishedNotification(
                    title = "ভিডিও এক্সপোর্ট সম্পন্ন ✓",
                    text = "${res.fileName} (${res.width}×${res.height})",
                    success = true
                )
            }.onFailure { err ->
                if (err is CancellationException) {
                    _lastNotice.value = "Export cancelled."
                    _exportState.value = ExportState.Idle
                    runCatching { notificationManager.cancel(NOTIFICATION_ID) }
                } else {
                    val msg = err.message ?: "Export failed."
                    _exportState.value = ExportState.Error(msg)
                    postFinishedNotification(
                        title = "এক্সপোর্ট সম্পন্ন হয়নি",
                        text = msg,
                        success = false
                    )
                }
            }

            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                } else {
                    @Suppress("DEPRECATION")
                    stopForeground(true)
                }
            }
            stopSelf(startId)
        }
    }

    private fun cancelActiveExport() {
        activeJob?.cancel()
        activeJob = null
        _lastNotice.value = "Export cancelled."
        _exportState.value = ExportState.Idle
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
        }
    }

    private fun startForegroundSafe(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            }.onFailure {
                runCatching { startForeground(NOTIFICATION_ID, notification) }
            }
        } else {
            runCatching { startForeground(NOTIFICATION_ID, notification) }
        }
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Video Export Progress",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows live progress while exporting videos in the background."
                setShowBadge(false)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun openAppPendingIntent(): PendingIntent {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        return PendingIntent.getActivity(this, 1001, openIntent, flags)
    }

    private fun cancelPendingIntent(): PendingIntent {
        val cancelIntent = Intent(this, VideoExportService::class.java).apply {
            action = ACTION_CANCEL
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        return PendingIntent.getService(this, 1002, cancelIntent, flags)
    }

    private fun buildProgressNotification(progressPct: Int, statusText: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("MotionVideoPro • এক্সপোর্ট চলছে ($progressPct%)")
            .setContentText(statusText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(statusText))
            .setProgress(100, progressPct.coerceIn(0, 100), false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openAppPendingIntent())
            .addAction(0, "বাতিল", cancelPendingIntent())
            .build()
    }

    private fun postFinishedNotification(title: String, text: String, success: Boolean) {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .setOngoing(false)
            .setPriority(if (success) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openAppPendingIntent())
            .build()
        runCatching { notificationManager.notify(FINISHED_NOTIFICATION_ID, notification) }
    }

    override fun onDestroy() {
        activeJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "motion_video_export_channel"
        const val NOTIFICATION_ID = 4021
        const val FINISHED_NOTIFICATION_ID = 4022
        const val ACTION_START = "com.example.action.START_EXPORT"
        const val ACTION_CANCEL = "com.example.action.CANCEL_EXPORT"

        @Volatile
        private var pendingRequest: ExportRequest? = null

        private val _exportState = MutableStateFlow<ExportState>(ExportState.Idle)
        val exportStateFlow: StateFlow<ExportState> = _exportState.asStateFlow()

        private val _lastNotice = MutableStateFlow<String?>(null)
        val lastNoticeFlow: StateFlow<String?> = _lastNotice.asStateFlow()

        private val _lastExportResult = MutableStateFlow<VideoExporter.ExportResult?>(null)
        val lastExportResultFlow: StateFlow<VideoExporter.ExportResult?> = _lastExportResult.asStateFlow()

        fun start(context: Context, request: ExportRequest) {
            pendingRequest = request
            val intent = Intent(context, VideoExportService::class.java).apply {
                action = ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun cancel(context: Context) {
            val intent = Intent(context, VideoExportService::class.java).apply {
                action = ACTION_CANCEL
            }
            runCatching { context.startService(intent) }
        }

        fun resetState() {
            _exportState.value = ExportState.Idle
            _lastExportResult.value = null
        }

        fun consumeNotice() {
            _lastNotice.value = null
        }
    }
}
