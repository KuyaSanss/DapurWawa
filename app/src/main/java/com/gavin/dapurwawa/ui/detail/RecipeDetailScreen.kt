package com.gavin.dapurwawa.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.gavin.dapurwawa.DapurWawaApp
import com.gavin.dapurwawa.data.repository.Session
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.gavin.dapurwawa.data.model.Ingredient
import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.data.repository.DummyRecipes
import com.gavin.dapurwawa.ui.discover.DiscoverColors
import com.gavin.dapurwawa.ui.discover.formatPrice

private val SavedRed = Color(0xFFD64545)

@Composable
fun RecipeDetailScreen(
    onBack: () -> Unit,
    onSignIn: () -> Unit,
    viewModel: RecipeDetailViewModel = viewModel(factory = RecipeDetailViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Guest tidak bisa menyimpan favorit: tombol simpan menampilkan ajakan login
    val app = LocalContext.current.applicationContext as DapurWawaApp
    val session by app.container.authRepository.session.collectAsStateWithLifecycle()
    var showSignInPrompt by rememberSaveable { mutableStateOf(false) }

    if (showSignInPrompt) {
        AlertDialog(
            onDismissRequest = { showSignInPrompt = false },
            containerColor = DiscoverColors.Surface,
            title = { Text("Sign in to save recipes", fontWeight = FontWeight.Bold, color = DiscoverColors.Ink) },
            text = { Text("Guests can browse recipes, but saving favorites needs an account.", color = DiscoverColors.InkMuted) },
            confirmButton = {
                TextButton(onClick = {
                    showSignInPrompt = false
                    onSignIn()
                }) { Text("Sign in", color = DiscoverColors.Accent, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showSignInPrompt = false }) { Text("Not now", color = DiscoverColors.InkMuted) }
            },
        )
    }

    RecipeDetailContent(
        state = state,
        onBack = onBack,
        onToggleSaved = {
            if (session is Session.User) viewModel.toggleSaved() else showSignInPrompt = true
        },
        onSelectTab = viewModel::selectTab,
        onToggleIngredient = viewModel::toggleIngredient,
        onRetry = viewModel::loadRecipe,
    )
}

@Composable
fun RecipeDetailContent(
    state: RecipeDetailUiState,
    onBack: () -> Unit,
    onToggleSaved: () -> Unit,
    onSelectTab: (DetailTab) -> Unit,
    onToggleIngredient: (Int) -> Unit,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DiscoverColors.Background),
    ) {
        when (state) {
            RecipeDetailUiState.Loading -> CircularProgressIndicator(
                color = DiscoverColors.Accent,
                modifier = Modifier.align(Alignment.Center),
            )

            RecipeDetailUiState.NotFound -> Text(
                text = "Recipe not found",
                color = DiscoverColors.InkMuted,
                modifier = Modifier.align(Alignment.Center),
            )

            is RecipeDetailUiState.Error -> Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Couldn't load this recipe",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DiscoverColors.Ink,
                )
                Text(
                    text = state.message,
                    fontSize = 13.sp,
                    color = DiscoverColors.InkMuted,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Try again",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DiscoverColors.Accent)
                        .clickable(onClick = onRetry)
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                )
            }

            is RecipeDetailUiState.Success -> DetailBody(
                state = state,
                onSelectTab = onSelectTab,
                onToggleIngredient = onToggleIngredient,
            )
        }

        // Tombol melayang di atas gambar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            RoundIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                onClick = onBack,
            )
            if (state is RecipeDetailUiState.Success) {
                RoundIconButton(
                    icon = if (state.isSaved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (state.isSaved) "Remove from favorites" else "Save to favorites",
                    tint = if (state.isSaved) SavedRed else DiscoverColors.Ink,
                    onClick = onToggleSaved,
                )
            }
        }
    }
}

@Composable
private fun RoundIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = DiscoverColors.Ink,
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(DiscoverColors.Surface)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun DetailBody(
    state: RecipeDetailUiState.Success,
    onSelectTab: (DetailTab) -> Unit,
    onToggleIngredient: (Int) -> Unit,
) {
    val recipe = state.recipe
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        item(key = "hero") { Hero(recipe) }
        item(key = "info") { RecipeInfo(recipe = recipe, price = state.price) }
        item(key = "tabs") {
            TabSwitcher(
                selected = state.tab,
                onSelect = onSelectTab,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
            )
        }

        when (state.tab) {
            DetailTab.INGREDIENTS -> {
                item(key = "ingredients-header") {
                    IngredientsHeader(
                        checked = state.checkedIngredients.size,
                        total = recipe.ingredients.size,
                    )
                }
                itemsIndexed(recipe.ingredients, key = { index, _ -> "ingredient-$index" }) { index, ingredient ->
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        IngredientRow(
                            ingredient = ingredient,
                            isChecked = index in state.checkedIngredients,
                            onClick = { onToggleIngredient(index) },
                        )
                        if (index < recipe.ingredients.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = DiscoverColors.Line)
                        }
                    }
                }
            }

            DetailTab.INSTRUCTIONS -> item(key = "instructions") {
                // Langkah memasak dibiarkan apa adanya dari API (satu teks panjang).
                Text(
                    // Resep TheMealDB: satu paragraf. Resep upload user: tiap langkah dipisah baris kosong.
                    text = recipe.steps.joinToString("\n\n"),
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    color = DiscoverColors.Ink,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
        }

        item(key = "bottom-space") {
            Spacer(Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun Hero(recipe: Recipe) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
            .background(DiscoverColors.Placeholder),
    ) {
        AsyncImage(
            model = recipe.imageUrl,
            contentDescription = recipe.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Gradasi gelap tipis supaya tombol di atas tetap terlihat
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent),
                    ),
                ),
        )
    }
}

@Composable
private fun RecipeInfo(recipe: Recipe, price: Int?) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = Modifier
            .offset(y = (-24).dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(DiscoverColors.Background)
            .padding(start = 20.dp, end = 20.dp, top = 22.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = "${recipe.area} · ${recipe.category}".uppercase(),
            fontSize = 11.sp,
            letterSpacing = 0.8.sp,
            fontWeight = FontWeight.SemiBold,
            color = DiscoverColors.InkMuted,
        )
        Text(
            text = recipe.name,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Bold,
            color = DiscoverColors.Ink,
        )
        Text(
            text = "Estimated price: ${formatPrice(price)}",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = DiscoverColors.Accent,
        )

        Text(
            text = "Cooking tools",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = DiscoverColors.InkMuted,
            modifier = Modifier.padding(top = 10.dp),
        )
        if (recipe.tools.isEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = DiscoverColors.InkMuted,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "This recipe doesn't list the tools used.",
                    fontSize = 13.sp,
                    color = DiscoverColors.InkMuted,
                )
            }
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                recipe.tools.forEach { tool ->
                    Text(
                        text = tool,
                        fontSize = 13.sp,
                        color = DiscoverColors.Accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(DiscoverColors.AccentSoft)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }

        val videoUrl = recipe.videoUrl
        if (videoUrl != null) {
            Row(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { uriHandler.openUri(videoUrl) }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(DiscoverColors.Accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = "Watch video tutorial",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DiscoverColors.Accent,
                )
            }
        }
    }
}

@Composable
private fun TabSwitcher(
    selected: DetailTab,
    onSelect: (DetailTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(DiscoverColors.Placeholder)
            .padding(4.dp),
    ) {
        DetailTab.entries.forEach { tab ->
            val isSelected = tab == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) DiscoverColors.Surface else Color.Transparent)
                    .clickable { onSelect(tab) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = tab.label,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) DiscoverColors.Ink else DiscoverColors.InkMuted,
                )
            }
        }
    }
}

@Composable
private fun IngredientsHeader(checked: Int, total: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Tap what you already have",
            fontSize = 13.sp,
            color = DiscoverColors.InkMuted,
        )
        Text(
            text = "$checked/$total on hand",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (total > 0 && checked == total) DiscoverColors.Owned else DiscoverColors.Ink,
        )
    }
}

@Composable
private fun IngredientRow(
    ingredient: Ingredient,
    isChecked: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = buildAnnotatedString {
                if (ingredient.measure.isNotBlank()) {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                        append(ingredient.measure)
                    }
                    append("  ")
                }
                append(ingredient.name)
            },
            fontSize = 15.sp,
            color = DiscoverColors.Ink,
            modifier = Modifier.weight(1f),
        )
        CheckCircle(isChecked = isChecked)
    }
}

@Composable
private fun CheckCircle(isChecked: Boolean) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(if (isChecked) DiscoverColors.Owned else Color.Transparent)
            .border(1.5.dp, if (isChecked) DiscoverColors.Owned else DiscoverColors.Line, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (isChecked) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun RecipeDetailPreview() {
    RecipeDetailContent(
        state = RecipeDetailUiState.Success(
            recipe = DummyRecipes.all.first(),
            checkedIngredients = setOf(0, 2),
        ),
        onBack = {},
        onToggleSaved = {},
        onSelectTab = {},
        onToggleIngredient = {},
        onRetry = {},
    )
}
