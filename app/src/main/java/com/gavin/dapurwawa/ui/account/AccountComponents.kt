package com.gavin.dapurwawa.ui.account

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.data.model.UserProfile
import com.gavin.dapurwawa.ui.components.PillButton
import com.gavin.dapurwawa.ui.components.RecipeImage
import com.gavin.dapurwawa.ui.components.toolIcon
import com.gavin.dapurwawa.ui.discover.DiscoverColors
import com.gavin.dapurwawa.ui.theme.DapurWawaTheme
import com.gavin.dapurwawa.data.model.CookingTools
import com.gavin.dapurwawa.data.repository.DummyRecipes
import androidx.compose.ui.tooling.preview.Preview
import com.gavin.dapurwawa.ui.theme.DapurColors

// Semua komponen Account memakai palet & bentuk yang sama dengan halaman Discover
// (latar netral hangat, kartu putih dengan garis tipis, aksen terracotta).
// Tombol aksi utama memakai DapurColors.Action.

private val CardShape = RoundedCornerShape(16.dp)
private val ChipShape = RoundedCornerShape(10.dp)

@Composable
fun ProfileAvatar(initials: String, modifier: Modifier = Modifier, size: Int = 64) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(DiscoverColors.AccentSoft),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            color = DiscoverColors.Accent,
            fontSize = (size / 3).sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun ProfileHeader(
    profile: UserProfile,
    email: String,
    isGuest: Boolean,
    favoriteCount: Int,
    uploadedCount: Int,
    toolCount: Int,
    onEditProfile: () -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isGuest) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(DiscoverColors.Placeholder),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = DiscoverColors.InkMuted, modifier = Modifier.size(32.dp))
                }
            } else {
                ProfileAvatar(profile.initials)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = profile.name,
                    color = DiscoverColors.Ink,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (profile.bio.isBlank() && !isGuest) {
                    // Bio masih kosong: ajak user mengisi, ketuk untuk buka Edit profile
                    Text(
                        text = "+ Add a short bio",
                        color = DiscoverColors.Accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onEditProfile)
                            .padding(vertical = 2.dp),
                    )
                } else {
                    Text(
                        text = profile.bio,
                        color = DiscoverColors.InkMuted,
                        fontSize = 14.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (email.isNotBlank()) {
                    Text(
                        text = email,
                        color = DiscoverColors.InkMuted,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CardShape)
                .background(DiscoverColors.Surface)
                .border(1.dp, DiscoverColors.Line, CardShape)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatItem(favoriteCount, "Saved", Modifier.weight(1f))
            StatDivider()
            StatItem(uploadedCount, "Uploaded", Modifier.weight(1f))
            StatDivider()
            StatItem(toolCount, "Tools", Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlineAction("Edit profile", Icons.Rounded.Edit, DiscoverColors.Ink, onEditProfile, Modifier.weight(1f))
            if (isGuest) {
                // Guest: Sign in membawa ke halaman login awal
                OutlineAction("Sign in", Icons.AutoMirrored.Rounded.Login, DiscoverColors.Accent, onSignIn, Modifier.weight(1f))
            } else {
                OutlineAction("Sign out", Icons.AutoMirrored.Rounded.Logout, DiscoverColors.Missing, onSignOut, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun OutlineAction(
    text: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(ChipShape)
            .border(1.dp, DiscoverColors.Line, ChipShape)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StatItem(value: Int, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), color = DiscoverColors.Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Text(label, color = DiscoverColors.InkMuted, fontSize = 12.sp)
    }
}

@Composable
private fun StatDivider() {
    Box(
        Modifier
            .width(1.dp)
            .height(28.dp)
            .background(DiscoverColors.Line),
    )
}

/** Tab dengan garis aksen pendek, sama seperti tab kategori di Discover. */
@Composable
fun AccountTabs(
    selected: AccountTab,
    onSelect: (AccountTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.background(DiscoverColors.Background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            AccountTab.entries.forEach { tab ->
                val isSelected = tab == selected
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(tab) }
                        .padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = tab.label,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSelected) DiscoverColors.Ink else DiscoverColors.InkMuted,
                    )
                    Box(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .width(24.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(if (isSelected) DiscoverColors.Accent else Color.Transparent),
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = DiscoverColors.Line)
    }
}

/** Pilihan Publik / Privat, gayanya sama dengan chip bahan di Discover. */
@Composable
fun VisibilityFilter(
    showPublic: Boolean,
    publicCount: Int,
    privateCount: Int,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterPill("Public ($publicCount)", selected = showPublic) { onChange(true) }
        FilterPill("Private ($privateCount)", selected = !showPublic) { onChange(false) }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = label,
        fontSize = 13.sp,
        color = if (selected) Color.White else DiscoverColors.Ink,
        modifier = Modifier
            .clip(ChipShape)
            .background(if (selected) DiscoverColors.Ink else DiscoverColors.Surface)
            .border(1.dp, if (selected) DiscoverColors.Ink else DiscoverColors.Line, ChipShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

@Composable
fun FavoriteRecipeRow(
    recipe: Recipe,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AccountRecipeRow(recipe = recipe, onClick = onClick, modifier = modifier) {
        IconButton(onClick = onRemove) {
            Icon(Icons.Rounded.Favorite, contentDescription = "Remove from favorites", tint = DiscoverColors.Accent)
        }
    }
}

@Composable
fun MyRecipeRow(
    recipe: Recipe,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onToggleVisibility: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    AccountRecipeRow(
        recipe = recipe,
        onClick = onClick,
        modifier = modifier,
        label = if (recipe.isPublic) "Public" else "Private",
    ) {
        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Rounded.MoreVert, contentDescription = "Recipe menu", tint = DiscoverColors.InkMuted)
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
                containerColor = DiscoverColors.Surface,
                shape = RoundedCornerShape(14.dp),
            ) {
                MenuItem("Edit", Icons.Rounded.Edit, DiscoverColors.Ink) { menuOpen = false; onEdit() }
                MenuItem(
                    if (recipe.isPublic) "Make private" else "Make public",
                    if (recipe.isPublic) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                    DiscoverColors.Ink,
                ) { menuOpen = false; onToggleVisibility() }
                MenuItem("Delete", Icons.Rounded.Delete, DiscoverColors.Missing) { menuOpen = false; onDelete() }
            }
        }
    }
}

@Composable
private fun MenuItem(text: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text, color = color, fontSize = 14.sp) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp)) },
        onClick = onClick,
    )
}

/** Baris resep dengan gaya yang sama seperti RecipeRow di Discover, plus slot aksi di kanan. */
@Composable
private fun AccountRecipeRow(
    recipe: Recipe,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    action: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(DiscoverColors.Surface)
            .border(1.dp, DiscoverColors.Line, CardShape)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        RecipeImage(
            url = recipe.imageUrl,
            contentDescription = recipe.name,
            modifier = Modifier
                .size(92.dp)
                .clip(RoundedCornerShape(12.dp)),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val origin = listOfNotNull(
                label,
                recipe.area.takeIf { it.isNotBlank() },
                recipe.category.takeIf { it.isNotBlank() },
            ).joinToString(" · ")
            if (origin.isNotEmpty()) {
                Text(
                    text = origin.uppercase(),
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DiscoverColors.InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = recipe.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = DiscoverColors.Ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val details = buildList {
                recipe.cookTimeMinutes?.let { add("$it min") }
                if (recipe.ingredients.isNotEmpty()) add("${recipe.ingredients.size} ingredients")
                if (recipe.tools.isNotEmpty()) add(recipe.tools.joinToString())
            }
            if (details.isNotEmpty()) {
                Text(
                    text = details.joinToString("  ·  "),
                    fontSize = 12.sp,
                    color = DiscoverColors.InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        action()
    }
}

/** Chip alat masak, gayanya sama dengan pilihan "Tools you have" di Discover. */
@Composable
fun ToolChip(
    tool: String,
    owned: Boolean,
    isCustom: Boolean,
    onToggle: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(ChipShape)
            .background(if (owned) DiscoverColors.AccentSoft else DiscoverColors.Surface)
            .border(1.dp, if (owned) DiscoverColors.Accent else DiscoverColors.Line, ChipShape)
            .clickable(onClick = onToggle)
            .padding(start = 12.dp, end = if (isCustom) 4.dp else 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = if (owned) Icons.Rounded.Check else toolIcon(tool),
            contentDescription = null,
            tint = if (owned) DiscoverColors.Accent else DiscoverColors.InkMuted,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = tool,
            fontSize = 13.sp,
            fontWeight = if (owned) FontWeight.SemiBold else FontWeight.Normal,
            color = if (owned) DiscoverColors.Accent else DiscoverColors.Ink,
        )
        if (isCustom) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Remove $tool",
                tint = DiscoverColors.InkMuted,
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onRemove)
                    .padding(4.dp),
            )
        }
    }
}

/** Kolom tambah alat, gayanya sama dengan search bar di Discover. */
@Composable
fun AddToolField(
    onAdd: (String) -> Boolean,
    modifier: Modifier = Modifier,
) {
    var text by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current
    val shape = RoundedCornerShape(14.dp)

    fun submit() {
        if (text.isBlank()) return
        if (onAdd(text)) {
            text = ""
            error = null
            focusManager.clearFocus()
        } else {
            error = "\"${text.trim()}\" is already in your list."
        }
    }

    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(shape)
                .background(DiscoverColors.Surface)
                .border(1.dp, if (error != null) DiscoverColors.Missing else DiscoverColors.Line, shape)
                .padding(start = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (text.isEmpty()) {
                    Text("e.g. Air fryer", fontSize = 15.sp, color = DiscoverColors.InkMuted)
                }
                BasicTextField(
                    value = text,
                    onValueChange = { text = it.take(24); error = null },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 15.sp, color = DiscoverColors.Ink),
                    cursorBrush = SolidColor(DiscoverColors.Accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Text(
                text = "Add",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (text.isNotBlank()) DapurColors.OnAction else DiscoverColors.InkMuted,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (text.isNotBlank()) DapurColors.Action else DiscoverColors.Placeholder)
                    .clickable(enabled = text.isNotBlank()) { submit() }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
        if (error != null) {
            Text(error!!, color = DiscoverColors.Missing, fontSize = 12.sp, modifier = Modifier.padding(start = 4.dp, top = 6.dp))
        }
    }
}

@Composable
fun AccountTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    supporting: String,
    isError: Boolean = false,
    singleLine: Boolean = true,
    placeholder: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it, color = DiscoverColors.InkMuted) } },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        isError = isError,
        supportingText = { Text(supporting) },
        shape = RoundedCornerShape(14.dp),
        colors = accountFieldColors(),
    )
}

@Composable
fun accountFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = DiscoverColors.Surface,
    unfocusedContainerColor = DiscoverColors.Surface,
    focusedBorderColor = DiscoverColors.Accent,
    unfocusedBorderColor = DiscoverColors.Line,
    focusedLabelColor = DiscoverColors.Accent,
    unfocusedLabelColor = DiscoverColors.InkMuted,
    focusedTextColor = DiscoverColors.Ink,
    unfocusedTextColor = DiscoverColors.Ink,
    cursorColor = DiscoverColors.Accent,
    errorBorderColor = DiscoverColors.Missing,
    errorLabelColor = DiscoverColors.Missing,
    errorSupportingTextColor = DiscoverColors.Missing,
)

// ---------------------------------------------------------------------------
// Preview komponen: buka panel Split / Design di Android Studio.
// Klik bagian mana pun di Preview untuk langsung lompat ke kodenya.
// ---------------------------------------------------------------------------

@Preview(name = "Profile header - signed in", showBackground = true, backgroundColor = 0xFFF7F6F2)
@Composable
private fun ProfileHeaderPreview() {
    DapurWawaTheme {
        ProfileHeader(
            profile = AccountPreviewData.profile,
            email = "dava@example.com",
            isGuest = false,
            favoriteCount = 3,
            uploadedCount = 2,
            toolCount = 4,
            onEditProfile = {},
            onSignIn = {},
            onSignOut = {},
        )
    }
}

@Preview(name = "Profile header - empty bio", showBackground = true, backgroundColor = 0xFFF7F6F2)
@Composable
private fun ProfileHeaderEmptyBioPreview() {
    DapurWawaTheme {
        ProfileHeader(
            profile = AccountPreviewData.profile.copy(bio = ""),
            email = "dava@example.com",
            isGuest = false,
            favoriteCount = 0,
            uploadedCount = 0,
            toolCount = 2,
            onEditProfile = {},
            onSignIn = {},
            onSignOut = {},
        )
    }
}

@Preview(name = "Recipe rows", showBackground = true, backgroundColor = 0xFFF7F6F2)
@Composable
private fun RecipeRowsPreview() {
    val recipe = DummyRecipes.all.first()
    DapurWawaTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FavoriteRecipeRow(recipe = recipe, onClick = {}, onRemove = {})
            MyRecipeRow(
                recipe = recipe.copy(isUserRecipe = true, isPublic = false, area = "Community"),
                onClick = {},
                onEdit = {},
                onToggleVisibility = {},
                onDelete = {},
            )
        }
    }
}

@Preview(name = "Tabs, filter, tool chips, add tool", showBackground = true, backgroundColor = 0xFFF7F6F2)
@Composable
private fun AccountControlsPreview() {
    DapurWawaTheme {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AccountTabs(selected = AccountTab.MY_RECIPES, onSelect = {})
            VisibilityFilter(
                showPublic = true,
                publicCount = 2,
                privateCount = 1,
                onChange = {},
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolChip(tool = CookingTools.KOMPOR, owned = true, isCustom = false, onToggle = {}, onRemove = {})
                ToolChip(tool = CookingTools.OVEN, owned = false, isCustom = false, onToggle = {}, onRemove = {})
                ToolChip(tool = "Air fryer", owned = true, isCustom = true, onToggle = {}, onRemove = {})
            }
            AddToolField(onAdd = { true }, modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}
