package com.gavin.dapurwawa.ui.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.data.model.UserProfile
import com.gavin.dapurwawa.ui.components.RecipeImage
import com.gavin.dapurwawa.ui.components.toolIcon
import com.gavin.dapurwawa.ui.theme.DapurColors

@Composable
fun ProfileAvatar(initials: String, modifier: Modifier = Modifier, size: Int = 68) {
    Box(
        modifier = modifier
            .size(size.dp)
            .shadow(6.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(DapurColors.Secondary, DapurColors.Primary)))
            .border(3.dp, Color.White, RoundedCornerShape(22.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(initials, color = DapurColors.TextPrimary, fontSize = (size / 3).sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun ProfileHeader(
    profile: UserProfile,
    favoriteCount: Int,
    uploadedCount: Int,
    toolCount: Int,
    onEditProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(DapurColors.SurfaceLight)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 22.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProfileAvatar(profile.initials)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = profile.name,
                    color = DapurColors.TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = profile.bio,
                    color = DapurColors.TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatItem(favoriteCount, "Disimpan", Modifier.weight(1f))
            StatDivider()
            StatItem(uploadedCount, "Diupload", Modifier.weight(1f))
            StatDivider()
            StatItem(toolCount, "Alat", Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            OutlinedButton(
                onClick = onEditProfile,
                shape = CircleShape,
                border = BorderStroke(1.dp, DapurColors.PrimaryDark),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, tint = DapurColors.TextPrimary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("Edit Profil", color = DapurColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun StatItem(value: Int, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), color = DapurColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = DapurColors.TextSecondary, fontSize = 11.sp)
    }
}

@Composable
private fun StatDivider() {
    Box(
        Modifier
            .width(1.dp)
            .height(32.dp)
            .background(DapurColors.Secondary),
    )
}

@Composable
fun AccountTabs(
    selected: AccountTab,
    onSelect: (AccountTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth()) {
        AccountTab.entries.forEach { tab ->
            val isSelected = tab == selected
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(tab) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = when (tab) {
                            AccountTab.FAVORITES -> if (isSelected) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder
                            AccountTab.MY_RECIPES -> Icons.Rounded.MenuBook
                            AccountTab.TOOLS -> toolIcon("")
                        },
                        contentDescription = null,
                        tint = if (isSelected) DapurColors.PrimaryDark else DapurColors.TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = tab.label,
                        color = if (isSelected) DapurColors.TextPrimary else DapurColors.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    )
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(if (isSelected) 3.dp else 1.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) DapurColors.PrimaryDark else DapurColors.Secondary.copy(alpha = 0.6f)),
                )
            }
        }
    }
}

@Composable
fun VisibilitySegmentedControl(
    showPublic: Boolean,
    publicCount: Int,
    privateCount: Int,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(DapurColors.SurfaceLight)
            .padding(4.dp),
    ) {
        SegmentItem("Publik ($publicCount)", showPublic, Modifier.weight(1f)) { onChange(true) }
        SegmentItem("Privat ($privateCount)", !showPublic, Modifier.weight(1f)) { onChange(false) }
    }
}

@Composable
private fun SegmentItem(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .then(if (selected) Modifier.shadow(3.dp, CircleShape) else Modifier)
            .clip(CircleShape)
            .background(if (selected) Color.White else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = DapurColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
        )
    }
}

@Composable
fun FavoriteRecipeCard(
    recipe: Recipe,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RecipeGridCard(
        recipe = recipe,
        onClick = onClick,
        modifier = modifier,
        topEnd = {
            CardIconButton(
                icon = Icons.Rounded.Favorite,
                contentDescription = "Hapus dari favorit",
                tint = DapurColors.Danger,
                onClick = onRemove,
            )
        },
    )
}

@Composable
fun MyRecipeCard(
    recipe: Recipe,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onToggleVisibility: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    RecipeGridCard(
        recipe = recipe,
        onClick = onClick,
        modifier = modifier,
        topStart = { VisibilityBadge(recipe.isPublic) },
        topEnd = {
            Box {
                CardIconButton(
                    icon = Icons.Rounded.MoreHoriz,
                    contentDescription = "Menu resep",
                    tint = DapurColors.TextPrimary,
                    onClick = { menuOpen = true },
                )
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                ) {
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                        onClick = { menuOpen = false; onEdit() },
                    )
                    DropdownMenuItem(
                        text = { Text(if (recipe.isPublic) "Ubah ke Privat" else "Ubah ke Publik") },
                        leadingIcon = {
                            Icon(if (recipe.isPublic) Icons.Rounded.Lock else Icons.Rounded.LockOpen, contentDescription = null)
                        },
                        onClick = { menuOpen = false; onToggleVisibility() },
                    )
                    DropdownMenuItem(
                        text = { Text("Hapus", color = DapurColors.Danger) },
                        leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = DapurColors.Danger) },
                        onClick = { menuOpen = false; onDelete() },
                    )
                }
            }
        },
    )
}

@Composable
private fun RecipeGridCard(
    recipe: Recipe,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    topStart: (@Composable () -> Unit)? = null,
    topEnd: (@Composable () -> Unit)? = null,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DapurColors.Card),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box {
            RecipeImage(
                url = recipe.imageUrl,
                contentDescription = recipe.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.1f),
            )
            if (topStart != null) Box(Modifier.align(Alignment.TopStart).padding(8.dp)) { topStart() }
            if (topEnd != null) Box(Modifier.align(Alignment.TopEnd).padding(6.dp)) { topEnd() }
        }
        Column(Modifier.padding(12.dp)) {
            Text(
                text = recipe.name,
                color = DapurColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp,
            )
            val meta = listOfNotNull(
                recipe.category.takeIf { it.isNotBlank() },
                recipe.area.takeIf { it.isNotBlank() },
            ).joinToString(" • ")
            if (meta.isNotEmpty()) {
                Text(meta, color = DapurColors.TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                recipe.tools.take(3).forEach { tool ->
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(DapurColors.Background),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(toolIcon(tool), contentDescription = tool, tint = DapurColors.PrimaryDark, modifier = Modifier.size(14.dp))
                    }
                }
                Spacer(Modifier.weight(1f))
                recipe.cookTimeMinutes?.let {
                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = DapurColors.TextSecondary, modifier = Modifier.size(13.dp))
                    Text(" $it mnt", color = DapurColors.TextSecondary, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun CardIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.9f)),
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun VisibilityBadge(isPublic: Boolean) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (isPublic) DapurColors.Secondary else DapurColors.TextPrimary)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val color = if (isPublic) DapurColors.TextPrimary else Color.White
        Icon(
            imageVector = if (isPublic) Icons.Rounded.Public else Icons.Rounded.Lock,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(12.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(if (isPublic) "Publik" else "Privat", color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ToolCard(
    tool: String,
    owned: Boolean,
    isCustom: Boolean,
    onToggle: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onToggle,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = if (owned) DapurColors.Primary.copy(alpha = 0.35f) else DapurColors.Card),
        border = BorderStroke(1.5.dp, if (owned) DapurColors.PrimaryDark else DapurColors.SurfaceLight),
    ) {
        Box(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (owned) Color.White else DapurColors.Background),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(toolIcon(tool), contentDescription = null, tint = DapurColors.PrimaryDark)
                }
                Spacer(Modifier.height(10.dp))
                Text(tool, color = DapurColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = if (owned) "Sudah punya" else "Belum punya",
                    color = if (owned) DapurColors.PrimaryDark else DapurColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Row(Modifier.align(Alignment.TopEnd).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (isCustom) {
                    IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Hapus alat", tint = DapurColors.TextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
                Icon(
                    imageVector = if (owned) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (owned) DapurColors.PrimaryDark else DapurColors.Secondary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun AddToolField(
    onAdd: (String) -> Boolean,
    modifier: Modifier = Modifier,
) {
    var text by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current

    fun submit() {
        if (text.isBlank()) return
        if (onAdd(text)) {
            text = ""
            error = null
            focusManager.clearFocus()
        } else {
            error = "Alat \"${text.trim()}\" sudah ada."
        }
    }

    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(24); error = null },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Tambah alat lain, mis. Air fryer", fontSize = 13.sp) },
                singleLine = true,
                shape = CircleShape,
                isError = error != null,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = DapurColors.PrimaryDark,
                    unfocusedBorderColor = DapurColors.SurfaceLight,
                ),
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = { submit() },
                enabled = text.isNotBlank(),
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(if (text.isNotBlank()) DapurColors.Primary else DapurColors.SurfaceLight),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tambah alat", tint = DapurColors.TextPrimary)
            }
        }
        if (error != null) {
            Text(error!!, color = DapurColors.Danger, fontSize = 12.sp, modifier = Modifier.padding(start = 16.dp, top = 4.dp))
        }
    }
}
