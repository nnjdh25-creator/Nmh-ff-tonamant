package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.FirebaseRestClient
import com.example.data.SessionStore
import com.example.data.TournamentRepository
import com.example.i18n.AppStrings
import com.example.model.AppConfig
import com.example.model.AppNotification
import com.example.model.AuthSession
import com.example.model.LeaderboardEntry
import com.example.model.MatchCategory
import com.example.model.TournamentMatch
import com.example.model.TransactionItem
import com.example.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

sealed interface ActiveSheet {
    data object None : ActiveSheet
    data class Auth(val isRegister: Boolean = false) : ActiveSheet
    data object Notice : ActiveSheet
    data object Notifications : ActiveSheet
    data object SupportLinks : ActiveSheet
    data object Rules : ActiveSheet
    data object EditProfile : ActiveSheet
    data object Settings : ActiveSheet
    data class JoinMatch(val match: TournamentMatch) : ActiveSheet
    data object Deposit : ActiveSheet
    data object Withdraw : ActiveSheet
    data object Leaderboard : ActiveSheet
}

data class MainUiState(
    val isSplashVisible: Boolean = true,
    val isLoadingHome: Boolean = true,
    val isSubmitting: Boolean = false,
    val lang: String = "bn",
    val config: AppConfig = AppConfig(),
    val categories: List<MatchCategory> = emptyList(),
    val matches: List<TournamentMatch> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val hasUnreadNotif: Boolean = false,
    val leaderboard: List<LeaderboardEntry> = emptyList(),
    val session: AuthSession? = null,
    val userProfile: UserProfile? = null,
    val transactions: List<TransactionItem> = emptyList(),
    val nowMs: Long = System.currentTimeMillis(),
    val activeSheet: ActiveSheet = ActiveSheet.None,
    val toastMessage: String? = null,
    val bannedAlertVisible: Boolean = false,
    val selectedCategoryName: String = "",
    val selectedCategoryIsOther: Boolean = false
) {
    val isLoggedIn: Boolean get() = session != null
    val balance: Double get() = userProfile?.balance ?: 0.0
    val joinedMatchIds: Set<String> get() = userProfile?.joinedMatchIds ?: emptySet()
}

class TournamentViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionStore = SessionStore(application)
    private val client = FirebaseRestClient(
        apiKey = application.getString(R.string.firebase_web_api_key),
        rtdbBaseUrl = application.getString(R.string.firebase_rtdb_url)
    )
    private val repository = TournamentRepository(client, sessionStore)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var pendingAfterLogin: (() -> Unit)? = null
    private var noticeShownOnLaunch = false

    init {
        startCountdownTicker()
        observeLanguage()
        initializeApp()
    }

    private fun startCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { it.copy(nowMs = System.currentTimeMillis()) }
            }
        }
    }

    private fun observeLanguage() {
        viewModelScope.launch {
            sessionStore.languageFlow.collect { lang ->
                _uiState.update { it.copy(lang = lang) }
            }
        }
    }

    fun initializeApp() {
        viewModelScope.launch {
            val startMs = System.currentTimeMillis()
            val configDeferred = async { repository.loadConfig() }
            val catsDeferred = async { repository.loadCategories() }
            val matchesDeferred = async { repository.loadMatches() }
            val notifsDeferred = async { repository.loadNotifications() }
            val sessionDeferred = async { repository.getValidSession() }

            val config = configDeferred.await().getOrDefault(AppConfig())
            val cats = catsDeferred.await().getOrDefault(emptyList())
            var matches = matchesDeferred.await().getOrDefault(emptyList())
            val notifs = notifsDeferred.await().getOrDefault(emptyList())
            val session = sessionDeferred.await()

            var userProfile: UserProfile? = null
            var transactions = emptyList<TransactionItem>()
            var banned = false

            if (session != null) {
                val profileResult = repository.loadUserProfile(session)
                profileResult.onSuccess { profile ->
                    if (profile.banned) {
                        banned = true
                        repository.logout()
                    } else {
                        userProfile = profile
                        matches = repository.loadRoomsForJoinedMatches(
                            matches = matches,
                            joinedIds = profile.joinedMatchIds,
                            idToken = session.idToken
                        )
                        transactions = repository.loadTransactions(session).getOrDefault(emptyList())
                    }
                }
            }

            val elapsed = System.currentTimeMillis() - startMs
            if (elapsed < 900L) {
                delay(900L - elapsed)
            }

            _uiState.update {
                it.copy(
                    isSplashVisible = false,
                    isLoadingHome = false,
                    config = config,
                    categories = cats,
                    matches = matches,
                    notifications = notifs,
                    hasUnreadNotif = notifs.isNotEmpty(),
                    session = if (banned) null else session,
                    userProfile = if (banned) null else userProfile,
                    transactions = transactions,
                    bannedAlertVisible = banned
                )
            }

            if (!noticeShownOnLaunch && (config.notice.isNotBlank() || config.socialLinks.isNotEmpty())) {
                noticeShownOnLaunch = true
                delay(1200L)
                if (_uiState.value.activeSheet == ActiveSheet.None) {
                    _uiState.update { it.copy(activeSheet = ActiveSheet.Notice) }
                }
            }
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingHome = true) }
            val config = repository.loadConfig().getOrElse { _uiState.value.config }
            val cats = repository.loadCategories().getOrElse { _uiState.value.categories }
            var matches = repository.loadMatches().getOrElse { _uiState.value.matches }
            val notifs = repository.loadNotifications().getOrElse { _uiState.value.notifications }
            val session = repository.getValidSession()

            var profile = _uiState.value.userProfile
            var trx = _uiState.value.transactions
            if (session != null) {
                repository.loadUserProfile(session).onSuccess { loaded ->
                    if (loaded.banned) {
                        repository.logout()
                        _uiState.update {
                            it.copy(session = null, userProfile = null, transactions = emptyList(), bannedAlertVisible = true)
                        }
                        return@onSuccess
                    }
                    profile = loaded
                    matches = repository.loadRoomsForJoinedMatches(matches, loaded.joinedMatchIds, session.idToken)
                    trx = repository.loadTransactions(session).getOrElse { trx }
                }
            }

            _uiState.update {
                it.copy(
                    isLoadingHome = false,
                    config = config,
                    categories = cats,
                    matches = matches,
                    notifications = notifs,
                    session = session,
                    userProfile = profile,
                    transactions = trx
                )
            }
        }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.lang == "bn") "en" else "bn"
        viewModelScope.launch {
            sessionStore.setLanguage(next)
            _uiState.update { it.copy(lang = next) }
        }
    }

    fun openCategory(categoryName: String, isOther: Boolean) {
        _uiState.update {
            it.copy(selectedCategoryName = categoryName, selectedCategoryIsOther = isOther)
        }
    }

    fun requireLogin(onAuthenticated: () -> Unit) {
        if (_uiState.value.isLoggedIn) {
            onAuthenticated()
        } else {
            pendingAfterLogin = onAuthenticated
            _uiState.update { it.copy(activeSheet = ActiveSheet.Auth(isRegister = false)) }
        }
    }

    fun openSheet(sheet: ActiveSheet) {
        if (sheet == ActiveSheet.Notifications) {
            _uiState.update { it.copy(hasUnreadNotif = false, activeSheet = sheet) }
        } else if (sheet == ActiveSheet.Leaderboard) {
            _uiState.update { it.copy(activeSheet = sheet) }
            loadLeaderboard()
        } else {
            _uiState.update { it.copy(activeSheet = sheet) }
        }
    }

    fun closeSheet() {
        _uiState.update { it.copy(activeSheet = ActiveSheet.None) }
    }

    fun dismissBannedAlert() {
        _uiState.update { it.copy(bannedAlertVisible = false) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            showToast(tr("Fill all fields"))
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val res = repository.login(email, password)
            res.onSuccess { session ->
                val profileRes = repository.loadUserProfile(session)
                profileRes.onSuccess { profile ->
                    if (profile.banned) {
                        repository.logout()
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                session = null,
                                userProfile = null,
                                activeSheet = ActiveSheet.None,
                                bannedAlertVisible = true
                            )
                        }
                        return@onSuccess
                    }
                    val updatedMatches = repository.loadRoomsForJoinedMatches(
                        _uiState.value.matches,
                        profile.joinedMatchIds,
                        session.idToken
                    )
                    val trx = repository.loadTransactions(session).getOrDefault(emptyList())
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            session = session,
                            userProfile = profile,
                            matches = updatedMatches,
                            transactions = trx,
                            activeSheet = ActiveSheet.None
                        )
                    }
                    showToast(tr("Login Success"))
                    pendingAfterLogin?.invoke()
                    pendingAfterLogin = null
                }.onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false) }
                    showToast(err.message ?: tr("Error"))
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false) }
                showToast(err.message ?: tr("Login failed"))
            }
        }
    }

    fun register(name: String, phone: String, email: String, password: String) {
        if (name.isBlank() || phone.isBlank() || email.isBlank() || password.isBlank()) {
            showToast(tr("Fill all fields"))
            return
        }
        if (phone.trim().length < 11) {
            showToast(tr("Invalid Phone"))
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val res = repository.register(name, phone, email, password)
            res.onSuccess { session ->
                val profile = repository.loadUserProfile(session).getOrNull()
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        session = session,
                        userProfile = profile,
                        transactions = emptyList(),
                        activeSheet = ActiveSheet.None
                    )
                }
                showToast(tr("Account Created!"))
                pendingAfterLogin?.invoke()
                pendingAfterLogin = null
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false) }
                showToast(err.message ?: tr("Registration failed"))
            }
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            showToast(tr("Enter your email first"))
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            repository.sendPasswordReset(email)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false) }
                    showToast(tr("Reset link sent! Check your email (and spam)."))
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false) }
                    showToast(err.message ?: tr("Could not send reset email"))
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            pendingAfterLogin = null
            _uiState.update {
                it.copy(
                    session = null,
                    userProfile = null,
                    transactions = emptyList(),
                    activeSheet = ActiveSheet.None
                )
            }
            showToast(tr("Logged Out"))
        }
    }

    fun confirmJoinMatch(match: TournamentMatch, gameName: String, gameUid: String, agreed: Boolean) {
        val cleanName = gameName.trim()
        val cleanUid = gameUid.trim()
        val user = _uiState.value.userProfile ?: return
        if (cleanName.length < 3) {
            showToast(tr("Name too short!"))
            return
        }
        if (!agreed) {
            showToast(tr("Agree to rules!"))
            return
        }
        if (user.balance < match.fee) {
            showToast(tr("Insufficient Balance!"))
            return
        }

        viewModelScope.launch {
            val session = repository.getValidSession() ?: run {
                openSheet(ActiveSheet.Auth(false))
                return@launch
            }
            _uiState.update { it.copy(isSubmitting = true) }
            repository.joinMatch(session, user, match, cleanName, cleanUid)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, activeSheet = ActiveSheet.None) }
                    showToast(tr("Joined Successfully!"))
                    refreshAll()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false) }
                    showToast(err.message ?: tr("Error"))
                }
        }
    }

    fun submitDeposit(method: String, amountText: String, trxIdText: String) {
        val amount = amountText.trim().toDoubleOrNull()
        val trx = trxIdText.trim()
        if (amount == null || amount <= 0.0) {
            showToast(tr("Enter valid amount"))
            return
        }
        if (!Regex("^[A-Za-z0-9]{6,20}$").matches(trx)) {
            showToast(tr("Invalid TrxID (6-20 letters/numbers)"))
            return
        }
        viewModelScope.launch {
            val session = repository.getValidSession() ?: return@launch
            _uiState.update { it.copy(isSubmitting = true) }
            repository.submitDeposit(session, method, amount, trx)
                .onSuccess {
                    val updatedTrx = repository.loadTransactions(session).getOrElse { _uiState.value.transactions }
                    _uiState.update {
                        it.copy(isSubmitting = false, transactions = updatedTrx, activeSheet = ActiveSheet.None)
                    }
                    showToast(tr("Request Submitted"))
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false) }
                    showToast(err.message ?: tr("Error"))
                }
        }
    }

    fun submitWithdraw(method: String?, amountText: String, numberText: String) {
        val user = _uiState.value.userProfile ?: return
        val amount = amountText.trim().toDoubleOrNull()
        val num = numberText.trim()
        if (amount == null || num.isBlank()) {
            showToast(tr("Fill amount and number"))
            return
        }
        if (method.isNullOrBlank()) {
            showToast(tr("Select bKash, Nagad or Rocket"))
            return
        }
        if (amount < 100.0) {
            showToast(tr("Min withdraw 100 Tk"))
            return
        }
        if (amount > user.balance) {
            showToast(tr("Insufficient Balance"))
            return
        }

        viewModelScope.launch {
            val session = repository.getValidSession() ?: return@launch
            _uiState.update { it.copy(isSubmitting = true) }
            repository.submitWithdraw(session, user, method, amount, num)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, activeSheet = ActiveSheet.None) }
                    showToast(tr("Withdraw Request Sent"))
                    refreshAll()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false) }
                    showToast(err.message ?: tr("Error"))
                }
        }
    }

    fun saveProfile(appName: String, gameName: String, gameUid: String, photoBase64: String?) {
        val user = _uiState.value.userProfile ?: return
        val cleanApp = appName.trim()
        if (cleanApp.length !in 3..20) {
            showToast(tr("App Name: 3-20 Chars"))
            return
        }
        viewModelScope.launch {
            val session = repository.getValidSession() ?: return@launch
            _uiState.update { it.copy(isSubmitting = true) }
            repository.updateProfile(session, user, cleanApp, gameName.trim(), gameUid.trim(), photoBase64)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, activeSheet = ActiveSheet.None) }
                    showToast(tr("Profile Updated!"))
                    refreshAll()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false) }
                    showToast(err.message ?: tr("Error Updating"))
                }
        }
    }

    fun savePaymentSettings(paymentMethod: String, paymentName: String) {
        if (paymentMethod.isBlank()) {
            showToast(tr("Add Number"))
            return
        }
        viewModelScope.launch {
            val session = repository.getValidSession() ?: return@launch
            _uiState.update { it.copy(isSubmitting = true) }
            repository.savePaymentSettings(session, paymentMethod.trim(), paymentName.trim())
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, activeSheet = ActiveSheet.None) }
                    showToast(tr("Payment Info Saved"))
                    refreshAll()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false) }
                    showToast(err.message ?: tr("Error Saving"))
                }
        }
    }

    fun loadLeaderboard() {
        viewModelScope.launch {
            repository.loadLeaderboard(_uiState.value.session?.uid)
                .onSuccess { list -> _uiState.update { it.copy(leaderboard = list) } }
        }
    }

    suspend fun encodeAvatarUnder50Kb(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = getApplication<Application>().contentResolver
            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return@withContext null
            val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@withContext null
            val maxDim = 180
            val scale = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height, 1f)
            val w = (original.width * scale).toInt().coerceAtLeast(1)
            val h = (original.height * scale).toInt().coerceAtLeast(1)
            val scaled = Bitmap.createScaledBitmap(original, w, h, true)

            var quality = 80
            val out = ByteArrayOutputStream()
            do {
                out.reset()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                quality -= 15
            } while (out.size() > 36_000 && quality >= 20)

            val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            "data:image/jpeg;base64,$b64"
        }.getOrNull()
    }

    private fun tr(en: String): String = AppStrings.t(_uiState.value.lang, en)
}
