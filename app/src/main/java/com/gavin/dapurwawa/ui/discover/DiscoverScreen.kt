package com.gavin.dapurwawa.ui.discover

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gavin.dapurwawa.data.model.CookingTools
import com.gavin.dapurwawa.data.repository.DummyRecipes
import com.gavin.dapurwawa.ui.discover.components.CategoryTabs
import com.gavin.dapurwawa.ui.discover.components.RecipeRow
import com.gavin.dapurwawa.ui.discover.components.RecipeRowPlaceholder
import com.gavin.dapurwawa.ui.discover.components.RecipeSearchBar
import com.gavin.dapurwawa.ui.discover.components.FilterDropdown

private const val LOCAL_NETWORK_PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK"

/** Stateful: ambil state dari ViewModel lalu teruskan ke [DiscoverContent]. */
@Composable
fun DiscoverScreen(
    onRecipeClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DiscoverViewModel = viewModel(factory = DiscoverViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // ON_RESUME = halaman tampil lagi (dibuka, pindah tab, kembali dari Detail, atau aplikasi dibuka lagi).
    // Harga diambil ulang di sini supaya selalu terbaru.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.loadPrices()
    }

    // Android 17+ memblokir koneksi ke jaringan lokal (DapurWawa API di laptop)
    // sampai user memberi izin. Setelah diizinkan, harga diambil ulang.
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        if (isGranted) {
            viewModel.loadPrices()
        }
    }
    LaunchedEffect(Unit) {
        val alreadyGranted = ContextCompat.checkSelfPermission(context, LOCAL_NETWORK_PERMISSION) ==
            PackageManager.PERMISSION_GRANTED
        if (Build.VERSION.SDK_INT >= 37 && !alreadyGranted) {
            permissionLauncher.launch(LOCAL_NETWORK_PERMISSION)
        }
    }

    DiscoverContent(
        state = state,
        onSearchChange = viewModel::onSearchQueryChange,
        onToggleIngredient = viewModel::toggleIngredient,
        onToggleTool = viewModel::toggleTool,
        onSelectCategory = viewModel::selectCategory,
        onClearFilters = viewModel::clearFilters,
        onRetry = viewModel::retry,
        onRecipeClick = onRecipeClick,
        modifier = modifier,
    )
}

/** Stateless: hanya menggambar UI dari [state]. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DiscoverContent(
    state: DiscoverUiState,
    onSearchChange: (String) -> Unit,
    onToggleIngredient: (String) -> Unit,
    onToggleTool: (String) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    onRecipeClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DiscoverColors.Background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item(key = "header") {
            Column(
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "What can you\ncook today?",
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = DiscoverColors.Ink,
                )
                Text(
                    text = "Search a recipe, or filter by an ingredient you already have.",
                    fontSize = 14.sp,
                    color = DiscoverColors.InkMuted,
                )
            }
        }

        item(key = "search") {
            RecipeSearchBar(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        // Dua dropdown berisi checkbox, tepat di bawah search bar
        item(key = "filters") {
            Row(
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilterDropdown(
                    label = "Ingredients",
                    options = state.ingredientOptions,
                    selected = state.selectedIngredients,
                    onToggle = onToggleIngredient,
                    modifier = Modifier.weight(1f),
                )
                FilterDropdown(
                    label = "Tools you have",
                    options = CookingTools.DEFAULTS,
                    selected = state.selectedTools,
                    onToggle = onToggleTool,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        stickyHeader(key = "categories") {
            CategoryTabs(
                categories = state.categories,
                selected = state.selectedCategory,
                onSelect = onSelectCategory,
            )
        }

        // Saat error, jumlah resep lama tidak ditampilkan (supaya tidak membingungkan)
        if (state.errorMessage == null) {
            item(key = "result-header") {
                ResultHeader(
                    isLoading = state.isLoading,
                    count = state.results.size,
                    showReset = state.hasActiveFilter,
                    onReset = onClearFilters,
                )
            }
        }

        when {
            state.isLoading -> items(4, key = { "placeholder-$it" }) {
                RecipeRowPlaceholder(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp),
                )
            }

            state.errorMessage != null -> item(key = "error") {
                ErrorResult(message = state.errorMessage, onRetry = onRetry)
            }

            state.results.isEmpty() -> item(key = "empty") {
                EmptyResult(
                    toolsFilterActive = state.selectedTools.isNotEmpty(),
                    onReset = onClearFilters,
                )
            }

            else -> items(state.results, key = { it.id }) { recipe ->
                RecipeRow(
                    recipe = recipe,
                    price = state.prices[recipe.id], // null kalau belum ada harga -> "-"
                    onClick = { onRecipeClick(recipe.id) },
                    modifier = Modifier
                        .animateItem()
                        .padding(horizontal = 20.dp, vertical = 5.dp),
                )
            }
        }
    }
}

@Composable
private fun ResultHeader(
    isLoading: Boolean,
    count: Int,
    showReset: Boolean,
    onReset: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = when {
                isLoading -> "Loading recipes…"
                count == 1 -> "1 recipe"
                else -> "$count recipes"
            },
            fontSize = 13.sp,
            color = DiscoverColors.InkMuted,
        )
        if (showReset && !isLoading) {
            ResetLink(onClick = onReset)
        }
    }
}

@Composable
private fun ResetLink(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text = "Reset filters",
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = DiscoverColors.Accent,
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
    )
}

@Composable
private fun EmptyResult(toolsFilterActive: Boolean, onReset: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "No matching recipes",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = DiscoverColors.Ink,
        )
        Text(
            text = if (toolsFilterActive) {
                "Recipes from TheMealDB don't list their cooking tools. Only your uploaded recipes that use these tools are shown here."
            } else {
                "Try another keyword or remove some filters."
            },
            fontSize = 13.sp,
            color = DiscoverColors.InkMuted,
            textAlign = TextAlign.Center,
        )
        ResetLink(onClick = onReset)
    }
}

@Composable
private fun ErrorResult(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Couldn't load recipes",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = DiscoverColors.Ink,
        )
        Text(
            text = message,
            fontSize = 13.sp,
            color = DiscoverColors.InkMuted,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Try again",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = DiscoverColors.Surface,
            modifier = Modifier
                .padding(top = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(DiscoverColors.Accent)
                .clickable(onClick = onRetry)
                .padding(horizontal = 20.dp, vertical = 10.dp),
        )
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun DiscoverPreview() {
    DiscoverContent(
        state = DiscoverUiState(
            isLoading = false,
            ingredientOptions = listOf("Egg", "Rice", "Chicken", "Tofu", "Noodles", "Tomato"),
            selectedIngredients = setOf("Egg"),
            categories = DummyRecipes.all.map { it.category }.distinct().sorted(),
            results = DummyRecipes.all.take(4),
        ),
        onSearchChange = {},
        onToggleIngredient = {},
        onToggleTool = {},
        onSelectCategory = {},
        onClearFilters = {},
        onRetry = {},
        onRecipeClick = {},
    )
}
