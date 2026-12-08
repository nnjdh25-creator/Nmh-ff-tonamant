package com.example.model

enum class SocialPlatform {
    TELEGRAM, WHATSAPP, YOUTUBE, FACEBOOK, TIKTOK, INSTAGRAM, DISCORD, WEBSITE
}

data class SocialLink(
    val platform: SocialPlatform,
    val name: String,
    val url: String
)

data class AppConfig(
    val bannerUrl: String = "",
    val logoUrl: String = "",
    val notice: String = "",
    val rules: List<String> = DEFAULT_RULES,
    val bkashNumber: String = "",
    val nagadNumber: String = "",
    val rocketNumber: String = "",
    val socialLinks: List<SocialLink> = emptyList()
) {
    fun numberForMethod(method: String): String = when (method.lowercase()) {
        "bkash" -> bkashNumber
        "nagad" -> nagadNumber
        "rocket" -> rocketNumber
        else -> ""
    }.ifBlank { "Not set" }

    companion object {
        val DEFAULT_RULES = listOf(
            "No Emulators Allowed (Mobile Only).",
            "No Hacks, Scripts, or Team-ups.",
            "Level 25+ ID Required.",
            "Wait in lobby 5 minutes before start.",
            "Winners must take Screenshot of Booyah."
        )
    }
}

data class MatchCategory(
    val id: String,
    val name: String,
    val imgUrl: String = "",
    val isOther: Boolean = false
)

data class TournamentMatch(
    val id: String,
    val title: String,
    val category: String = "",
    val mode: String = "",
    val type: String = "Solo",
    val map: String = "Bermuda",
    val prize: String = "0",
    val fee: Double = 0.0,
    val feeDisplay: String = "0",
    val totalSlots: Int = 48,
    val joinedSlots: Int = 0,
    val imgUrl: String = "",
    val startTimeMs: Long = 0L,
    val timeLabel: String = "",
    val status: String = "upcoming",
    val winnerName: String = "",
    val roomId: String = "",
    val roomPass: String = ""
) {
    val isFull: Boolean get() = joinedSlots >= totalSlots
    val isCompleted: Boolean get() = status.equals("completed", ignoreCase = true)
    val slotsLeft: Int get() = (totalSlots - joinedSlots).coerceAtLeast(0)
    val progress: Float get() = if (totalSlots > 0) (joinedSlots.toFloat() / totalSlots).coerceIn(0f, 1f) else 0f
}

data class UserProfile(
    val uid: String = "",
    val appName: String = "Player",
    val email: String = "",
    val phone: String = "",
    val balance: Double = 0.0,
    val score: Int = 0,
    val kills: Int = 0,
    val matchesPlayed: Int = 0,
    val matchesWon: Int = 0,
    val totalEarned: Double = 0.0,
    val gameName: String = "",
    val gameUid: String = "",
    val isUidVerified: Boolean = false,
    val photoUrl: String = "",
    val nameChangesLeft: Int = 2,
    val paymentMethod: String = "",
    val paymentName: String = "",
    val joinedMatchIds: Set<String> = emptySet(),
    val banned: Boolean = false
) {
    val maskedPhone: String
        get() = if (phone.length > 5) {
            phone.take(3) + "******" + phone.takeLast(2)
        } else {
            ""
        }

    val shortPlayerId: String
        get() = if (uid.length >= 8) uid.take(8).uppercase() else uid.uppercase()
}

data class TransactionItem(
    val id: String,
    val title: String,
    val amount: Double,
    val type: String, // "deposit", "withdraw", "game"
    val status: String, // "pending", "success", "rejected"
    val trxId: String = "",
    val method: String = "",
    val number: String = "",
    val createdAt: Long = 0L,
    val date: String = ""
) {
    val signedAmount: String
        get() {
            val clean = if (amount % 1.0 == 0.0) amount.toLong().toString() else String.format("%.2f", amount)
            return if (type.equals("deposit", ignoreCase = true)) "+$clean" else "-$clean"
        }
}

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val date: String,
    val timestamp: Long
)

data class LeaderboardEntry(
    val uid: String,
    val name: String,
    val score: Int,
    val kills: Int,
    val imgUrl: String,
    val isMe: Boolean
)

data class AuthSession(
    val uid: String,
    val email: String,
    val displayName: String,
    val idToken: String,
    val refreshToken: String,
    val expiryEpochMs: Long
)
