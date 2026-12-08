package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.i18n.AppStrings
import com.example.model.SocialLink
import com.example.model.SocialPlatform
import com.example.model.TournamentMatch
import com.example.ui.ActiveSheet
import com.example.ui.MainUiState
import com.example.ui.components.AppAvatar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlossyGoldButton
import com.example.ui.theme.BgAbyss
import com.example.ui.theme.BgDeep
import com.example.ui.theme.BgVoid
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldMid
import com.example.ui.theme.GoldOnButton
import com.example.ui.theme.GoldRim
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonLive
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.launch

@Composable
fun AppDrawerContent(
    uiState: MainUiState,
    onLoginClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onWalletClick: () -> Unit,
    onMyMatchesClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSupportClick: () -> Unit,
    onRulesClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(308.dp)
            .background(Brush.verticalGradient(listOf(BgVoid, BgAbyss, BgDeep)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 24.dp)
    ) {
        if (!uiState.isLoggedIn) {
            GlassCard(cornerRadius = 20.dp, borderColor = GoldRim) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AppAvatar(photoUrl = "", name = "G", size = 56.dp)
                        Column {
                            Text(
                                text = AppStrings.t(uiState.lang, "Guest User"),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = AppStrings.t(uiState.lang, "Login to participate"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    GlossyGoldButton(
                        text = AppStrings.t(uiState.lang, "Login / Sign Up"),
                        onClick = onLoginClick,
                        testTag = "drawer_login_button"
                    )
                }
            }
        } else {
            val user = uiState.userProfile
            GlassCard(cornerRadius = 22.dp, borderColor = GoldRim) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            AppAvatar(
                                photoUrl = user?.photoUrl.orEmpty(),
                                name = user?.appName ?: "Player",
                                size = 56.dp
                            )
                            Column {
                                Text(
                                    text = user?.appName ?: "Player",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = user?.maskedPhone?.ifBlank { AppStrings.t(uiState.lang, "Not Set") }
                                        ?: AppStrings.t(uiState.lang, "Not Set"),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = TextMuted
                                )
                            }
                        }

                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clickable(onClick = onEditProfileClick)
                                .testTag("drawer_edit_profile_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = GoldBright,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = AppStrings.t(uiState.lang, "Edit"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppStrings.t(uiState.lang, "Game Name").uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                            Text(
                                text = user?.gameName?.ifBlank { AppStrings.t(uiState.lang, "Not Set") }
                                    ?: AppStrings.t(uiState.lang, "Not Set"),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = GoldBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = AppStrings.t(uiState.lang, "UID").uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                            Text(
                                text = user?.gameUid?.ifBlank { "---" } ?: "---",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = GoldBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        VerificationPill(
                            label = AppStrings.t(uiState.lang, "Phone"),
                            verified = !(user?.phone.isNullOrBlank()),
                            modifier = Modifier.weight(1f)
                        )
                        VerificationPill(
                            label = AppStrings.t(uiState.lang, "UID"),
                            verified = user?.isUidVerified == true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF4C1D95), Color(0xFFBE185D), GoldDeep)
                                )
                            )
                            .border(1.dp, GoldRim, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(
                                text = AppStrings.t(uiState.lang, "Total Balance"),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "৳ ${String.format("%.2f", uiState.balance)}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = Color.White
                            )
                        }
                        Surface(
                            color = Color.Black.copy(alpha = 0.28f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.clickable(onClick = onWalletClick)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = AppStrings.t(uiState.lang, "Go to Wallet"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DrawerStatTile(
                            value = (user?.matchesPlayed ?: 0).toString(),
                            label = AppStrings.t(uiState.lang, "Matches"),
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        DrawerStatTile(
                            value = (user?.matchesWon ?: 0).toString(),
                            label = AppStrings.t(uiState.lang, "Won"),
                            color = GoldBright,
                            modifier = Modifier.weight(1f)
                        )
                        DrawerStatTile(
                            value = "৳${(user?.totalEarned ?: 0.0).toInt()}",
                            label = AppStrings.t(uiState.lang, "Earned"),
                            color = EmeraldMint,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        DrawerSectionLabel(AppStrings.t(uiState.lang, "Shortcuts"))
        DrawerMenuItem(
            icon = Icons.Default.Today,
            label = AppStrings.t(uiState.lang, "My Matches"),
            tint = GoldBright,
            onClick = onMyMatchesClick
        )
        DrawerMenuItem(
            icon = Icons.Default.History,
            label = AppStrings.t(uiState.lang, "Match History"),
            tint = NeonCyan,
            onClick = onHistoryClick
        )
        DrawerMenuItem(
            icon = Icons.Default.Leaderboard,
            label = AppStrings.t(uiState.lang, "Leaderboard"),
            tint = GoldBright,
            onClick = onLeaderboardClick
        )

        Spacer(Modifier.height(14.dp))
        DrawerSectionLabel(AppStrings.t(uiState.lang, "Support & Settings"))
        DrawerMenuItem(
            icon = Icons.Default.Security,
            label = AppStrings.t(uiState.lang, "Security & Payment"),
            tint = TextMuted,
            onClick = onSettingsClick
        )
        DrawerMenuItem(
            icon = Icons.Default.HeadsetMic,
            label = AppStrings.t(uiState.lang, "Help Center"),
            tint = EmeraldMint,
            onClick = onSupportClick
        )
        DrawerMenuItem(
            icon = Icons.Default.Groups,
            label = AppStrings.t(uiState.lang, "Join Community"),
            tint = NeonCyan,
            onClick = onSupportClick
        )
        DrawerMenuItem(
            icon = Icons.Default.Description,
            label = AppStrings.t(uiState.lang, "Match Rules"),
            tint = TextMuted,
            onClick = onRulesClick
        )

        if (uiState.isLoggedIn) {
            Spacer(Modifier.height(14.dp))
            DrawerSectionLabel(AppStrings.t(uiState.lang, "Account"))
            DrawerMenuItem(
                icon = Icons.AutoMirrored.Filled.Logout,
                label = AppStrings.t(uiState.lang, "Logout"),
                tint = DangerSoft,
                labelColor = DangerSoft,
                onClick = onLogoutClick
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun VerificationPill(label: String, verified: Boolean, modifier: Modifier = Modifier) {
    Surface(
        color = if (verified) EmeraldSuccess.copy(alpha = 0.22f) else DangerSoft.copy(alpha = 0.16f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (verified) EmeraldMint.copy(alpha = 0.5f) else DangerSoft.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp)
        ) {
            Icon(
                imageVector = if (verified) Icons.Default.CheckCircle else Icons.Default.Cancel,
                contentDescription = null,
                tint = if (verified) EmeraldMint else DangerSoft,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (verified) EmeraldMint else DangerSoft
            )
        }
    }
}

@Composable
private fun DrawerStatTile(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun DrawerSectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        ),
        color = TextMuted,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
    )
}

@Composable
private fun DrawerMenuItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    labelColor: Color = TextPrimary,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = labelColor
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveSheetHost(
    uiState: MainUiState,
    onDismiss: () -> Unit,
    onToggleLang: () -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, String) -> Unit,
    onForgotPassword: (String) -> Unit,
    onJoinConfirm: (TournamentMatch, String, String, Boolean) -> Unit,
    onDepositSubmit: (String, String, String) -> Unit,
    onWithdrawSubmit: (String?, String, String) -> Unit,
    onSaveProfile: (String, String, String, String?) -> Unit,
    onSavePaymentSettings: (String, String) -> Unit,
    onEncodeAvatar: suspend (Uri) -> String?,
    onCopiedToast: () -> Unit
) {
    val active = uiState.activeSheet
    if (active == ActiveSheet.None) return

    if (active == ActiveSheet.Notice) {
        NoticeDialog(uiState = uiState, onDismiss = onDismiss)
        return
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceCard,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 32.dp)
        ) {
            when (active) {
                is ActiveSheet.Auth -> AuthSheetContent(
                    uiState = uiState,
                    initialRegister = active.isRegister,
                    onToggleLang = onToggleLang,
                    onLogin = onLogin,
                    onRegister = onRegister,
                    onForgotPassword = onForgotPassword,
                    onClose = onDismiss
                )
                is ActiveSheet.Notifications -> NotificationsSheetContent(uiState, onDismiss)
                is ActiveSheet.SupportLinks -> SupportLinksSheetContent(uiState)
                is ActiveSheet.Rules -> RulesSheetContent(uiState, onDismiss)
                is ActiveSheet.JoinMatch -> JoinMatchSheetContent(
                    uiState = uiState,
                    match = active.match,
                    onConfirm = onJoinConfirm,
                    onClose = onDismiss
                )
                is ActiveSheet.Deposit -> DepositSheetContent(
                    uiState = uiState,
                    onSubmit = onDepositSubmit,
                    onCopied = onCopiedToast,
                    onClose = onDismiss
                )
                is ActiveSheet.Withdraw -> WithdrawSheetContent(
                    uiState = uiState,
                    onSubmit = onWithdrawSubmit,
                    onClose = onDismiss
                )
                is ActiveSheet.EditProfile -> EditProfileSheetContent(
                    uiState = uiState,
                    onEncodeAvatar = onEncodeAvatar,
                    onSave = onSaveProfile,
                    onClose = onDismiss
                )
                is ActiveSheet.Settings -> SettingsSheetContent(
                    uiState = uiState,
                    onSave = onSavePaymentSettings
                )
                is ActiveSheet.Leaderboard -> LeaderboardSheetContent(uiState)
                else -> Unit
            }
        }
    }
}

@Composable
private fun NoticeDialog(uiState: MainUiState, onDismiss: () -> Unit) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            cornerRadius = 26.dp,
            borderColor = GoldRim,
            modifier = Modifier
                .fillMaxWidth()
                .background(BgAbyss, RoundedCornerShape(26.dp))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(GoldMid, NeonLive)))
                ) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = AppStrings.t(uiState.lang, "Announcement"),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = uiState.config.notice.ifBlank {
                        "Welcome to Nmh FF tonamant! Join matches and win big prizes."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
                if (uiState.config.socialLinks.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.config.socialLinks.forEach { link ->
                            SocialLinkButton(link = link) {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.url)))
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                GlossyGoldButton(
                    text = AppStrings.t(uiState.lang, "Okay, Got it"),
                    onClick = onDismiss,
                    testTag = "notice_dismiss_button"
                )
            }
        }
    }
}

@Composable
private fun AuthSheetContent(
    uiState: MainUiState,
    initialRegister: Boolean,
    onToggleLang: () -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, String) -> Unit,
    onForgotPassword: (String) -> Unit,
    onClose: () -> Unit
) {
    var isRegister by rememberSaveable(initialRegister) { mutableStateOf(initialRegister) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = Color.White.copy(alpha = 0.14f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GoldRim),
            modifier = Modifier.clickable(onClick = onToggleLang)
        ) {
            Text(
                text = if (uiState.lang == "bn") "EN" else "বাং",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = GoldBright,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
        IconButton(onClick = onClose) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(listOf(GoldMid, NeonLive)))
        ) {
            Icon(
                imageVector = Icons.Default.SportsEsports,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Nmh FF tonamant",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
            color = GoldBright
        )
        Text(
            text = AppStrings.t(uiState.lang, "Login to play matches & win"),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
    }

    Spacer(Modifier.height(18.dp))

    if (!isRegister) {
        EsportsField(
            value = email,
            onValueChange = { email = it },
            label = AppStrings.t(uiState.lang, "Email Address"),
            keyboardType = KeyboardType.Email,
            testTag = "auth_login_email"
        )
        Spacer(Modifier.height(10.dp))
        EsportsField(
            value = password,
            onValueChange = { password = it },
            label = AppStrings.t(uiState.lang, "Password"),
            isPassword = true,
            testTag = "auth_login_password"
        )
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            TextButton(onClick = { onForgotPassword(email) }) {
                Text(
                    text = AppStrings.t(uiState.lang, "Forgot password?"),
                    color = GoldBright,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
        GlossyGoldButton(
            text = AppStrings.t(uiState.lang, "Login Now"),
            enabled = !uiState.isSubmitting,
            onClick = { onLogin(email, password) },
            testTag = "auth_login_submit"
        )
        Spacer(Modifier.height(14.dp))
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = AppStrings.t(uiState.lang, "Don't have an account?"),
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
            TextButton(onClick = { isRegister = true }) {
                Text(
                    text = AppStrings.t(uiState.lang, "Sign Up"),
                    color = GoldBright,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    } else {
        EsportsField(
            value = fullName,
            onValueChange = { fullName = it },
            label = AppStrings.t(uiState.lang, "Full Name"),
            testTag = "auth_reg_name"
        )
        Spacer(Modifier.height(10.dp))
        EsportsField(
            value = phone,
            onValueChange = { phone = it },
            label = AppStrings.t(uiState.lang, "Phone"),
            keyboardType = KeyboardType.Phone,
            testTag = "auth_reg_phone"
        )
        Spacer(Modifier.height(10.dp))
        EsportsField(
            value = email,
            onValueChange = { email = it },
            label = AppStrings.t(uiState.lang, "Email"),
            keyboardType = KeyboardType.Email,
            testTag = "auth_reg_email"
        )
        Spacer(Modifier.height(10.dp))
        EsportsField(
            value = password,
            onValueChange = { password = it },
            label = AppStrings.t(uiState.lang, "Password"),
            isPassword = true,
            testTag = "auth_reg_password"
        )
        Spacer(Modifier.height(16.dp))
        GlossyGoldButton(
            text = AppStrings.t(uiState.lang, "Create Account"),
            enabled = !uiState.isSubmitting,
            onClick = { onRegister(fullName, phone, email, password) },
            testTag = "auth_reg_submit"
        )
        Spacer(Modifier.height(12.dp))
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = AppStrings.t(uiState.lang, "Already have an account?"),
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
            TextButton(onClick = { isRegister = false }) {
                Text(
                    text = AppStrings.t(uiState.lang, "Login"),
                    color = GoldBright,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun NotificationsSheetContent(uiState: MainUiState, onClose: () -> Unit) {
    SheetHeader(title = AppStrings.t(uiState.lang, "Notifications"), onClose = onClose)
    Spacer(Modifier.height(12.dp))
    if (uiState.notifications.isEmpty()) {
        Text(
            text = AppStrings.t(uiState.lang, "No notifications found"),
            style = MaterialTheme.typography.bodyLarge,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            uiState.notifications.forEach { n ->
                GlassCard(cornerRadius = 16.dp, borderColor = GlassBorder) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Text(
                            text = n.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldBright
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = n.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        if (n.date.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = n.date,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                modifier = Modifier.align(Alignment.End)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportLinksSheetContent(uiState: MainUiState) {
    val context = LocalContext.current
    Text(
        text = AppStrings.t(uiState.lang, "Support & Contact"),
        style = MaterialTheme.typography.headlineSmall,
        color = TextPrimary
    )
    Spacer(Modifier.height(14.dp))
    if (uiState.config.socialLinks.isEmpty()) {
        Text(
            text = AppStrings.t(uiState.lang, "No contact links yet."),
            style = MaterialTheme.typography.bodyLarge,
            color = TextMuted
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            uiState.config.socialLinks.forEach { link ->
                SocialLinkButton(link = link) {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.url)))
                    }
                }
            }
        }
    }
}

@Composable
private fun SocialLinkButton(link: SocialLink, onClick: () -> Unit) {
    val bgColor = when (link.platform) {
        SocialPlatform.TELEGRAM -> Color(0xFF229ED9)
        SocialPlatform.WHATSAPP -> Color(0xFF25D366)
        SocialPlatform.YOUTUBE -> Color(0xFFFF0000)
        SocialPlatform.FACEBOOK -> Color(0xFF1877F2)
        SocialPlatform.TIKTOK -> Color(0xFF1F2937)
        SocialPlatform.INSTAGRAM -> Color(0xFFE1306C)
        SocialPlatform.DISCORD -> Color(0xFF5865F2)
        SocialPlatform.WEBSITE -> Color(0xFF0EA5E9)
    }
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bgColor, contentColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Icon(imageVector = Icons.Default.Language, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text = link.name, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun RulesSheetContent(uiState: MainUiState, onClose: () -> Unit) {
    Text(
        text = AppStrings.t(uiState.lang, "Fair Play Rules"),
        style = MaterialTheme.typography.headlineSmall,
        color = GoldBright
    )
    Spacer(Modifier.height(14.dp))
    GlassCard(cornerRadius = 16.dp, borderColor = GlassBorder) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            uiState.config.rules.forEachIndexed { index, rule ->
                Text(
                    text = "${index + 1}. $rule",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
            }
        }
    }
    Spacer(Modifier.height(18.dp))
    GlossyGoldButton(text = AppStrings.t(uiState.lang, "I Understand"), onClick = onClose)
}

@Composable
private fun JoinMatchSheetContent(
    uiState: MainUiState,
    match: TournamentMatch,
    onConfirm: (TournamentMatch, String, String, Boolean) -> Unit,
    onClose: () -> Unit
) {
    var gameName by rememberSaveable(match.id) { mutableStateOf(uiState.userProfile?.gameName.orEmpty()) }
    var gameUid by rememberSaveable(match.id) { mutableStateOf(uiState.userProfile?.gameUid.orEmpty()) }
    var agreed by rememberSaveable(match.id) { mutableStateOf(false) }

    val hasEnoughBalance = uiState.balance >= match.fee

    SheetHeader(title = AppStrings.t(uiState.lang, "Confirm Join"), onClose = onClose)
    Spacer(Modifier.height(6.dp))
    Text(text = match.title, style = MaterialTheme.typography.titleMedium, color = GoldBright)
    Spacer(Modifier.height(12.dp))

    GlassCard(cornerRadius = 14.dp, borderColor = GlassBorder) {
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            SummaryCol(AppStrings.t(uiState.lang, "Type"), match.type, GoldBright)
            SummaryCol(AppStrings.t(uiState.lang, "Map"), match.map, GoldBright)
            SummaryCol(AppStrings.t(uiState.lang, "Prize"), "৳${match.prize}", EmeraldMint)
        }
    }

    Spacer(Modifier.height(14.dp))
    EsportsField(
        value = gameName,
        onValueChange = { gameName = it },
        label = "${AppStrings.t(uiState.lang, "Game Username")} *",
        testTag = "join_game_name_input"
    )
    Spacer(Modifier.height(10.dp))
    EsportsField(
        value = gameUid,
        onValueChange = { gameUid = it },
        label = AppStrings.t(uiState.lang, "Game UID (Optional)"),
        keyboardType = KeyboardType.Number,
        testTag = "join_game_uid_input"
    )

    Spacer(Modifier.height(14.dp))
    Text(
        text = AppStrings.t(uiState.lang, "Match Rules"),
        style = MaterialTheme.typography.titleSmall,
        color = GoldBright
    )
    Spacer(Modifier.height(6.dp))
    GlassCard(cornerRadius = 14.dp, borderColor = GlassBorder) {
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 140.dp)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            uiState.config.rules.forEachIndexed { idx, r ->
                Text(text = "${idx + 1}. $r", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            }
        }
    }

    Spacer(Modifier.height(10.dp))
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { agreed = !agreed }
    ) {
        Checkbox(
            checked = agreed,
            onCheckedChange = { agreed = it },
            colors = CheckboxDefaults.colors(checkedColor = GoldBright, checkmarkColor = GoldOnButton)
        )
        Text(
            text = AppStrings.t(uiState.lang, "I agree to the match rules & fair play policy."),
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )
    }

    Spacer(Modifier.height(8.dp))
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Text(text = AppStrings.t(uiState.lang, "Entry Fee"), style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(
                text = "৳ ${match.feeDisplay}",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = GoldBright
            )
        }
        Text(
            text = "${AppStrings.t(uiState.lang, "Wallet")}: ৳${String.format("%.0f", uiState.balance)} " +
                if (hasEnoughBalance) "(OK)" else "(Low)",
            style = MaterialTheme.typography.labelLarge,
            color = if (hasEnoughBalance) EmeraldMint else DangerSoft
        )
    }

    Spacer(Modifier.height(14.dp))
    GlossyGoldButton(
        text = if (hasEnoughBalance) {
            AppStrings.t(uiState.lang, "Pay & Join")
        } else {
            AppStrings.t(uiState.lang, "Insufficient Balance")
        },
        enabled = agreed && hasEnoughBalance && !uiState.isSubmitting,
        onClick = { onConfirm(match, gameName, gameUid, agreed) },
        testTag = "join_pay_confirm_button"
    )
}

@Composable
private fun DepositSheetContent(
    uiState: MainUiState,
    onSubmit: (String, String, String) -> Unit,
    onCopied: () -> Unit,
    onClose: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var method by rememberSaveable { mutableStateOf("bKash") }
    var amount by rememberSaveable { mutableStateOf("") }
    var trxId by rememberSaveable { mutableStateOf("") }

    val personalNumber = uiState.config.numberForMethod(method)

    SheetHeader(title = AppStrings.t(uiState.lang, "Add Money"), onClose = onClose)
    Spacer(Modifier.height(12.dp))

    MethodChipRow(selected = method, onSelect = { method = it })
    Spacer(Modifier.height(12.dp))
    Text(
        text = "${AppStrings.t(uiState.lang, "Choose a method, then send money to the number below.")} " +
            AppStrings.t(uiState.lang, "Send Money (Personal) Only."),
        style = MaterialTheme.typography.bodyMedium,
        color = TextMuted
    )
    Spacer(Modifier.height(12.dp))

    GlassCard(cornerRadius = 14.dp, borderColor = GoldRim) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Column {
                Text(
                    text = AppStrings.t(uiState.lang, "Personal Number").uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Text(
                    text = personalNumber,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = GoldBright
                )
            }
            IconButton(
                onClick = {
                    clipboard.setText(AnnotatedString(personalNumber))
                    onCopied()
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = GoldBright)
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    EsportsField(
        value = amount,
        onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' } },
        label = AppStrings.t(uiState.lang, "Amount Sent (e.g. 100)"),
        keyboardType = KeyboardType.Number,
        testTag = "deposit_amount_input"
    )
    Spacer(Modifier.height(10.dp))
    EsportsField(
        value = trxId,
        onValueChange = { trxId = it },
        label = AppStrings.t(uiState.lang, "TrxID (Required)"),
        testTag = "deposit_trx_input"
    )
    Spacer(Modifier.height(16.dp))
    GlossyGoldButton(
        text = AppStrings.t(uiState.lang, "Verify Payment"),
        enabled = !uiState.isSubmitting,
        onClick = { onSubmit(method, amount, trxId) },
        testTag = "deposit_submit_button"
    )
}

@Composable
private fun WithdrawSheetContent(
    uiState: MainUiState,
    onSubmit: (String?, String, String) -> Unit,
    onClose: () -> Unit
) {
    var method by rememberSaveable { mutableStateOf<String?>(null) }
    var amount by rememberSaveable { mutableStateOf("") }
    var number by rememberSaveable {
        mutableStateOf(uiState.userProfile?.paymentMethod.orEmpty())
    }

    SheetHeader(title = AppStrings.t(uiState.lang, "Withdraw"), onClose = onClose)
    Spacer(Modifier.height(12.dp))

    GlassCard(cornerRadius = 14.dp, borderColor = GoldRim) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = AppStrings.t(uiState.lang, "Available Balance"),
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )
            Text(
                text = "৳ ${String.format("%.2f", uiState.balance)}",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontFamily = JetBrainsMonoFontFamily
                ),
                color = GoldBright
            )
        }
    }

    Spacer(Modifier.height(14.dp))
    EsportsField(
        value = amount,
        onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' } },
        label = AppStrings.t(uiState.lang, "Amount (min 100)"),
        keyboardType = KeyboardType.Number,
        testTag = "withdraw_amount_input"
    )
    Spacer(Modifier.height(10.dp))
    EsportsField(
        value = number,
        onValueChange = { number = it.filter { ch -> ch.isDigit() } },
        label = AppStrings.t(uiState.lang, "Your bKash/Nagad Number"),
        keyboardType = KeyboardType.Phone,
        testTag = "withdraw_number_input"
    )
    Spacer(Modifier.height(12.dp))
    Text(
        text = AppStrings.t(uiState.lang, "Select Method"),
        style = MaterialTheme.typography.labelLarge,
        color = TextMuted
    )
    Spacer(Modifier.height(8.dp))
    MethodChipRow(selected = method, onSelect = { method = it })
    Spacer(Modifier.height(18.dp))
    GlossyGoldButton(
        text = AppStrings.t(uiState.lang, "Submit Request"),
        enabled = !uiState.isSubmitting,
        onClick = { onSubmit(method, amount, number) },
        testTag = "withdraw_submit_button"
    )
}

@Composable
private fun EditProfileSheetContent(
    uiState: MainUiState,
    onEncodeAvatar: suspend (Uri) -> String?,
    onSave: (String, String, String, String?) -> Unit,
    onClose: () -> Unit
) {
    val user = uiState.userProfile
    val scope = rememberCoroutineScope()
    var appName by rememberSaveable { mutableStateOf(user?.appName.orEmpty()) }
    var gameName by rememberSaveable { mutableStateOf(user?.gameName.orEmpty()) }
    var gameUid by rememberSaveable { mutableStateOf(user?.gameUid.orEmpty()) }
    var tempPhoto by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = onEncodeAvatar(uri)
                if (encoded != null) {
                    tempPhoto = encoded
                }
            }
        }
    }

    SheetHeader(title = AppStrings.t(uiState.lang, "Edit Profile"), onClose = onClose)
    Spacer(Modifier.height(14.dp))

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .clickable {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
                .testTag("edit_avatar_picker")
        ) {
            AppAvatar(
                photoUrl = tempPhoto ?: user?.photoUrl.orEmpty(),
                name = appName.ifBlank { "Player" },
                size = 86.dp
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(GoldBright)
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Pick Photo",
                    tint = GoldOnButton,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    EsportsField(
        value = appName,
        onValueChange = { appName = it },
        label = AppStrings.t(uiState.lang, "App Username"),
        enabled = (user?.nameChangesLeft ?: 2) > 0,
        testTag = "edit_app_name_input"
    )
    Text(
        text = "${AppStrings.t(uiState.lang, "Changes left:")} ${user?.nameChangesLeft ?: 2}",
        style = MaterialTheme.typography.labelSmall,
        color = TextMuted,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        textAlign = TextAlign.End
    )

    Spacer(Modifier.height(12.dp))
    HorizontalDivider(color = GlassBorder)
    Spacer(Modifier.height(12.dp))

    Text(
        text = AppStrings.t(uiState.lang, "Game Information"),
        style = MaterialTheme.typography.titleSmall,
        color = GoldBright
    )
    Spacer(Modifier.height(10.dp))
    EsportsField(
        value = gameName,
        onValueChange = { gameName = it },
        label = AppStrings.t(uiState.lang, "In-Game Name"),
        testTag = "edit_game_name_input"
    )
    Spacer(Modifier.height(10.dp))
    EsportsField(
        value = gameUid,
        onValueChange = { gameUid = it },
        label = AppStrings.t(uiState.lang, "Game UID"),
        keyboardType = KeyboardType.Number,
        enabled = user?.isUidVerified != true,
        testTag = "edit_game_uid_input"
    )

    Spacer(Modifier.height(18.dp))
    GlossyGoldButton(
        text = AppStrings.t(uiState.lang, "Save Changes"),
        enabled = !uiState.isSubmitting,
        onClick = { onSave(appName, gameName, gameUid, tempPhoto) },
        testTag = "edit_profile_save_button"
    )
}

@Composable
private fun SettingsSheetContent(
    uiState: MainUiState,
    onSave: (String, String) -> Unit
) {
    var payMethod by rememberSaveable { mutableStateOf(uiState.userProfile?.paymentMethod.orEmpty()) }
    var payName by rememberSaveable { mutableStateOf(uiState.userProfile?.paymentName.orEmpty()) }

    Text(
        text = AppStrings.t(uiState.lang, "Security & Payment"),
        style = MaterialTheme.typography.headlineSmall,
        color = TextPrimary
    )
    Spacer(Modifier.height(14.dp))
    Text(
        text = AppStrings.t(uiState.lang, "Withdraw Info").uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = TextMuted
    )
    Spacer(Modifier.height(10.dp))
    EsportsField(
        value = payMethod,
        onValueChange = { payMethod = it },
        label = AppStrings.t(uiState.lang, "bKash/Nagad Number"),
        keyboardType = KeyboardType.Phone
    )
    Spacer(Modifier.height(10.dp))
    EsportsField(
        value = payName,
        onValueChange = { payName = it },
        label = AppStrings.t(uiState.lang, "Account Holder Name")
    )
    Spacer(Modifier.height(16.dp))
    GlossyGoldButton(
        text = AppStrings.t(uiState.lang, "Update Payment Info"),
        enabled = !uiState.isSubmitting,
        onClick = { onSave(payMethod, payName) }
    )
}

@Composable
private fun LeaderboardSheetContent(uiState: MainUiState) {
    Text(
        text = AppStrings.t(uiState.lang, "Top Players"),
        style = MaterialTheme.typography.headlineSmall,
        color = GoldBright
    )
    Spacer(Modifier.height(12.dp))
    if (uiState.leaderboard.isEmpty()) {
        Text(
            text = AppStrings.t(uiState.lang, "No data available"),
            style = MaterialTheme.typography.bodyLarge,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            uiState.leaderboard.forEachIndexed { idx, entry ->
                GlassCard(
                    cornerRadius = 14.dp,
                    borderColor = if (entry.isMe) GoldBright else GlassBorder
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "#${idx + 1}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = if (idx < 3) GoldBright else TextMuted
                            )
                            AppAvatar(photoUrl = entry.imgUrl, name = entry.name, size = 40.dp)
                            Column {
                                Text(
                                    text = entry.name + if (entry.isMe) " (You)" else "",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${entry.kills} ${AppStrings.t(uiState.lang, "Kills")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                        Text(
                            text = entry.score.toString(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = GoldBright
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetHeader(title: String, onClose: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        IconButton(onClick = onClose) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
        }
    }
}

@Composable
private fun SummaryCol(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = valueColor
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
private fun MethodChipRow(selected: String?, onSelect: (String) -> Unit) {
    val methods = listOf("bKash", "Nagad", "Rocket")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        methods.forEach { method ->
            val isSelected = selected == method
            Surface(
                color = if (isSelected) GoldBright else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (isSelected) GoldBright else GlassBorder),
                modifier = Modifier
                    .clickable { onSelect(method) }
                    .testTag("method_chip_${method.lowercase()}")
            ) {
                Text(
                    text = method,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) GoldOnButton else TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun EsportsField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val mod = Modifier.fillMaxWidth().let { if (testTag != null) it.testTag(testTag) else it }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        enabled = enabled,
        singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GoldBright,
            unfocusedBorderColor = GlassBorder,
            focusedLabelColor = GoldBright,
            unfocusedLabelColor = TextMuted,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedContainerColor = Color.White.copy(alpha = 0.10f),
            unfocusedContainerColor = Color.White.copy(alpha = 0.08f)
        ),
        modifier = mod
    )
}
