package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.i18n.AppStrings
import com.example.model.TournamentMatch
import com.example.model.TransactionItem
import com.example.ui.MainUiState
import com.example.ui.components.GlassCard
import com.example.ui.theme.DangerCoral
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.WarningAmber

@Composable
fun MyMatchesScreen(
    uiState: MainUiState,
    initialShowHistory: Boolean = false,
    onCopyText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showHistory by rememberSaveable(initialShowHistory) { mutableStateOf(initialShowHistory) }
    val clipboard = LocalClipboardManager.current

    val joinedMatches = uiState.matches.filter { it.id in uiState.joinedMatchIds }
    val displayMatches = if (showHistory) {
        joinedMatches.filter { it.isCompleted }
    } else {
        joinedMatches
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 14.dp)
        ) {
            Text(
                text = AppStrings.t(uiState.lang, "My Matches"),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                text = AppStrings.t(uiState.lang, "Track your games"),
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
            Spacer(Modifier.height(14.dp))

            GlassCard(
                cornerRadius = 14.dp,
                borderColor = GlassBorder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MatchTabButton(
                        title = AppStrings.t(uiState.lang, "Upcoming"),
                        icon = Icons.Default.CalendarMonth,
                        selected = !showHistory,
                        onClick = { showHistory = false },
                        testTag = "tab_upcoming",
                        modifier = Modifier.weight(1f)
                    )
                    MatchTabButton(
                        title = AppStrings.t(uiState.lang, "History"),
                        icon = Icons.Default.History,
                        selected = showHistory,
                        onClick = { showHistory = true },
                        testTag = "tab_history",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (displayMatches.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 80.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = null,
                        tint = GoldBright.copy(alpha = 0.7f),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = AppStrings.t(uiState.lang, "No matches found"),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextMuted
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize()
            ) {
                items(displayMatches, key = { it.id }) { match ->
                    MyMatchItemCard(
                        match = match,
                        lang = uiState.lang,
                        onCopy = { value ->
                            clipboard.setText(AnnotatedString(value))
                            onCopyText(value)
                        },
                        modifier = Modifier.widthIn(max = 600.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchTabButton(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(44.dp)
            .clip(shape)
            .background(
                brush = if (selected) {
                    Brush.linearGradient(listOf(GoldBright, GoldMid))
                } else {
                    Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) GoldOnButton else TextMuted,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) GoldOnButton else TextMuted
        )
    }
}

@Composable
private fun MyMatchItemCard(
    match: TournamentMatch,
    lang: String,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        cornerRadius = 22.dp,
        borderColor = GoldRim,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        if (match.imgUrl.isNotBlank()) {
                            AsyncImage(
                                model = match.imgUrl,
                                contentDescription = match.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.SportsEsports,
                                contentDescription = null,
                                tint = GoldBright
                            )
                        }
                    }
                    Column {
                        Text(
                            text = match.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = match.timeLabel.ifBlank { AppStrings.t(lang, "Upcoming") },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                }

                Surface(
                    color = if (match.isCompleted) {
                        EmeraldSuccess.copy(alpha = 0.24f)
                    } else {
                        WarningAmber.copy(alpha = 0.24f)
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        if (match.isCompleted) EmeraldMint.copy(alpha = 0.6f) else WarningAmber.copy(alpha = 0.6f)
                    )
                ) {
                    Text(
                        text = AppStrings.t(lang, if (match.isCompleted) "FINISHED" else "JOINED"),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (match.isCompleted) EmeraldMint else WarningAmber,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            if (match.isCompleted) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(GoldMid.copy(alpha = 0.18f))
                        .border(1.dp, GoldRim, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = AppStrings.t(lang, "WINNER"),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Text(
                        text = match.winnerName.ifBlank { "Pending" },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = GoldBright
                    )
                    Text(
                        text = "+৳${match.prize}",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldMint
                    )
                }
            } else if (match.roomId.isNotBlank() || match.roomPass.isNotBlank()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, EmeraldMint.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LockOpen,
                            contentDescription = null,
                            tint = EmeraldMint,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = AppStrings.t(lang, "Room Credentials"),
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldMint
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CredentialBox(
                            label = AppStrings.t(lang, "Room ID"),
                            value = match.roomId,
                            copyLabel = AppStrings.t(lang, "COPY"),
                            onClick = { onCopy(match.roomId) },
                            modifier = Modifier.weight(1f)
                        )
                        CredentialBox(
                            label = AppStrings.t(lang, "Password"),
                            value = match.roomPass,
                            copyLabel = AppStrings.t(lang, "COPY"),
                            onClick = { onCopy(match.roomPass) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = AppStrings.t(lang, "ID & Pass will appear here 10 mins before match."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun CredentialBox(
    label: String,
    value: String,
    copyLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(10.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            fontSize = 10.sp
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value.ifBlank { "---" },
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = TextPrimary
        )
        Text(
            text = copyLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = GoldBright
        )
    }
}

@Composable
fun WalletScreen(
    uiState: MainUiState,
    onAddMoneyClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onSupportClick: () -> Unit,
    onCopyPlayerId: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val playerId = uiState.userProfile?.shortPlayerId ?: "---"

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Box(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF4C1D95), Color(0xFFBE185D), GoldDeep)
                        )
                    )
                    .border(1.dp, GoldBright.copy(alpha = 0.65f), RoundedCornerShape(26.dp))
                    .padding(22.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = AppStrings.t(uiState.lang, "Total Balance"),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Text(
                        text = "৳ ${String.format("%.2f", uiState.balance)}",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = Color.White
                    )

                    Surface(
                        color = Color.Black.copy(alpha = 0.30f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier
                            .clickable {
                                clipboard.setText(AnnotatedString(playerId))
                                onCopyPlayerId(playerId)
                            }
                            .testTag("wallet_player_id_chip")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = AppStrings.playerIdLabel(uiState.lang, playerId),
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Player ID",
                                tint = GoldBright,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                WalletActionTile(
                    title = AppStrings.t(uiState.lang, "Add Money"),
                    icon = Icons.Default.Add,
                    gradientColors = listOf(Color(0xFF4ADE80), Color(0xFF16A34A)),
                    onClick = onAddMoneyClick,
                    testTag = "wallet_add_money_button",
                    modifier = Modifier.weight(1f)
                )
                WalletActionTile(
                    title = AppStrings.t(uiState.lang, "Withdraw"),
                    icon = Icons.Default.ArrowDownward,
                    gradientColors = listOf(Color(0xFFFB923C), Color(0xFFEA580C)),
                    onClick = onWithdrawClick,
                    testTag = "wallet_withdraw_button",
                    modifier = Modifier.weight(1f)
                )
                WalletActionTile(
                    title = AppStrings.t(uiState.lang, "Support"),
                    icon = Icons.Default.HeadsetMic,
                    gradientColors = listOf(Color(0xFF60A5FA), Color(0xFF2563EB)),
                    onClick = onSupportClick,
                    testTag = "wallet_support_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            ) {
                Text(
                    text = AppStrings.t(uiState.lang, "Transactions"),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }
        }

        if (uiState.transactions.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = AppStrings.t(uiState.lang, "No transactions"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    )
                }
            }
        } else {
            items(uiState.transactions, key = { it.id }) { trx ->
                TransactionRow(
                    trx = trx,
                    lang = uiState.lang,
                    modifier = Modifier.widthIn(max = 600.dp)
                )
            }
        }
    }
}

@Composable
private fun WalletActionTile(
    title: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    GlassCard(
        cornerRadius = 22.dp,
        borderColor = GlassBorder,
        onClick = onClick,
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 6.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(gradientColors))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TransactionRow(
    trx: TransactionItem,
    lang: String,
    modifier: Modifier = Modifier
) {
    val isDeposit = trx.type.equals("deposit", ignoreCase = true)
    val isWithdraw = trx.type.equals("withdraw", ignoreCase = true)

    val icon = when {
        isDeposit -> Icons.Default.ArrowDownward
        isWithdraw -> Icons.Default.ArrowUpward
        else -> Icons.Default.SportsEsports
    }
    val iconColor = when {
        isDeposit -> EmeraldMint
        isWithdraw -> DangerSoft
        else -> NeonCyan
    }
    val statusColor = when (trx.status.lowercase()) {
        "success", "approved" -> EmeraldMint
        "rejected" -> DangerSoft
        else -> WarningAmber
    }

    GlassCard(
        cornerRadius = 18.dp,
        borderColor = GlassBorder,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconColor.copy(alpha = 0.22f))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor
                    )
                }
                Column {
                    Text(
                        text = AppStrings.translateTrxTitle(lang, trx.title),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = trx.date,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = trx.signedAmount,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = JetBrainsMonoFontFamily
                    ),
                    color = when {
                        isDeposit -> EmeraldMint
                        isWithdraw -> DangerCoral
                        else -> TextPrimary
                    }
                )
                Surface(
                    color = statusColor.copy(alpha = 0.20f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = AppStrings.t(lang, trx.status.lowercase()).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColor,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
