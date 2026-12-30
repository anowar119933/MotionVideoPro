package com.example.licensing

import android.content.Context
import android.os.Build
import android.provider.Settings
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

sealed class LicenseState {
    data object Unlocked : LicenseState()
    data object Checking : LicenseState()
    data class NeedsActivation(
        val savedPhone: String = "",
        val status: String = "",
        val message: String = "",
        val remainingAttempts: Int? = null,
        val isSubmitting: Boolean = false
    ) : LicenseState()
}

data class LicenseApiResult(
    val ok: Boolean,
    val status: String,
    val message: String,
    val sessionToken: String = "",
    val remainingAttempts: Int? = null
)

/**
 * Connects the Android app to the user's PHP/MySQL licensing server (HTTPS only).
 * When BuildConfig.LICENSE_API_URL is blank, the gate stays disabled so preview/dev stays unlocked.
 * Once LICENSE_API_URL is configured (e.g. https://yourdomain.com/license), every install must
 * activate with an approved phone number bound to 1 device.
 */
object LicenseManager {
    private const val PREFS_NAME = "app_license_prefs_v1"
    private const val KEY_PHONE = "license_phone"
    private const val KEY_TOKEN = "license_session_token"
    private const val KEY_LAST_STATUS = "license_last_status"
    private const val KEY_LAST_MSG = "license_last_message"
    private const val KEY_FALLBACK_DEVICE_ID = "license_fallback_device_id"
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 12_000
    private const val DEFAULT_LICENSE_API_URL = "https://admin.digitalit24.com"

    fun apiBaseUrl(): String {
        val raw = BuildConfig.LICENSE_API_URL.trim().trim('"').trimEnd('/')
        return if (raw.isBlank() || raw.equals("NONE", ignoreCase = true) || raw.equals("DISABLED", ignoreCase = true)) {
            DEFAULT_LICENSE_API_URL
        } else {
            raw
        }
    }

    fun isLicenseGateEnabled(): Boolean {
        val url = apiBaseUrl()
        return url.startsWith("https://", ignoreCase = true) && url.length > 10
    }

    fun getDeviceId(context: Context): String {
        val androidId = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull().orEmpty().trim()
        if (androidId.length >= 8 && androidId != "9774d56d682e549c") {
            return androidId
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_FALLBACK_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val generated = "dev_${UUID.randomUUID().toString().replace("-", "")}"
        prefs.edit().putString(KEY_FALLBACK_DEVICE_ID, generated).apply()
        return generated
    }

    fun getDeviceModel(): String {
        val manufacturer = Build.MANUFACTURER.orEmpty().trim()
        val model = Build.MODEL.orEmpty().trim()
        return listOf(manufacturer, model)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { "Android Device" }
            .take(100)
    }

    fun normalizePhone(raw: String): String {
        val bn = "০১২৩৪৫৬৭৮৯"
        val en = "0123456789"
        val sb = StringBuilder()
        for (ch in raw.trim()) {
            val idx = bn.indexOf(ch)
            if (idx >= 0) sb.append(en[idx])
            else if (ch in '0'..'9') sb.append(ch)
        }
        var digits = sb.toString()
        if (digits.startsWith("8801") && digits.length == 13) {
            digits = digits.substring(2)
        } else if (digits.length == 10 && digits.startsWith("1")) {
            digits = "0$digits"
        }
        return digits
    }

    fun isValidBdPhone(raw: String): Boolean {
        val normalized = normalizePhone(raw)
        return Regex("^01[3-9][0-9]{8}$").matches(normalized)
    }

    fun savedPhone(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PHONE, "").orEmpty()

    private fun savedToken(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_TOKEN, "").orEmpty()

    private fun saveState(context: Context, phone: String, status: String, message: String, token: String?) {
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_PHONE, phone)
            .putString(KEY_LAST_STATUS, status)
            .putString(KEY_LAST_MSG, message)
        if (token != null) {
            editor.putString(KEY_TOKEN, token)
        } else if (status in setOf("blocked", "rejected", "not_found", "device_mismatch", "reauth_required")) {
            editor.remove(KEY_TOKEN)
        }
        editor.apply()
    }

    suspend fun verifySavedLicense(context: Context): LicenseState = withContext(Dispatchers.IO) {
        if (!isLicenseGateEnabled()) return@withContext LicenseState.Unlocked
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val phone = prefs.getString(KEY_PHONE, "").orEmpty()
        val token = prefs.getString(KEY_TOKEN, "").orEmpty()
        val lastStatus = prefs.getString(KEY_LAST_STATUS, "").orEmpty()
        val lastMsg = prefs.getString(KEY_LAST_MSG, "").orEmpty()

        if (phone.isBlank() || token.isBlank()) {
            return@withContext LicenseState.NeedsActivation(
                savedPhone = phone,
                status = lastStatus,
                message = lastMsg
            )
        }

        val payload = JSONObject().apply {
            put("phone", phone)
            put("device_id", getDeviceId(context))
            put("session_token", token)
        }
        val res = postJson("${apiBaseUrl()}/api/check_status.php", payload)
        if (res.ok && res.status == "approved") {
            saveState(context, phone, "approved", res.message, token)
            LicenseState.Unlocked
        } else if (res.status == "network_error") {
            // Allow already-activated devices temporary access if briefly offline
            if (lastStatus == "approved" && token.isNotBlank()) {
                LicenseState.Unlocked
            } else {
                LicenseState.NeedsActivation(
                    savedPhone = phone,
                    status = res.status,
                    message = res.message
                )
            }
        } else {
            saveState(context, phone, res.status, res.message, null)
            LicenseState.NeedsActivation(
                savedPhone = phone,
                status = res.status,
                message = res.message,
                remainingAttempts = res.remainingAttempts
            )
        }
    }

    suspend fun requestActivation(context: Context, rawPhone: String): LicenseApiResult =
        withContext(Dispatchers.IO) {
            val phone = normalizePhone(rawPhone)
            if (!isValidBdPhone(phone)) {
                return@withContext LicenseApiResult(
                    ok = false,
                    status = "invalid_phone",
                    message = "সঠিক ১১ ডিজিটের মোবাইল নাম্বার দিন (যেমন: 017XXXXXXXX)।"
                )
            }
            val payload = JSONObject().apply {
                put("phone", phone)
                put("device_id", getDeviceId(context))
                put("device_model", getDeviceModel())
            }
            val res = postJson("${apiBaseUrl()}/api/activate.php", payload)
            if (res.ok && res.status == "approved" && res.sessionToken.isNotBlank()) {
                saveState(context, phone, "approved", res.message, res.sessionToken)
            } else if (res.status != "network_error") {
                saveState(context, phone, res.status, res.message, null)
            }
            res
        }

    private fun postJson(endpoint: String, body: JSONObject): LicenseApiResult {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL(endpoint)
            if (!url.protocol.equals("https", ignoreCase = true)) {
                return LicenseApiResult(
                    ok = false,
                    status = "insecure_url",
                    message = "নিরাপত্তার জন্য শুধুমাত্র HTTPS লিংক ব্যবহার করতে হবে।"
                )
            }
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                doInput = true
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body.toString())
                writer.flush()
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { reader -> reader.readText() }
            }.orEmpty()
            val json = runCatching { JSONObject(text) }.getOrNull()
                ?: return LicenseApiResult(
                    ok = false,
                    status = "server_error",
                    message = "সার্ভার থেকে সঠিক উত্তর পাওয়া যায়নি।"
                )
            LicenseApiResult(
                ok = json.optBoolean("ok", false),
                status = json.optString("status", "server_error"),
                message = json.optString("message", "অজানা সমস্যা হয়েছে।"),
                sessionToken = json.optString("session_token", ""),
                remainingAttempts = if (json.has("remaining_attempts")) json.optInt("remaining_attempts") else null
            )
        } catch (_: Exception) {
            LicenseApiResult(
                ok = false,
                status = "network_error",
                message = "ইন্টারনেট সংযোগ বা সার্ভারের সাথে যোগাযোগ করা যায়নি। নেট চালু করে আবার চেষ্টা করুন।"
            )
        } finally {
            conn?.disconnect()
        }
    }
}
