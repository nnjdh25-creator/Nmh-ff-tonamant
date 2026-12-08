package com.example.data

import com.example.model.AppConfig
import com.example.model.AppNotification
import com.example.model.AuthSession
import com.example.model.LeaderboardEntry
import com.example.model.MatchCategory
import com.example.model.TournamentMatch
import com.example.model.TransactionItem
import com.example.model.UserProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TournamentRepository(
    private val client: FirebaseRestClient,
    private val sessionStore: SessionStore
) {

    suspend fun getValidSession(): AuthSession? {
        val current = sessionStore.getSession() ?: return null
        // Refresh proactively if within 2 minutes of expiry
        return if (System.currentTimeMillis() >= current.expiryEpochMs - 120_000L) {
            try {
                val refreshed = client.refreshIdToken(current)
                sessionStore.saveSession(refreshed)
                refreshed
            } catch (e: FirebaseApiException) {
                if (e.code == 400 || e.code == 401) {
                    sessionStore.clearSession()
                    null
                } else {
                    current
                }
            } catch (_: Exception) {
                current
            }
        } else {
            current
        }
    }

    suspend fun login(email: String, password: String): Result<AuthSession> = runCatching {
        val session = client.signInWithEmail(email.trim(), password)
        sessionStore.saveSession(session)
        session
    }

    suspend fun register(
        name: String,
        phone: String,
        email: String,
        password: String
    ): Result<AuthSession> = runCatching {
        val cleanName = name.trim()
        val session = client.signUpWithEmail(email.trim(), password, cleanName)
        val uid = session.uid
        val userMap = mapOf(
            "appName" to cleanName,
            "email" to email.trim(),
            "phone" to phone.trim(),
            "balance" to 0.0,
            "uid" to uid,
            "score" to 0,
            "kills" to 0,
            "matchesPlayed" to 0,
            "matchesWon" to 0,
            "totalEarned" to 0.0,
            "gameName" to "",
            "gameUid" to "",
            "isUidVerified" to false,
            "photoUrl" to "",
            "nameChangesLeft" to 2
        )
        val updates = mapOf(
            "users/$uid" to userMap,
            "publicProfiles/$uid/name" to cleanName,
            "publicProfiles/$uid/score" to 0,
            "publicProfiles/$uid/kills" to 0
        )
        client.multiPathPatch(updates, session.idToken)
        sessionStore.saveSession(session)
        session
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        client.sendPasswordReset(email.trim())
    }

    suspend fun logout() {
        sessionStore.clearSession()
    }

    suspend fun loadConfig(): Result<AppConfig> = runCatching {
        client.fetchConfig()
    }

    suspend fun loadCategories(): Result<List<MatchCategory>> = runCatching {
        client.fetchCategories()
    }

    suspend fun loadMatches(): Result<List<TournamentMatch>> = runCatching {
        client.fetchMatches()
    }

    suspend fun loadNotifications(): Result<List<AppNotification>> = runCatching {
        client.fetchNotifications()
    }

    suspend fun loadLeaderboard(uid: String?): Result<List<LeaderboardEntry>> = runCatching {
        client.fetchLeaderboard(uid)
    }

    suspend fun loadUserProfile(session: AuthSession): Result<UserProfile> = runCatching {
        var profile = client.fetchUserProfile(session.uid, session.idToken)
        if (profile == null) {
            val fallbackName = session.displayName.ifBlank { "Player" }.take(20)
            val userMap = mapOf(
                "appName" to fallbackName,
                "email" to session.email,
                "phone" to "",
                "balance" to 0.0,
                "uid" to session.uid,
                "score" to 0,
                "kills" to 0,
                "matchesPlayed" to 0,
                "matchesWon" to 0,
                "totalEarned" to 0.0,
                "gameName" to "",
                "gameUid" to "",
                "isUidVerified" to false,
                "photoUrl" to "",
                "nameChangesLeft" to 2
            )
            client.multiPathPatch(
                mapOf(
                    "users/${session.uid}" to userMap,
                    "publicProfiles/${session.uid}/name" to fallbackName,
                    "publicProfiles/${session.uid}/score" to 0,
                    "publicProfiles/${session.uid}/kills" to 0
                ),
                session.idToken
            )
            profile = client.fetchUserProfile(session.uid, session.idToken)
                ?: UserProfile(uid = session.uid, appName = fallbackName, email = session.email)
        }
        profile
    }

    suspend fun loadRoomsForJoinedMatches(
        matches: List<TournamentMatch>,
        joinedIds: Set<String>,
        idToken: String
    ): List<TournamentMatch> {
        val updated = matches.toMutableList()
        for (i in updated.indices) {
            val match = updated[i]
            if (match.id in joinedIds && match.roomId.isBlank()) {
                val room = runCatching { client.fetchMatchRoom(match.id, idToken) }.getOrNull()
                if (room != null) {
                    updated[i] = match.copy(roomId = room.first, roomPass = room.second)
                }
            }
        }
        return updated
    }

    suspend fun loadTransactions(session: AuthSession): Result<List<TransactionItem>> = runCatching {
        client.fetchTransactions(session.uid, session.idToken)
    }

    suspend fun joinMatch(
        session: AuthSession,
        user: UserProfile,
        match: TournamentMatch,
        gameName: String,
        gameUid: String
    ): Result<Unit> = runCatching {
        val now = System.currentTimeMillis()
        val trxKey = client.pushKey("transactions/${session.uid}", session.idToken)
        val dateStr = SimpleDateFormat("M/d/yyyy", Locale.US).format(Date(now))
        val newBalance = (user.balance - match.fee).coerceAtLeast(0.0)

        val updates = mutableMapOf<String, Any?>(
            "matchPlayers/${match.id}/${session.uid}" to mapOf(
                "gameName" to gameName,
                "gameUid" to gameUid,
                "joinedAt" to now,
                "agreed" to true
            ),
            "matches/${match.id}/joined" to (match.joinedSlots + 1),
            "users/${session.uid}/balance" to newBalance,
            "users/${session.uid}/joined/${match.id}" to true,
            "users/${session.uid}/gameName" to gameName,
            "users/${session.uid}/gameUid" to gameUid,
            "transactions/${session.uid}/$trxKey" to mapOf(
                "title" to "Joined ${match.title}",
                "amount" to match.fee,
                "type" to "game",
                "status" to "success",
                "createdAt" to now,
                "date" to dateStr
            )
        )
        client.multiPathPatch(updates, session.idToken)
    }

    suspend fun submitDeposit(
        session: AuthSession,
        method: String,
        amount: Double,
        trxId: String
    ): Result<Unit> = runCatching {
        val now = System.currentTimeMillis()
        val trxKey = client.pushKey("transactions/${session.uid}", session.idToken)
        val dateStr = SimpleDateFormat("M/d/yyyy", Locale.US).format(Date(now))
        val updates = mapOf<String, Any?>(
            "usedTrxIds/$trxId" to session.uid,
            "transactions/${session.uid}/$trxKey" to mapOf(
                "title" to "Add Money ($method)",
                "method" to method,
                "amount" to amount,
                "type" to "deposit",
                "status" to "pending",
                "trxId" to trxId,
                "createdAt" to now,
                "date" to dateStr
            )
        )
        client.multiPathPatch(updates, session.idToken)
    }

    suspend fun submitWithdraw(
        session: AuthSession,
        user: UserProfile,
        method: String,
        amount: Double,
        phoneNumber: String
    ): Result<Unit> = runCatching {
        val now = System.currentTimeMillis()
        val trxKey = client.pushKey("transactions/${session.uid}", session.idToken)
        val dateStr = SimpleDateFormat("M/d/yyyy", Locale.US).format(Date(now))
        val updates = mapOf<String, Any?>(
            "users/${session.uid}/balance" to (user.balance - amount).coerceAtLeast(0.0),
            "transactions/${session.uid}/$trxKey" to mapOf(
                "title" to "Withdraw ($method)",
                "amount" to amount,
                "type" to "withdraw",
                "status" to "pending",
                "number" to phoneNumber,
                "method" to method,
                "createdAt" to now,
                "date" to dateStr
            )
        )
        client.multiPathPatch(updates, session.idToken)
    }

    suspend fun updateProfile(
        session: AuthSession,
        currentUser: UserProfile,
        newAppName: String,
        newGameName: String,
        newGameUid: String,
        newPhotoBase64: String?
    ): Result<Unit> = runCatching {
        val updates = mutableMapOf<String, Any?>()
        if (newAppName != currentUser.appName && currentUser.nameChangesLeft > 0) {
            updates["users/${session.uid}/appName"] = newAppName
            updates["users/${session.uid}/nameChangesLeft"] = (currentUser.nameChangesLeft - 1).coerceAtLeast(0)
            updates["publicProfiles/${session.uid}/name"] = newAppName
            runCatching { client.updateAuthDisplayName(session.idToken, newAppName) }
        }
        updates["users/${session.uid}/gameName"] = newGameName
        if (!currentUser.isUidVerified) {
            updates["users/${session.uid}/gameUid"] = newGameUid
        }
        if (!newPhotoBase64.isNullOrBlank()) {
            updates["users/${session.uid}/photoUrl"] = newPhotoBase64
            updates["publicProfiles/${session.uid}/img"] = newPhotoBase64
        }
        client.multiPathPatch(updates, session.idToken)
    }

    suspend fun savePaymentSettings(
        session: AuthSession,
        paymentMethod: String,
        paymentName: String
    ): Result<Unit> = runCatching {
        client.multiPathPatch(
            mapOf(
                "users/${session.uid}/paymentMethod" to paymentMethod,
                "users/${session.uid}/paymentName" to paymentName
            ),
            session.idToken
        )
    }
}
