package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.i18n.AppStrings
import com.example.ui.ActiveSheet
import com.example.ui.MainUiState
import com.example.ui.TournamentViewModel
import com.example.ui.components.CosmicEsportsBackdrop
import com.example.ui.screens.ActiveSheetHost
import com.example.ui.screens.AppDrawerContent
import com.example.ui.screens.CategoryMatchesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.BgAbyss
import com.example.ui.theme.BgVoid
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldMid
import com.example.ui.theme.GoldRim
import com.example.ui.theme.NeonLive
import com.example.ui.theme.NmhTournamentTheme
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.launch

const val ROUTE_HOME = "home"
const val ROUTE_MATCHES = "matches"
const val ROUTE_WALLET = "wallet"
const val ROUTE_CATEGORY_MATCHES = "category_matches"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NmhTournamentTheme {
                NmhTournamentApp()
            }
        }
    }
}

@Composable
fun NmhTournamentApp(viewModel: TournamentViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route ?: ROUTE_HOME

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var openMatchesOnHistory by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    if (uiState.bannedAlertVisible) {
        AlertDialog(
            onDismissRequest = viewModel::dismissBannedAlert,
            title = { Text("Account Suspended") },
            text = { Text("Your account has been banned. Contact support.") },
            confirmButton = {
                TextButton(onClick = viewModel::dismissBannedAlert) {
                    Text("OK", color = GoldBright)
                }
            }
        )
    }

    CosmicEsportsBackdrop {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = Color.Transparent,
                    windowInsets = WindowInsets(0, 0, 0, 0)
                ) {
                    AppDrawerContent(
                        uiState = uiState,
                        onLoginClick = {
                            scope.launch { drawerState.close() }
                            viewModel.openSheet(ActiveSheet.Auth(isRegister = false))
                        },
                        onEditProfileClick = {
                            scope.launch { drawerState.close() }
                            viewModel.openSheet(ActiveSheet.EditProfile)
                        },
                        onWalletClick = {
                            scope.launch { drawerState.close() }
                            viewModel.requireLogin {
                                navController.navigate(ROUTE_WALLET) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onMyMatchesClick = {
                            scope.launch { drawerState.close() }
                            viewModel.requireLogin {
                                openMatchesOnHistory = false
                                navController.navigate(ROUTE_MATCHES) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onHistoryClick = {
                            scope.launch { drawerState.close() }
                            viewModel.requireLogin {
                                openMatchesOnHistory = true
                                navController.navigate(ROUTE_MATCHES) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onLeaderboardClick = {
                            scope.launch { drawerState.close() }
                            viewModel.openSheet(ActiveSheet.Leaderboard)
                        },
                        onSettingsClick = {
                            scope.launch { drawerState.close() }
                            viewModel.requireLogin {
                                viewModel.openSheet(ActiveSheet.Settings)
                            }
                        },
                        onSupportClick = {
                            scope.launch { drawerState.close() }
                            viewModel.openSheet(ActiveSheet.SupportLinks)
                        },
                        onRulesClick = {
                            scope.launch { drawerState.close() }
                            viewModel.openSheet(ActiveSheet.Rules)
                        },
                        onLogoutClick = {
                            scope.launch { drawerState.close() }
                            viewModel.logout()
                            navController.navigate(ROUTE_HOME) {
                                popUpTo(ROUTE_HOME) { inclusive = true }
                            }
                        }
                    )
                }
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 600.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavigationRail && currentRoute != ROUTE_CATEGORY_MATCHES) {
                        EsportsNavigationRail(
                            currentRoute = currentRoute,
                            lang = uiState.lang,
                            onNavigate = { route ->
                                if (route == ROUTE_HOME) {
                                    navController.navigate(ROUTE_HOME) {
                                        popUpTo(ROUTE_HOME) { inclusive = true }
                                    }
                                } else {
                                    viewModel.requireLogin {
                                        openMatchesOnHistory = false
                                        navController.navigate(route) {
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            }
                        )
                    }

                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = SurfaceCard,
                                    contentColor = GoldBright,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                            }
                        },
                        topBar = {
                            if (currentRoute != ROUTE_CATEGORY_MATCHES) {
                                EsportsTopBar(
                                    uiState = uiState,
                                    onMenuClick = { scope.launch { drawerState.open() } },
                                    onToggleLang = viewModel::toggleLanguage,
                                    onNotificationsClick = { viewModel.openSheet(ActiveSheet.Notifications) },
                                    onWalletClick = {
                                        viewModel.requireLogin {
                                            navController.navigate(ROUTE_WALLET) {
                                                launchSingleTop = true
                                            }
                                        }
                                    }
                                )
                            }
                        },
                        bottomBar = {
                            if (!useNavigationRail && currentRoute != ROUTE_CATEGORY_MATCHES) {
                                EsportsBottomBar(
                                    currentRoute = currentRoute,
                                    lang = uiState.lang,
                                    onNavigate = { route ->
                                        if (route == ROUTE_HOME) {
                                            navController.navigate(ROUTE_HOME) {
                                                popUpTo(ROUTE_HOME) { inclusive = true }
                                            }
                                        } else {
                                            viewModel.requireLogin {
                                                openMatchesOnHistory = false
                                                navController.navigate(route) {
                                                    launchSingleTop = true
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                        },
                        floatingActionButton = {
                            if (currentRoute != ROUTE_CATEGORY_MATCHES) {
                                FloatingActionButton(
                                    onClick = { viewModel.openSheet(ActiveSheet.SupportLinks) },
                                    containerColor = Color.White,
                                    contentColor = NeonLive,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .border(2.dp, GoldBright, CircleShape)
                                        .testTag("support_fab")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.HeadsetMic,
                                            contentDescription = AppStrings.t(uiState.lang, "Support"),
                                            tint = GoldMid,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldSuccess)
                                                .border(1.5.dp, Color.White, CircleShape)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            composable(ROUTE_HOME) {
                                HomeScreen(
                                    uiState = uiState,
                                    onRefresh = viewModel::refreshAll,
                                    onCategoryClick = { category ->
                                        viewModel.openCategory(category.name, category.isOther)
                                        navController.navigate(ROUTE_CATEGORY_MATCHES)
                                    }
                                )
                            }
                            composable(ROUTE_CATEGORY_MATCHES) {
                                CategoryMatchesScreen(
                                    uiState = uiState,
                                    onBack = { navController.popBackStack() },
                                    onJoinMatch = { match ->
                                        viewModel.requireLogin {
                                            viewModel.openSheet(ActiveSheet.JoinMatch(match))
                                        }
                                    },
                                    modifier = Modifier
                                        .statusBarsPadding()
                                        .navigationBarsPadding()
                                )
                            }
                            composable(ROUTE_MATCHES) {
                                MyMatchesScreen(
                                    uiState = uiState,
                                    initialShowHistory = openMatchesOnHistory,
                                    onCopyText = {
                                        viewModel.showToast(AppStrings.t(uiState.lang, "Copied!"))
                                    }
                                )
                            }
                            composable(ROUTE_WALLET) {
                                WalletScreen(
                                    uiState = uiState,
                                    onAddMoneyClick = {
                                        viewModel.requireLogin {
                                            viewModel.openSheet(ActiveSheet.Deposit)
                                        }
                                    },
                                    onWithdrawClick = {
                                        viewModel.requireLogin {
                                            viewModel.openSheet(ActiveSheet.Withdraw)
                                        }
                                    },
                                    onSupportClick = { viewModel.openSheet(ActiveSheet.SupportLinks) },
                                    onCopyPlayerId = {
                                        viewModel.showToast(AppStrings.t(uiState.lang, "Copied!"))
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        ActiveSheetHost(
            uiState = uiState,
            onDismiss = viewModel::closeSheet,
            onToggleLang = viewModel::toggleLanguage,
            onLogin = viewModel::login,
            onRegister = viewModel::register,
            onForgotPassword = viewModel::sendPasswordReset,
            onJoinConfirm = viewModel::confirmJoinMatch,
            onDepositSubmit = viewModel::submitDeposit,
            onWithdrawSubmit = viewModel::submitWithdraw,
            onSaveProfile = viewModel::saveProfile,
            onSavePaymentSettings = viewModel::savePaymentSettings,
            onEncodeAvatar = viewModel::encodeAvatarUnder50Kb,
            onCopiedToast = { viewModel.showToast(AppStrings.t(uiState.lang, "Copied!")) }
        )

        AnimatedVisibility(
            visible = uiState.isSplashVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            SplashOverlay(logoUrl = uiState.config.logoUrl)
        }
    }
}

@Composable
private fun EsportsTopBar(
    uiState: MainUiState,
    onMenuClick: () -> Unit,
    onToggleLang: () -> Unit,
    onNotificationsClick: () -> Unit,
    onWalletClick: () -> Unit
) {
    Surface(
        color = Color.White.copy(alpha = 0.10f),
        border = BorderStroke(0.5.dp, GoldRim),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("top_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = TextPrimary
                    )
                }
                Text(
                    text = "Nmh FF tonamant",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, GoldRim),
                    modifier = Modifier
                        .clickable(onClick = onToggleLang)
                        .testTag("language_toggle_pill")
                ) {
                    Text(
                        text = if (uiState.lang == "bn") "EN" else "বাং",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = GoldBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                IconButton(
                    onClick = onNotificationsClick,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("notifications_button")
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = AppStrings.t(uiState.lang, "Notifications"),
                            tint = TextPrimary
                        )
                        if (uiState.hasUnreadNotif) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(DangerCoral)
                                    .border(1.dp, Color.White, CircleShape)
                            )
                        }
                    }
                }

                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier
                        .clickable(onClick = onWalletClick)
                        .testTag("top_wallet_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "Wallet",
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (uiState.isLoggedIn) {
                                "৳${uiState.balance.toInt()}"
                            } else {
                                AppStrings.t(uiState.lang, "Login")
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EsportsBottomBar(
    currentRoute: String,
    lang: String,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = BgVoid.copy(alpha = 0.92f),
        contentColor = TextPrimary,
        modifier = Modifier
            .border(0.5.dp, GoldRim)
            .navigationBarsPadding()
    ) {
        val items = listOf(
            Triple(ROUTE_HOME, AppStrings.t(lang, "Home"), Icons.Default.Home),
            Triple(ROUTE_MATCHES, AppStrings.t(lang, "Matches"), Icons.Default.SportsEsports),
            Triple(ROUTE_WALLET, AppStrings.t(lang, "Wallet"), Icons.Default.AccountBalanceWallet)
        )
        items.forEach { (route, label, icon) ->
            val selected = currentRoute == route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(route) },
                icon = { Icon(imageVector = icon, contentDescription = label) },
                label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = GoldBright,
                    selectedTextColor = GoldBright,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted,
                    indicatorColor = GoldMid.copy(alpha = 0.22f)
                ),
                modifier = Modifier.testTag("bottom_nav_$route")
            )
        }
    }
}

@Composable
private fun EsportsNavigationRail(
    currentRoute: String,
    lang: String,
    onNavigate: (String) -> Unit
) {
    NavigationRail(
        containerColor = BgVoid.copy(alpha = 0.90f),
        contentColor = TextPrimary,
        modifier = Modifier
            .statusBarsPadding()
            .navigationBarsPadding()
            .border(0.5.dp, GoldRim)
    ) {
        Spacer(Modifier.height(16.dp))
        val items = listOf(
            Triple(ROUTE_HOME, AppStrings.t(lang, "Home"), Icons.Default.Home),
            Triple(ROUTE_MATCHES, AppStrings.t(lang, "Matches"), Icons.Default.SportsEsports),
            Triple(ROUTE_WALLET, AppStrings.t(lang, "Wallet"), Icons.Default.AccountBalanceWallet)
        )
        items.forEach { (route, label, icon) ->
            val selected = currentRoute == route
            NavigationRailItem(
                selected = selected,
                onClick = { onNavigate(route) },
                icon = { Icon(imageVector = icon, contentDescription = label) },
                label = { Text(label) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = GoldBright,
                    selectedTextColor = GoldBright,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted,
                    indicatorColor = GoldMid.copy(alpha = 0.22f)
                )
            )
        }
    }
}

@Composable
private fun SplashOverlay(logoUrl: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(listOf(BgVoid, BgAbyss, Color(0xFF4C1D95)))
            )
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(118.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(2.dp, GoldBright, RoundedCornerShape(28.dp))
            ) {
                if (logoUrl.isNotBlank()) {
                    AsyncImage(
                        model = logoUrl,
                        contentDescription = "Nmh FF Tonamant Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_art),
                        contentDescription = "Nmh FF Tonamant Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Nmh FF tonamant",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                color = GoldBright
            )
        }
    }
}
