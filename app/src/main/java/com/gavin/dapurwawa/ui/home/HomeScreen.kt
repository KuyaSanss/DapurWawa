package com.gavin.dapurwawa.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.OutdoorGrill
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.ui.theme.DapurColors

@Composable
fun HomeScreen(
    onRecipeClick: (String) -> Unit,
    onNavigateToDiscover: () -> Unit,
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val firstName = state.userProfile.name.trim().split(" ").firstOrNull().orEmpty()
        .ifEmpty { "Wawa" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DapurColors.Background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        // 1. Header Sapaan & Inisial Profil
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Halo, $firstName 👋",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DapurColors.TextPrimary,
                    )
                    Text(
                        text = "Mau masak apa hari ini?",
                        fontSize = 14.sp,
                        color = DapurColors.TextSecondary,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(DapurColors.PrimarySoft)
                        .border(1.dp, DapurColors.Primary.copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = state.userProfile.initials,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = DapurColors.Primary,
                    )
                }
            }
        }

        // 2. Section Ide Hari Ini (Hero Card)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "REKOMENDASI HARIAN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp,
                            color = DapurColors.TextSecondary,
                        )
                        Text(
                            text = "Ide Hari Ini",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = DapurColors.TextPrimary,
                        )
                    }

                    IconButton(
                        onClick = { viewModel.shuffleTodayRecipe() },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DapurColors.PrimarySoft),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Acak Ide Hari Ini",
                            tint = DapurColors.Primary,
                        )
                    }
                }

                state.todayRecipe?.let { recipe ->
                    TodayHeroCard(
                        recipe = recipe,
                        onClick = {
                            viewModel.onRecipeSelected(recipe)
                            onRecipeClick(recipe.id)
                        },
                    )
                }
            }
        }

        // 3. Section Terakhir Dilihat
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Terakhir Dilihat",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DapurColors.TextPrimary,
                    )
                    if (state.recentlyViewed.isNotEmpty()) {
                        Text(
                            text = "${state.recentlyViewed.size} resep",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = DapurColors.TextSecondary,
                        )
                    }
                }

                if (state.recentlyViewed.isEmpty()) {
                    EmptyHistoryCard(onExploreClick = onNavigateToDiscover)
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(end = 4.dp),
                    ) {
                        items(state.recentlyViewed, key = { it.id }) { recipe ->
                            RecentlyViewedCard(
                                recipe = recipe,
                                onClick = {
                                    viewModel.onRecipeSelected(recipe)
                                    onRecipeClick(recipe.id)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayHeroCard(
    recipe: Recipe,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(350.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(DapurColors.SurfaceLight)
            .clickable(onClick = onClick),
    ) {
        AsyncImage(
            model = recipe.imageUrl,
            contentDescription = recipe.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Gradasi gelap bawah agar teks dan badge terlihat jelas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.25f),
                            Color.Black.copy(alpha = 0.78f),
                        ),
                        startY = 120f,
                    )
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Pill Kategori & Area
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (recipe.category.isNotBlank()) {
                    TranslucentBadge(text = recipe.category)
                }
                if (recipe.area.isNotBlank()) {
                    TranslucentBadge(text = recipe.area)
                }
            }

            // Nama Menu
            Text(
                text = recipe.name,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            // Pill Alat Masak
            if (recipe.tools.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    recipe.tools.take(2).forEach { tool ->
                        Surface(
                            shape = CircleShape,
                            color = DapurColors.Card,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OutdoorGrill,
                                    contentDescription = null,
                                    tint = DapurColors.Primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = tool,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DapurColors.TextPrimary,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Tombol CTA Lihat Resep
            Button(
                onClick = onClick,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DapurColors.Action,
                    contentColor = DapurColors.OnAction,
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Text(
                    text = "Lihat Resep",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun TranslucentBadge(text: String) {
    Surface(
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.45f),
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun EmptyHistoryCard(onExploreClick: () -> Unit) {
    val dashColor = DapurColors.Primary.copy(alpha = 0.35f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(DapurColors.Card)
            .drawBehind {
                drawRoundRect(
                    color = dashColor,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 14f), 0f),
                    ),
                    cornerRadius = CornerRadius(20.dp.toPx()),
                )
            }
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(DapurColors.PrimarySoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.RestaurantMenu,
                contentDescription = null,
                tint = DapurColors.Primary,
                modifier = Modifier.size(30.dp),
            )
        }

        Text(
            text = "Masih sepi di sini",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = DapurColors.TextPrimary,
        )

        Text(
            text = "Belum ada resep yang dilihat.\nYuk jelajahi di Discover!",
            fontSize = 13.sp,
            color = DapurColors.TextSecondary,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = onExploreClick,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = DapurColors.PrimarySoft,
                contentColor = DapurColors.Primary,
            ),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp),
        ) {
            Text(
                text = "Jelajahi Resep",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun RecentlyViewedCard(
    recipe: Recipe,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(168.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = DapurColors.Card,
        border = BorderStroke(1.dp, DapurColors.Secondary),
    ) {
        Column {
            AsyncImage(
                model = recipe.imageUrl,
                contentDescription = recipe.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .background(DapurColors.SurfaceLight),
            )

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = recipe.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DapurColors.TextPrimary,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                if (recipe.tools.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        recipe.tools.take(2).forEach { tool ->
                            Surface(
                                shape = CircleShape,
                                color = DapurColors.PrimarySoft,
                            ) {
                                Text(
                                    text = tool,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DapurColors.Primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}