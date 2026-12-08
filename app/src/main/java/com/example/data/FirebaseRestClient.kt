package com.example.data

import com.example.model.AppConfig
import com.example.model.AppNotification
import com.example.model.AuthSession
import com.example.model.LeaderboardEntry
import com.example.model.MatchCategory
import com.example.model.SocialLink
import com.example.model.SocialPlatform
import com.example.model.TournamentMatch
import com.example.model.TransactionItem
import com.example.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class FirebaseApiException(message: String, val code: Int = -1) : Exception(message)

class FirebaseRestClient(
    private val apiKey: String,
    rtdbBaseUrl: String
) {
    private val baseUrl = rtdbBaseUrl.trimEnd('/')
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val formMediaType = "application/x-www-form-urlencoded".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    // --- AUTH ENDPOINTS ---

    suspend fun signInWithEmail(email: String, password: String): AuthSession = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("email", email)
            put("password", password)
            put("returnSecureToken", true)
        }
        val res = postJson(
            "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=$apiKey",
            body
        )
        parseAuthSession(res, email)
    }

    suspend fun signUpWithEmail(email: String, password: String, displayName: String): AuthSession =
        withContext(Dispatchers.IO) {
            val body = JSONObject().apply {
                put("email", email)
                put("password", password)
                put("displayName", displayName)
                put("returnSecureToken", true)
            }
            val res = postJson(
                "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=$apiKey",
                body
            )
            parseAuthSession(res, email, displayName)
        }

    suspend fun updateAuthDisplayName(idToken: String, displayName: String) = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("idToken", idToken)
            put("displayName", displayName)
            put("returnSecureToken", false)
        }
        postJson(
            "https://identitytoolkit.googleapis.com/v1/accounts:update?key=$apiKey",
            body
        )
        Unit
    }

    suspend fun sendPasswordReset(email: String) = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("requestType", "PASSWORD_RESET")
            put("email", email)
        }
        postJson(
            "https://identitytoolkit.googleapis.com/v1/accounts:sendOobCode?key=$apiKey",
            body
        )
        Unit
    }

    suspend fun refreshIdToken(existing: AuthSession): AuthSession = withContext(Dispatchers.IO) {
        val payload = "grant_type=refresh_token&refresh_token=${existing.refreshToken}"
        val request = Request.Builder()
            .url("https://securetoken.googleapis.com/v1/token?key=$apiKey")
            .post(payload.toRequestBody(formMediaType))
            .build()
        val raw = executeRaw(request)
        val obj = JSONObject(raw)
        val expiresInSec = obj.optString("expires_in", "3600").toLongOrNull() ?: 3600L
        AuthSession(
            uid = obj.optString("user_id", existing.uid),
            email = existing.email,
            displayName = existing.displayName,
            idToken = obj.getString("id_token"),
            refreshToken = obj.optString("refresh_token", existing.refreshToken),
            expiryEpochMs = System.currentTimeMillis() + (expiresInSec * 1000L)
        )
    }

    // --- RTDB READS ---

    suspend fun fetchConfig(): AppConfig = withContext(Dispatchers.IO) {
        val raw = getRtdb("config/banner", authToken = null)
        if (raw == "null" || raw.isBlank()) return@withContext AppConfig()
        val obj = JSONObject(raw)
        val rulesRaw = obj.optString("rules", "")
        val rules = rulesRaw.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
            .ifEmpty { AppConfig.DEFAULT_RULES }

        val linkDefs = listOf(
            Triple("l_telegram", SocialPlatform.TELEGRAM, "Telegram" to "https://t.me/"),
            Triple("l_whatsapp", SocialPlatform.WHATSAPP, "WhatsApp" to "https://wa.me/"),
            Triple("l_youtube", SocialPlatform.YOUTUBE, "YouTube" to "https://youtube.com/@"),
            Triple("l_facebook", SocialPlatform.FACEBOOK, "Facebook" to "https://facebook.com/"),
            Triple("l_tiktok", SocialPlatform.TIKTOK, "TikTok" to "https://tiktok.com/@"),
            Triple("l_instagram", SocialPlatform.INSTAGRAM, "Instagram" to "https://instagram.com/"),
            Triple("l_discord", SocialPlatform.DISCORD, "Discord" to "https://discord.gg/"),
            Triple("l_website", SocialPlatform.WEBSITE, "Website" to "https://")
        )

        val links = linkDefs.mapNotNull { (key, platform, labelPrefix) ->
            val value = obj.optString(key, "").trim()
            if (value.isEmpty()) return@mapNotNull null
            val resolvedUrl = if (value.startsWith("http://", true) || value.startsWith("https://", true)) {
                value
            } else if (platform == SocialPlatform.WHATSAPP) {
                labelPrefix.second + value.filter { it.isDigit() }
            } else {
                labelPrefix.second + value.removePrefix("@")
            }
            SocialLink(platform = platform, name = labelPrefix.first, url = resolvedUrl)
        }

        AppConfig(
            bannerUrl = obj.optString("url", ""),
            logoUrl = obj.optString("logo", ""),
            notice = obj.optString("notice", "").trim(),
            rules = rules,
            bkashNumber = obj.optString("bkash", ""),
            nagadNumber = obj.optString("nagad", ""),
            rocketNumber = obj.optString("rocket", ""),
            socialLinks = links
        )
    }

    suspend fun fetchCategories(): List<MatchCategory> = withContext(Dispatchers.IO) {
        val raw = getRtdb("categories", authToken = null)
        if (raw == "null" || raw.isBlank()) return@withContext emptyList()
        val obj = JSONObject(raw)
        val result = mutableListOf<MatchCategory>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val id = keys.next()
            val item = obj.optJSONObject(id) ?: continue
            val name = item.optString("name", "").trim()
            if (name.isNotEmpty()) {
                result.add(MatchCategory(id = id, name = name, imgUrl = item.optString("img", "")))
            }
        }
        result
    }

    suspend fun fetchMatches(): List<TournamentMatch> = withContext(Dispatchers.IO) {
        val raw = getRtdb("matches", authToken = null)
        if (raw == "null" || raw.isBlank()) return@withContext emptyList()
        val obj = JSONObject(raw)
        val result = mutableListOf<TournamentMatch>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val id = keys.next()
            val item = obj.optJSONObject(id) ?: continue
            val startTimeMs = parseStartTimeMs(item.opt("startTime"))
            val feeAny = item.opt("fee")
            val feeDouble = when (feeAny) {
                is Number -> feeAny.toDouble()
                is String -> feeAny.toDoubleOrNull() ?: 0.0
                else -> 0.0
            }
            val feeDisp = when (feeAny) {
                is Number -> if (feeDouble % 1.0 == 0.0) feeDouble.toLong().toString() else feeDouble.toString()
                is String -> feeAny.ifBlank { "0" }
                else -> "0"
            }
            result.add(
                TournamentMatch(
                    id = id,
                    title = item.optString("title", "Match"),
                    category = item.optString("category", ""),
                    mode = item.optString("mode", ""),
                    type = item.optString("type", "Solo").ifBlank { "Solo" },
                    map = item.optString("map", "Bermuda").ifBlank { "Bermuda" },
                    prize = item.optString("prize", "0").ifBlank { "0" },
                    fee = feeDouble,
                    feeDisplay = feeDisp,
                    totalSlots = item.optInt("total", 48).coerceAtLeast(1),
                    joinedSlots = item.optInt("joined", 0).coerceAtLeast(0),
                    imgUrl = item.optString("img", ""),
                    startTimeMs = startTimeMs,
                    timeLabel = item.optString("time", ""),
                    status = item.optString("status", "upcoming"),
                    winnerName = item.optString("winnerName", ""),
                    roomId = item.optString("roomId", ""),
                    roomPass = item.optString("roomPass", "")
                )
            )
        }
        result.sortedBy { it.startTimeMs }
    }

    suspend fun fetchMatchRoom(matchId: String, idToken: String): Pair<String, String>? =
        withContext(Dispatchers.IO) {
            val raw = getRtdb("matchRooms/$matchId", authToken = idToken)
            if (raw == "null" || raw.isBlank()) return@withContext null
            val obj = JSONObject(raw)
            val roomId = obj.optString("roomId", "")
            val roomPass = obj.optString("roomPass", "")
            if (roomId.isBlank() && roomPass.isBlank()) null else roomId to roomPass
        }

    suspend fun fetchNotifications(): List<AppNotification> = withContext(Dispatchers.IO) {
        val raw = getRtdb("notifications", authToken = null)
        if (raw == "null" || raw.isBlank()) return@withContext emptyList()
        val obj = JSONObject(raw)
        val result = mutableListOf<AppNotification>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val id = keys.next()
            val item = obj.optJSONObject(id) ?: continue
            result.add(
                AppNotification(
                    id = id,
                    title = item.optString("title", "Notification"),
                    message = item.optString("message", ""),
                    date = item.optString("date", ""),
                    timestamp = item.optLong("timestamp", 0L)
                )
            )
        }
        result.sortedByDescending { it.timestamp }.take(10)
    }

    suspend fun fetchUserProfile(uid: String, idToken: String): UserProfile? = withContext(Dispatchers.IO) {
        val raw = getRtdb("users/$uid", authToken = idToken)
        if (raw == "null" || raw.isBlank()) return@withContext null
        val obj = JSONObject(raw)
        val joinedObj = obj.optJSONObject("joined")
        val joinedIds = mutableSetOf<String>()
        if (joinedObj != null) {
            val jKeys = joinedObj.keys()
            while (jKeys.hasNext()) {
                val key = jKeys.next()
                if (joinedObj.optBoolean(key, true)) joinedIds.add(key)
            }
        }
        UserProfile(
            uid = uid,
            appName = obj.optString("appName", "Player").ifBlank { "Player" },
            email = obj.optString("email", ""),
            phone = obj.optString("phone", ""),
            balance = obj.optDouble("balance", 0.0),
            score = obj.optInt("score", 0),
            kills = obj.optInt("kills", 0),
            matchesPlayed = joinedIds.size.coerceAtLeast(obj.optInt("matchesPlayed", 0)),
            matchesWon = obj.optInt("matchesWon", 0),
            totalEarned = obj.optDouble("totalEarned", 0.0),
            gameName = obj.optString("gameName", ""),
            gameUid = obj.optString("gameUid", ""),
            isUidVerified = obj.optBoolean("isUidVerified", false),
            photoUrl = obj.optString("photoUrl", ""),
            nameChangesLeft = obj.optInt("nameChangesLeft", 2),
            paymentMethod = obj.optString("paymentMethod", ""),
            paymentName = obj.optString("paymentName", ""),
            joinedMatchIds = joinedIds,
            banned = obj.optBoolean("banned", false)
        )
    }

    suspend fun fetchTransactions(uid: String, idToken: String): List<TransactionItem> =
        withContext(Dispatchers.IO) {
            val raw = getRtdb("transactions/$uid", authToken = idToken)
            if (raw == "null" || raw.isBlank()) return@withContext emptyList()
            val obj = JSONObject(raw)
            val result = mutableListOf<TransactionItem>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val item = obj.optJSONObject(id) ?: continue
                result.add(
                    TransactionItem(
                        id = id,
                        title = item.optString("title", "Transaction"),
                        amount = item.optDouble("amount", 0.0),
                        type = item.optString("type", "game"),
                        status = item.optString("status", "pending"),
                        trxId = item.optString("trxId", ""),
                        method = item.optString("method", ""),
                        number = item.optString("number", ""),
                        createdAt = item.optLong("createdAt", 0L),
                        date = item.optString("date", "")
                    )
                )
            }
            result.sortedByDescending { it.createdAt }
        }

    suspend fun fetchLeaderboard(currentUid: String?): List<LeaderboardEntry> =
        withContext(Dispatchers.IO) {
            val raw = getRtdb("publicProfiles", authToken = null)
            if (raw == "null" || raw.isBlank()) return@withContext emptyList()
            val obj = JSONObject(raw)
            val result = mutableListOf<LeaderboardEntry>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val item = obj.optJSONObject(id) ?: continue
                result.add(
                    LeaderboardEntry(
                        uid = id,
                        name = item.optString("name", "Player").ifBlank { "Player" },
                        score = item.optInt("score", 0),
                        kills = item.optInt("kills", 0),
                        imgUrl = item.optString("img", ""),
                        isMe = id == currentUid
                    )
                )
            }
            result.sortedByDescending { it.score }.take(20)
        }

    // --- RTDB WRITES ---

    suspend fun multiPathPatch(updates: Map<String, Any?>, idToken: String) = withContext(Dispatchers.IO) {
        val body = JSONObject()
        updates.forEach { (key, value) ->
            body.put(key, toJsonValue(value))
        }
        val url = "$baseUrl/.json".toHttpUrl().newBuilder()
            .addQueryParameter("auth", idToken)
            .build()
        val request = Request.Builder()
            .url(url)
            .patch(body.toString().toRequestBody(jsonMediaType))
            .build()
        executeRaw(request)
        Unit
    }

    suspend fun pushKey(path: String, idToken: String): String = withContext(Dispatchers.IO) {
        // Generate Firebase-compatible chronological push ID locally without extra round-trip
        val chars = "-0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ_abcdefghijklmnopqrstuvwxyz"
        var now = System.currentTimeMillis()
        val timeStampChars = CharArray(8)
        for (i in 7 downTo 0) {
            timeStampChars[i] = chars[(now % 64).toInt()]
            now /= 64
        }
        val randomChars = CharArray(12) { chars[(Math.random() * 64).toInt().coerceIn(0, 63)] }
        String(timeStampChars) + String(randomChars)
    }

    // --- HELPERS ---

    private fun getRtdb(path: String, authToken: String?): String {
        val builder = "$baseUrl/$path.json".toHttpUrl().newBuilder()
        if (!authToken.isNullOrBlank()) {
            builder.addQueryParameter("auth", authToken)
        }
        val request = Request.Builder().url(builder.build()).get().build()
        return executeRaw(request)
    }

    private fun postJson(url: String, body: JSONObject): JSONObject {
        val request = Request.Builder()
            .url(url)
            .post(body.toString().toRequestBody(jsonMediaType))
            .build()
        val raw = executeRaw(request)
        return JSONObject(raw)
    }

    private fun executeRaw(request: Request): String {
        client.newCall(request).execute().use { response ->
            val bodyStr = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val parsedMsg = extractErrorMessage(bodyStr, response.code)
                throw FirebaseApiException(parsedMsg, response.code)
            }
            return bodyStr
        }
    }

    private fun extractErrorMessage(body: String, code: Int): String {
        return try {
            val obj = JSONObject(body)
            val errObj = obj.optJSONObject("error")
            val rawMsg = errObj?.optString("message")
                ?: obj.optString("error")
                ?: "Request failed ($code)"
            mapAuthError(rawMsg)
        } catch (_: Exception) {
            "Network error ($code)"
        }
    }

    private fun mapAuthError(raw: String): String {
        val key = raw.substringBefore(" :").trim()
        return when (key) {
            "EMAIL_NOT_FOUND", "INVALID_PASSWORD", "INVALID_LOGIN_CREDENTIALS" ->
                "Invalid email or password"
            "EMAIL_EXISTS" -> "An account with this email already exists"
            "WEAK_PASSWORD" -> "Password should be at least 6 characters"
            "INVALID_EMAIL" -> "Please enter a valid email address"
            "USER_DISABLED" -> "This account has been disabled"
            "TOO_MANY_ATTEMPTS_TRY_LATER" -> "Too many attempts. Please try again later"
            "Permission denied" -> "Permission denied. Please login again"
            else -> raw
        }
    }

    private fun parseAuthSession(
        obj: JSONObject,
        fallbackEmail: String,
        fallbackDisplayName: String = ""
    ): AuthSession {
        val expiresInSec = obj.optString("expiresIn", "3600").toLongOrNull() ?: 3600L
        return AuthSession(
            uid = obj.getString("localId"),
            email = obj.optString("email", fallbackEmail),
            displayName = obj.optString("displayName", fallbackDisplayName),
            idToken = obj.getString("idToken"),
            refreshToken = obj.getString("refreshToken"),
            expiryEpochMs = System.currentTimeMillis() + (expiresInSec * 1000L)
        )
    }

    private fun parseStartTimeMs(raw: Any?): Long {
        return when (raw) {
            is Number -> {
                val v = raw.toLong()
                if (v in 1..9_999_999_999L) v * 1000L else v
            }
            is JSONObject -> {
                val sec = raw.optLong("seconds", 0L)
                if (sec > 0L) sec * 1000L else 0L
            }
            is String -> {
                val trimmed = raw.trim()
                if (trimmed.isEmpty()) return 0L
                trimmed.toLongOrNull()?.let { num ->
                    return if (num in 1..9_999_999_999L) num * 1000L else num
                }
                val formats = listOf(
                    "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                    "yyyy-MM-dd'T'HH:mm:ss'Z'",
                    "yyyy-MM-dd'T'HH:mm:ss",
                    "yyyy-MM-dd'T'HH:mm",
                    "yyyy-MM-dd HH:mm:ss",
                    "yyyy-MM-dd HH:mm"
                )
                for (pattern in formats) {
                    try {
                        val sdf = SimpleDateFormat(pattern, Locale.US)
                        if (pattern.endsWith("'Z'")) {
                            sdf.timeZone = TimeZone.getTimeZone("UTC")
                        }
                        val parsed = sdf.parse(trimmed)
                        if (parsed != null) return parsed.time
                    } catch (_: Exception) {
                    }
                }
                0L
            }
            else -> 0L
        }
    }

    private fun toJsonValue(value: Any?): Any {
        return when (value) {
            null -> JSONObject.NULL
            is Map<*, *> -> JSONObject().apply {
                value.forEach { (k, v) ->
                    if (k != null) put(k.toString(), toJsonValue(v))
                }
            }
            is List<*> -> JSONArray().apply {
                value.forEach { put(toJsonValue(it)) }
            }
            else -> value
        }
    }
}
