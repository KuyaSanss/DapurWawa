package com.gavin.dapurwawa.ui.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gavin.dapurwawa.data.model.CookingTools
import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.data.model.UserProfile
import com.gavin.dapurwawa.ui.components.EmptyStateCard
import com.gavin.dapurwawa.ui.components.PillButton
import com.gavin.dapurwawa.ui.components.SectionTitle
import com.gavin.dapurwawa.ui.theme.DapurColors

private val PagePadding = 20.dp

@Composable
fun AccountScreen(
    onRecipeClick: (String) -> Unit,
    onUploadClick: () -> Unit,
    onEditRecipe: (String) -> Unit,
    onExploreClick: () -> Unit,
    viewModel: AccountViewModel = viewModel(factory = AccountViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showEditProfile by rememberSaveable { mutableStateOf(false) }
    var recipeToDelete by remember { mutableStateOf<Recipe?>(null) }

    Scaffold(
        containerColor = DapurColors.Background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0),
        floatingActionButton = {
            if (state.selectedTab == AccountTab.MY_RECIPES) {
                ExtendedFloatingActionButton(
                    onClick = onUploadClick,
                    containerColor = DapurColors.Primary,
                    contentColor = DapurColors.TextPrimary,
                    shape = CircleShape,
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("Upload Resep", fontWeight = FontWeight.ExtraBold) },
                )
            }
        },
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = PagePadding, end = PagePadding, bottom = 96.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            fullWidthItem("header") {
                ProfileHeader(
                    profile = state.profile,
                    favoriteCount = state.favorites.size,
                    uploadedCount = state.uploadedCount,
                    toolCount = state.ownedTools.size,
                    onEditProfile = { showEditProfile = true },
                    modifier = Modifier.bleedHorizontally(PagePadding),
                )
            }
            fullWidthItem("tabs") {
                AccountTabs(selected = state.selectedTab, onSelect = viewModel::selectTab)
            }
            when (state.selectedTab) {
                AccountTab.FAVORITES -> favoritesSection(state, onRecipeClick, onExploreClick, viewModel::removeFavorite)
                AccountTab.MY_RECIPES -> myRecipesSection(
                    state = state,
                    onShowPublic = viewModel::setShowPublic,
                    onRecipeClick = onRecipeClick,
                    onEdit = onEditRecipe,
                    onToggleVisibility = viewModel::toggleVisibility,
                    onDelete = { recipeToDelete = it },
                )
                AccountTab.TOOLS -> toolsSection(
                    state = state,
                    onToggle = viewModel::toggleTool,
                    onRemove = viewModel::removeCustomTool,
                    onAdd = viewModel::addTool,
                )
            }
        }
    }

    if (showEditProfile) {
        EditProfileSheet(
            profile = state.profile,
            onDismiss = { showEditProfile = false },
            onSave = { name, bio ->
                viewModel.updateProfile(name, bio)
                showEditProfile = false
            },
        )
    }

    recipeToDelete?.let { recipe ->
        AlertDialog(
            onDismissRequest = { recipeToDelete = null },
            containerColor = Color.White,
            title = { Text("Hapus resep?", fontWeight = FontWeight.ExtraBold) },
            text = { Text("\"${recipe.name}\" akan dihapus permanen dari Resep Saya dan Favorit.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteRecipe(recipe.id)
                        recipeToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DapurColors.Danger, contentColor = Color.White),
                    shape = CircleShape,
                ) { Text("Hapus", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { recipeToDelete = null }) {
                    Text("Batal", color = DapurColors.TextPrimary)
                }
            },
        )
    }
}

private fun LazyGridScope.fullWidthItem(key: String, content: @Composable () -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }
}

private fun Modifier.bleedHorizontally(amount: androidx.compose.ui.unit.Dp): Modifier = layout { measurable, constraints ->
    val extra = (amount * 2).roundToPx()
    val width = constraints.maxWidth + extra
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height) {
        placeable.place(-amount.roundToPx(), 0)
    }
}

private fun LazyGridScope.favoritesSection(
    state: AccountUiState,
    onRecipeClick: (String) -> Unit,
    onExploreClick: () -> Unit,
    onRemove: (String) -> Unit,
) {
    fullWidthItem("fav-title") {
        SectionTitle("Resep Favorit", trailing = "${state.favorites.size} resep")
    }
    if (state.favorites.isEmpty()) {
        fullWidthItem("fav-empty") {
            EmptyStateCard(
                icon = Icons.Rounded.FavoriteBorder,
                title = "Belum ada resep favorit",
                message = "Tekan tombol simpan pada resep yang kamu suka.",
                actionLabel = "Jelajahi Resep",
                onAction = onExploreClick,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    } else {
        items(state.favorites, key = { "fav-${it.id}" }) { recipe ->
            FavoriteRecipeCard(
                recipe = recipe,
                onClick = { onRecipeClick(recipe.id) },
                onRemove = { onRemove(recipe.id) },
            )
        }
    }
}

private fun LazyGridScope.myRecipesSection(
    state: AccountUiState,
    onShowPublic: (Boolean) -> Unit,
    onRecipeClick: (String) -> Unit,
    onEdit: (String) -> Unit,
    onToggleVisibility: (Recipe) -> Unit,
    onDelete: (Recipe) -> Unit,
) {
    fullWidthItem("visibility") {
        VisibilitySegmentedControl(
            showPublic = state.showPublic,
            publicCount = state.publicCount,
            privateCount = state.privateCount,
            onChange = onShowPublic,
        )
    }
    if (state.visibleMyRecipes.isEmpty()) {
        fullWidthItem("mine-empty") {
            EmptyStateCard(
                icon = if (state.showPublic) Icons.Rounded.MenuBook else Icons.Rounded.Lock,
                title = if (state.showPublic) "Belum ada resep publik" else "Belum ada resep privat",
                message = if (state.showPublic) "Bagikan kreasi hemat andalanmu." else "Simpan resep rahasiamu di sini, hanya kamu yang bisa lihat.",
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    } else {
        items(state.visibleMyRecipes, key = { "mine-${it.id}" }) { recipe ->
            MyRecipeCard(
                recipe = recipe,
                onClick = { onRecipeClick(recipe.id) },
                onEdit = { onEdit(recipe.id) },
                onToggleVisibility = { onToggleVisibility(recipe) },
                onDelete = { onDelete(recipe) },
            )
        }
    }
}

private fun LazyGridScope.toolsSection(
    state: AccountUiState,
    onToggle: (String) -> Unit,
    onRemove: (String) -> Unit,
    onAdd: (String) -> Boolean,
) {
    fullWidthItem("tools-title") {
        Column {
            SectionTitle("Alat Masak Saya", trailing = "${state.ownedTools.size} alat")
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tandai alat yang ada di kosmu. Di halaman detail resep, alat yang belum kamu punya akan diberi tanda.",
                color = DapurColors.TextSecondary,
                fontSize = 13.sp,
            )
        }
    }
    items(state.allTools, key = { "tool-$it" }) { tool ->
        ToolCard(
            tool = tool,
            owned = tool in state.ownedTools,
            isCustom = tool !in CookingTools.DEFAULTS,
            onToggle = { onToggle(tool) },
            onRemove = { onRemove(tool) },
        )
    }
    fullWidthItem("tools-add") {
        AddToolField(onAdd = onAdd)
    }
    fullWidthItem("tools-tip") {
        val noOven = CookingTools.OVEN !in state.ownedTools
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(DapurColors.SurfaceLight)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("💡", fontSize = 20.sp)
            Spacer(Modifier.width(12.dp))
            Text(
                text = if (noOven) "Kamu tidak punya oven. Pakai filter \"Tanpa oven\" di Discover supaya resep yang muncul bisa langsung dimasak."
                else "Kamu punya oven, semua resep di Discover bisa kamu coba!",
                color = DapurColors.TextPrimary,
                fontSize = 13.sp,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileSheet(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by rememberSaveable { mutableStateOf(profile.name) }
    var bio by rememberSaveable { mutableStateOf(profile.bio) }
    val nameError = name.isBlank()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DapurColors.Background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Edit Profil", color = DapurColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(16.dp))
            ProfileAvatar(UserProfile(name = name).initials, size = 80)
            Spacer(Modifier.height(20.dp))
            ProfileField(
                label = "Nama",
                value = name,
                onValueChange = { name = it.take(30) },
                isError = nameError,
                supporting = if (nameError) "Nama tidak boleh kosong" else "${name.length}/30",
            )
            Spacer(Modifier.height(12.dp))
            ProfileField(
                label = "Bio singkat",
                value = bio,
                onValueChange = { bio = it.take(80) },
                singleLine = false,
                supporting = "${bio.length}/80",
            )
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PillButton(
                    text = "Batal",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    containerColor = DapurColors.SurfaceLight,
                )
                PillButton(
                    text = "Simpan",
                    onClick = { onSave(name, bio) },
                    enabled = !nameError,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ProfileField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    supporting: String,
    isError: Boolean = false,
    singleLine: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        isError = isError,
        supportingText = { Text(supporting) },
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = DapurColors.PrimaryDark,
            unfocusedBorderColor = DapurColors.SurfaceLight,
            focusedLabelColor = DapurColors.PrimaryDark,
        ),
    )
}
