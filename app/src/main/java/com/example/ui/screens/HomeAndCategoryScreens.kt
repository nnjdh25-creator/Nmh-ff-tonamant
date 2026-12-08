package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.i18n.AppStrings
import com.example.model.MatchCategory
import com.example.model.TournamentMatch
import com.example.ui.MainUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.MatchCard
import com.example.ui.components.SkeletonHomeLoader
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldMid
import com.example.ui.theme.GoldOnButton
import com.example.ui.theme.GoldRim
import com.example.ui.theme.NeonLive
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun HomeScreen(
    uiState: MainUiState,
    onRefresh: () -> Unit,
    onCategoryClick: (MatchCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeMatches = uiState.matches.filter { !it.isCompleted }
    val catNames = uiState.categories.map { it.name }.toSet()
    val otherMatches = activeMatches.filter { it.category.isBlank() || it.category !in catNames }

    val displayCategories = buildList {
        addAll(uiState.categories)
        if (otherMatches.isNotEmpty()) {
            add(
                MatchCategory(
                    id = "__other__",
                    name = AppStrings.t(uiState.lang, "Other Matches"),
                    imgUrl = "",
                    isOther = true
                )
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        val columns = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        if (uiState.isLoadingHome && uiState.categories.isEmpty() && uiState.matches.isEmpty()) {
            SkeletonHomeLoader(modifier = Modifier.padding(top = 12.dp))
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 100.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Hero Banner
                item(span = { GridItemSpan(columns) }) {
                    GlassCard(
                        cornerRadius = 20.dp,
                        borderColor = GoldRim,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(168.dp)
                            .testTag("home_banner_card")
                    ) {
                        if (uiState.config.bannerUrl.isNotBlank()) {
                            AsyncImage(
                                model = uiState.config.bannerUrl,
                                contentDescription = "Tournament Banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.ic_launcher_art),
                                contentDescription = "Nmh FF Tonamant Banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                // Section Title + Refresh
                item(span = { GridItemSpan(columns) }) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 2.dp)
                    ) {
                        Spacer(Modifier.size(48.dp))
                        Text(
                            text = AppStrings.t(uiState.lang, "FREE FIRE"),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 2.5.sp
                            ),
                            color = GoldBright,
                            textAlign = TextAlign.Center
                        )
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = AppStrings.t(uiState.lang, "Refresh"),
                                tint = GoldBright
                            )
                        }
                    }
                }

                if (displayCategories.isEmpty()) {
                    item(span = { GridItemSpan(columns) }) {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SportsEsports,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(42.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = AppStrings.t(uiState.lang, "No categories yet"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextMuted
                                )
                                Spacer(Modifier.height(8.dp))
                                TextButton(onClick = onRefresh) {
                                    Text(
                                        text = AppStrings.t(uiState.lang, "Refresh"),
                                        color = GoldBright
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(displayCategories, key = { it.id }) { category ->
                        val count = if (category.isOther) {
                            otherMatches.size
                        } else {
                            activeMatches.count { it.category == category.name }
                        }
                        CategoryGridCard(
                            category = category,
                            matchCount = count,
                            lang = uiState.lang,
                            onClick = { onCategoryClick(category) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryGridCard(
    category: MatchCategory,
    matchCount: Int,
    lang: String,
    onClick: () -> Unit
) {
    GlassCard(
        cornerRadius = 22.dp,
        borderColor = GlassBorder,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("category_card_${category.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .background(
                        Brush.linearGradient(listOf(GoldMid, NeonLive))
                    )
            ) {
                if (category.imgUrl.isNotBlank()) {
                    AsyncImage(
                        model = category.imgUrl,
                        contentDescription = category.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = category.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "F",
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                        color = GoldOnButton
                    )
                }
            }
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = AppStrings.matchesCount(lang, matchCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CategoryMatchesScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onJoinMatch: (TournamentMatch) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val catNames = uiState.categories.map { it.name }.toSet()
    val filteredMatches = if (uiState.selectedCategoryIsOther) {
        uiState.matches.filter { it.category.isBlank() || it.category !in catNames }
    } else {
        uiState.matches.filter { it.category == uiState.selectedCategoryName }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.08f))
                .border(1.dp, GoldRim, RoundedCornerShape(0.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .testTag("category_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Text(
                text = uiState.selectedCategoryName.uppercase(),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = GoldBright,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (filteredMatches.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Text(
                    text = AppStrings.t(uiState.lang, "No matches found"),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextMuted
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredMatches, key = { it.id }) { match ->
                    MatchCard(
                        match = match,
                        isJoined = match.id in uiState.joinedMatchIds,
                        nowMs = uiState.nowMs,
                        lang = uiState.lang,
                        onJoinClick = { onJoinMatch(match) },
                        modifier = Modifier.widthIn(max = 600.dp)
                    )
                }
            }
        }
    }
}
