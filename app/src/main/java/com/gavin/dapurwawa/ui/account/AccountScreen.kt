package com.gavin.dapurwawa.ui.account

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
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
import com.gavin.dapurwawa.ui.discover.DiscoverColors
import com.gavin.dapurwawa.ui.theme.DapurColors

private val PagePadding = 20.dp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AccountScreen(
    onRecipeClick: (String) -> Unit,
    onUploadClick: () -> Unit,
    onEditRecipe: (String) -> Unit,
    onExploreClick: () -> Unit,
    onSignIn: () -> Unit,
    onSignedOut: () -> Unit,
    viewModel: AccountViewModel = viewModel(factory = AccountViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showEditProfile by rememberSaveable { mutableStateOf(false) }
    var showSignOut by rememberSaveable { mutableStateOf(false) }
    var showSignInPrompt by rememberSaveable { mutableStateOf(false) }
    var recipeToDelete by remember { mutableStateOf<Recipe?>(null) }

    // Guest melihat halaman yang sama, tapi fitur yang butuh akun memunculkan ajakan login
    fun requireAccount(action: () -> Unit) {
        if (state.isGuest) showSignInPrompt = true else action()
    }

    Scaffold(
        containerColor = DiscoverColors.Background,
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            if (state.selectedTab == AccountTab.MY_RECIPES) {
                ExtendedFloatingActionButton(
                    onClick = { requireAccount(onUploadClick) },
                    containerColor = DapurColors.Action,
                    contentColor = DapurColors.OnAction,
                    shape = RoundedCornerShape(14.dp),
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("Upload recipe", fontWeight = FontWeight.SemiBold) },
                )
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            item(key = "header") {
                ProfileHeader(
                    profile = state.profile,
                    email = state.email,
                    isGuest = state.isGuest,
                    favoriteCount = state.favorites.size,
                    uploadedCount = state.uploadedCount,
                    toolCount = state.ownedTools.size,
                    onEditProfile = { requireAccount { showEditProfile = true } },
                    onSignIn = onSignIn,
                    onSignOut = { showSignOut = true },
                )
            }
            stickyHeader(key = "tabs") {
                AccountTabs(selected = state.selectedTab, onSelect = viewModel::selectTab)
            }
            when (state.selectedTab) {
                AccountTab.FAVORITES -> favoritesSection(
                    state = state,
                    onRecipeClick = onRecipeClick,
                    onExploreClick = if (state.isGuest) onSignIn else onExploreClick,
                    onRemove = viewModel::removeFavorite,
                )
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
                    onToggle = { tool -> requireAccount { viewModel.toggleTool(tool) } },
                    onRemove = viewModel::removeCustomTool,
                    onAdd = { tool ->
                        if (state.isGuest) {
                            showSignInPrompt = true
                            true
                        } else {
                            viewModel.addTool(tool)
                        }
                    },
                )
            }
        }
    }

    if (showSignInPrompt) {
        AlertDialog(
            onDismissRequest = { showSignInPrompt = false },
            containerColor = DiscoverColors.Surface,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Sign in first", fontWeight = FontWeight.Bold, color = DiscoverColors.Ink) },
            text = {
                Text(
                    "Your profile, favorites, recipes and tools are saved to your account. Sign in to use these features.",
                    color = DiscoverColors.InkMuted,
                )
            },
            confirmButton = {
                PillButton(text = "Sign in", onClick = {
                    showSignInPrompt = false
                    onSignIn()
                })
            },
            dismissButton = {
                TextButton(onClick = { showSignInPrompt = false }) {
                    Text("Not now", color = DiscoverColors.Ink, fontWeight = FontWeight.SemiBold)
                }
            },
        )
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

    if (showSignOut) {
        ConfirmDialog(
            title = "Sign out?",
            message = "Your favorites, recipes and tools stay saved. Sign in again to see them.",
            confirmLabel = "Sign out",
            onConfirm = {
                showSignOut = false
                viewModel.signOut()
                onSignedOut()
            },
            onDismiss = { showSignOut = false },
        )
    }

    recipeToDelete?.let { recipe ->
        ConfirmDialog(
            title = "Delete recipe?",
            message = "\"${recipe.name}\" will be permanently removed from My Recipes and Favorites.",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.deleteRecipe(recipe.id)
                recipeToDelete = null
            },
            onDismiss = { recipeToDelete = null },
        )
    }
}

@Composable
private fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DiscoverColors.Surface,
        shape = RoundedCornerShape(20.dp),
        title = { Text(title, fontWeight = FontWeight.Bold, color = DiscoverColors.Ink) },
        text = { Text(message, color = DiscoverColors.InkMuted) },
        confirmButton = {
            PillButton(text = confirmLabel, onClick = onConfirm, containerColor = DiscoverColors.Missing)
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = DiscoverColors.Ink, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}

private val sectionModifier = Modifier.padding(start = PagePadding, end = PagePadding, top = 22.dp, bottom = 10.dp)
private val rowModifier = Modifier.padding(horizontal = PagePadding, vertical = 5.dp)

private fun LazyListScope.favoritesSection(
    state: AccountUiState,
    onRecipeClick: (String) -> Unit,
    onExploreClick: () -> Unit,
    onRemove: (String) -> Unit,
) {
    item(key = "fav-title") {
        SectionTitle("Saved recipes", trailing = recipeCount(state.favorites.size), modifier = sectionModifier)
    }
    if (state.favorites.isEmpty()) {
        item(key = "fav-empty") {
            EmptyStateCard(
                title = if (state.isGuest) "Sign in to save favorites" else "No favorites yet",
                message = if (state.isGuest) "Favorites are saved to your account, so you can open them on any visit."
                else "Tap the heart on a recipe you like so you can open it again quickly.",
                actionLabel = if (state.isGuest) "Sign in" else "Explore recipes",
                onAction = onExploreClick,
            )
        }
    } else {
        items(state.favorites, key = { "fav-${it.id}" }) { recipe ->
            FavoriteRecipeRow(
                recipe = recipe,
                onClick = { onRecipeClick(recipe.id) },
                onRemove = { onRemove(recipe.id) },
                modifier = rowModifier,
            )
        }
    }
}

private fun LazyListScope.myRecipesSection(
    state: AccountUiState,
    onShowPublic: (Boolean) -> Unit,
    onRecipeClick: (String) -> Unit,
    onEdit: (String) -> Unit,
    onToggleVisibility: (Recipe) -> Unit,
    onDelete: (Recipe) -> Unit,
) {
    item(key = "mine-title") {
        SectionTitle("My recipes", trailing = recipeCount(state.uploadedCount), modifier = sectionModifier)
    }
    item(key = "visibility") {
        VisibilityFilter(
            showPublic = state.showPublic,
            publicCount = state.publicCount,
            privateCount = state.privateCount,
            onChange = onShowPublic,
            modifier = Modifier.padding(horizontal = PagePadding).padding(bottom = 6.dp),
        )
    }
    if (state.visibleMyRecipes.isEmpty()) {
        item(key = "mine-empty") {
            EmptyStateCard(
                title = when {
                    state.isGuest -> "Sign in to upload recipes"
                    state.showPublic -> "No public recipes yet"
                    else -> "No private recipes yet"
                },
                message = when {
                    state.isGuest -> "Your own recipes are saved to your account."
                    state.showPublic -> "Share your favorite budget recipe with the Upload recipe button."
                    else -> "Keep your secret recipes here. Only you can see them."
                },
            )
        }
    } else {
        items(state.visibleMyRecipes, key = { "mine-${it.id}" }) { recipe ->
            MyRecipeRow(
                recipe = recipe,
                onClick = { onRecipeClick(recipe.id) },
                onEdit = { onEdit(recipe.id) },
                onToggleVisibility = { onToggleVisibility(recipe) },
                onDelete = { onDelete(recipe) },
                modifier = rowModifier,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
private fun LazyListScope.toolsSection(
    state: AccountUiState,
    onToggle: (String) -> Unit,
    onRemove: (String) -> Unit,
    onAdd: (String) -> Boolean,
) {
    item(key = "tools-title") {
        Column(sectionModifier) {
            SectionTitle("My cooking tools", trailing = "${state.ownedTools.size} ${if (state.ownedTools.size == 1) "tool" else "tools"}")
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Mark the tools you have in your kos. Recipe details will flag the tools you're missing.",
                color = DiscoverColors.InkMuted,
                fontSize = 13.sp,
            )
        }
    }
    item(key = "tools-chips") {
        FlowRow(
            modifier = Modifier.padding(horizontal = PagePadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.allTools.forEach { tool ->
                ToolChip(
                    tool = tool,
                    owned = tool in state.ownedTools,
                    isCustom = tool !in CookingTools.DEFAULTS,
                    onToggle = { onToggle(tool) },
                    onRemove = { onRemove(tool) },
                )
            }
        }
    }
    item(key = "tools-add") {
        Column(Modifier.padding(start = PagePadding, end = PagePadding, top = 22.dp)) {
            Text(
                "Add another tool",
                color = DiscoverColors.Ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 10.dp),
            )
            AddToolField(onAdd = onAdd)
        }
    }
    item(key = "tools-tip") {
        val noOven = CookingTools.OVEN !in state.ownedTools
        Text(
            text = if (noOven) "You don't have an oven. In Discover, pick the tools you have so every recipe shown can be cooked right away."
            else "You have an oven, so you can try every recipe in Discover.",
            color = DiscoverColors.InkMuted,
            fontSize = 13.sp,
            modifier = Modifier
                .padding(start = PagePadding, end = PagePadding, top = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DiscoverColors.Surface)
                .border(1.dp, DiscoverColors.Line, RoundedCornerShape(16.dp))
                .padding(14.dp),
        )
    }
}

private fun recipeCount(count: Int) = if (count == 1) "1 recipe" else "$count recipes"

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
        containerColor = DiscoverColors.Background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProfileAvatar(UserProfile(name = name).initials, size = 56)
                Spacer(Modifier.width(14.dp))
                Text("Edit profile", color = DiscoverColors.Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(20.dp))
            AccountTextField(
                label = "Name",
                value = name,
                onValueChange = { name = it.take(30) },
                isError = nameError,
                supporting = if (nameError) "Name can't be empty" else "${name.length}/30",
            )
            Spacer(Modifier.height(12.dp))
            AccountTextField(
                label = "Short bio (optional)",
                value = bio,
                onValueChange = { bio = it.take(80) },
                singleLine = false,
                placeholder = "Add a short bio, e.g. Student in Surabaya who loves cheap eats",
                supporting = "${bio.length}/80",
            )
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PillButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    containerColor = DiscoverColors.Surface,
                    contentColor = DiscoverColors.Ink,
                    outlined = true,
                )
                PillButton(
                    text = "Save",
                    onClick = { onSave(name, bio) },
                    enabled = !nameError,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
