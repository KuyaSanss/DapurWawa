package com.gavin.dapurwawa.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.gavin.dapurwawa.models.Meal
import com.gavin.dapurwawa.ui.theme.BackgroundLavender
import com.gavin.dapurwawa.ui.theme.CardWhite
import com.gavin.dapurwawa.ui.theme.DapurWawaTheme
import com.gavin.dapurwawa.ui.theme.PrimaryAccent
import com.gavin.dapurwawa.ui.theme.SecondaryAccent
import com.gavin.dapurwawa.ui.theme.SurfaceLavenderLight
import com.gavin.dapurwawa.ui.theme.TextPrimary
import com.gavin.dapurwawa.ui.theme.TextSecondary
import com.gavin.dapurwawa.viewmodels.HomeUiState
import com.gavin.dapurwawa.viewmodels.HomeViewModel

@Composable
fun HomeView(
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeContent(
        uiState = uiState,
        onRefreshClick = { viewModel.loadRandomRecipe() },
        onViewRecipeClick = { viewModel.onViewRecipe() },
        modifier = modifier
    )
}

@Composable
fun HomeContent(
    uiState: HomeUiState,
    onRefreshClick: () -> Unit,
    onViewRecipeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLavender)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        HomeTopHeader()

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DailyIdeaHeader(
                isLoading = uiState.isLoading,
                onRefreshClick = onRefreshClick
            )

            uiState.errorMessage?.let { error ->
                ErrorBanner(message = error)
            }

            when {
                uiState.isLoading -> HeroRecipeSkeleton()
                uiState.dailyRecipe != null -> HeroRecipeCard(
                    meal = uiState.dailyRecipe,
                    onViewRecipeClick = onViewRecipeClick
                )
            }
        }

        RecentlyViewedSection(recentlyViewed = uiState.recentlyViewed)

        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun HomeTopHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Halo, Wawa \uD83D\uDC4B",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )
            Text(
                text = "Mau masak apa hari ini?",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        Surface(
            modifier = Modifier.size(46.dp),
            shape = RoundedCornerShape(14.dp),
            color = SurfaceLavenderLight,
            border = BorderStroke(1.dp, SecondaryAccent.copy(alpha = 0.5f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "WW",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun DailyIdeaHeader(
    isLoading: Boolean,
    onRefreshClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "REKOMENDASI HARIAN",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = "Ide Hari Ini",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
        }

        Surface(
            onClick = onRefreshClick,
            enabled = !isLoading,
            modifier = Modifier.size(42.dp),
            shape = RoundedCornerShape(12.dp),
            color = SurfaceLavenderLight
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Muat ulang resep",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroRecipeCard(
    meal: Meal,
    onViewRecipeClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(388.dp),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 6.dp,
        color = SurfaceLavenderLight
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(meal.thumbnailUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = meal.name,
                placeholder = ColorPainter(SurfaceLavenderLight),
                error = ColorPainter(SurfaceLavenderLight),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                0.36f to Color.Black.copy(alpha = 0.10f),
                                0.68f to Color.Black.copy(alpha = 0.56f),
                                1.0f to Color.Black.copy(alpha = 0.84f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassTagBadge(text = meal.category)
                    GlassTagBadge(text = meal.area)
                }

                Text(
                    text = meal.name,
                    color = CardWhite,
                    fontSize = 26.sp,
                    lineHeight = 31.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    meal.tools.forEach { tool ->
                        ToolPillChip(tool = tool, containerColor = CardWhite)
                    }
                }

                Button(
                    onClick = onViewRecipeClick,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryAccent,
                        contentColor = TextPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .widthIn(min = 212.dp)
                ) {
                    Row(
                        modifier = Modifier.width(172.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Lihat Resep",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassTagBadge(text: String) {
    Surface(
        shape = CircleShape,
        color = Color(0x7A2B2D42),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
    ) {
        Text(
            text = text,
            color = CardWhite,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun RecentlyViewedSection(recentlyViewed: List<Meal>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Terakhir Dilihat",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = "${recentlyViewed.size} resep",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        if (recentlyViewed.isEmpty()) {
            EmptyRecentlyViewedCard()
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(recentlyViewed, key = { it.id }) { meal ->
                    RecentRecipeCard(meal = meal)
                }
            }
        }
    }
}

@Composable
private fun EmptyRecentlyViewedCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(12.dp),
                color = SurfaceLavenderLight
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.MenuBook,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = "Belum ada resep yang dilihat. Yuk jelajahi di Discover!",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecentRecipeCard(meal: Meal) {
    Surface(
        modifier = Modifier.width(166.dp),
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        shadowElevation = 3.dp
    ) {
        Column {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(meal.thumbnailUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = meal.name,
                placeholder = ColorPainter(SurfaceLavenderLight),
                error = ColorPainter(SurfaceLavenderLight),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            )

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = meal.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    meal.tools.forEach { tool ->
                        ToolPillChip(
                            tool = tool,
                            containerColor = BackgroundLavender,
                            showIcon = false,
                            compact = true
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    val sampleMeal = Meal(
        id = "52795",
        name = "Chicken Handi",
        category = "Chicken",
        area = "Indian",
        thumbnailUrl = "",
        instructions = "",
        tools = listOf("Kompor", "Teflon/Wajan")
    )
    DapurWawaTheme {
        HomeContent(
            uiState = HomeUiState(
                dailyRecipe = sampleMeal,
                recentlyViewed = listOf(sampleMeal)
            ),
            onRefreshClick = {},
            onViewRecipeClick = {}
        )
    }
}

