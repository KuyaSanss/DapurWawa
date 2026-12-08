package com.gavin.dapurwawa.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.ui.components.LoadingState
import com.gavin.dapurwawa.ui.components.PillButton
import com.gavin.dapurwawa.ui.components.RecipeImage
import com.gavin.dapurwawa.ui.components.toolIcon
import com.gavin.dapurwawa.ui.theme.DapurColors
import kotlinx.coroutines.launch

@Composable
fun RecipeDetailScreen(
    onBack: () -> Unit,
    viewModel: RecipeDetailViewModel = viewModel(factory = RecipeDetailViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = DapurColors.Background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.navigationBarsPadding()) },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (val load = state.load) {
                DetailLoadState.Loading -> LoadingState("Memuat resep...")
                is DetailLoadState.Error -> DetailError(load.message, onRetry = viewModel::load)
                is DetailLoadState.Success -> DetailContent(
                    recipe = load.recipe,
                    isFavorite = state.isFavorite,
                    ownedTools = state.ownedTools,
                    onToggleFavorite = {
                        viewModel.toggleFavorite()?.let { saved ->
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(if (saved) "Disimpan ke Favorit" else "Dihapus dari Favorit")
                            }
                        }
                    },
                )
            }
            CircleButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Kembali",
                onClick = onBack,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(16.dp),
            )
        }
    }
}

@Composable
private fun CircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = DapurColors.TextPrimary,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.92f)),
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint)
    }
}

@Composable
private fun DetailError(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = DapurColors.PrimaryDark, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(12.dp))
        Text("Resep gagal dimuat", color = DapurColors.TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(6.dp))
        Text(message, color = DapurColors.TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        PillButton("Coba Lagi", onClick = onRetry, icon = Icons.Rounded.Refresh)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailContent(
    recipe: Recipe,
    isFavorite: Boolean,
    ownedTools: Set<String>,
    onToggleFavorite: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        item(key = "hero") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(300.dp),
            ) {
                RecipeImage(url = recipe.imageUrl, contentDescription = recipe.name, modifier = Modifier.fillMaxSize())
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(0.6f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.35f))),
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp),
                ) {
                    CircleButton(
                        icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isFavorite) "Hapus dari favorit" else "Simpan ke favorit",
                        onClick = onToggleFavorite,
                        tint = if (isFavorite) DapurColors.Danger else DapurColors.TextPrimary,
                    )
                }
            }
        }

        item(key = "title") {
            Column(
                modifier = Modifier
                    .offset(y = (-24).dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(DapurColors.Background)
                    .padding(start = 20.dp, end = 20.dp, top = 22.dp),
            ) {
                Text(recipe.name, color = DapurColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 30.sp)
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(recipe.category, recipe.area).filter { it.isNotBlank() }.forEach { InfoTag(it) }
                    recipe.cookTimeMinutes?.let { InfoTag("$it menit", Icons.Rounded.Timer) }
                    recipe.servings?.let { InfoTag("$it porsi", Icons.Rounded.Groups) }
                }
            }
        }

        item(key = "tools") {
            DetailSection("Alat yang Dibutuhkan") {
                val missing = recipe.tools.filterNot { it in ownedTools }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recipe.tools.forEach { tool -> ToolTag(tool, owned = tool in ownedTools) }
                }
                Spacer(Modifier.height(10.dp))
                ToolsNotice(missing = missing, needsOven = recipe.needsOven)
            }
        }

        item(key = "ingredients") {
            DetailSection("Bahan & Takaran", trailing = "${recipe.ingredients.size} bahan") {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                ) {
                    recipe.ingredients.forEachIndexed { index, ingredient ->
                        Row(Modifier.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(DapurColors.Primary),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                ingredient.name.replaceFirstChar { it.uppercase() },
                                color = DapurColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            Text(ingredient.measure, color = DapurColors.TextSecondary, fontSize = 13.sp, textAlign = TextAlign.End)
                        }
                        if (index < recipe.ingredients.lastIndex) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(DapurColors.Background),
                            )
                        }
                    }
                }
            }
        }

        item(key = "steps-title") {
            DetailSection("Langkah Memasak", trailing = "${recipe.steps.size} langkah") {}
        }
        itemsIndexed(recipe.steps, key = { index, _ -> "step-$index" }) { index, step ->
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 5.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .padding(14.dp),
            ) {
                Box(
                    Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(DapurColors.Primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${index + 1}", color = DapurColors.TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
                Spacer(Modifier.width(12.dp))
                Text(step, color = DapurColors.TextPrimary, fontSize = 14.sp, lineHeight = 21.sp, modifier = Modifier.weight(1f))
            }
        }

        recipe.videoUrl?.let { url ->
            item(key = "video") {
                PillButton(
                    text = "Tonton Video",
                    onClick = { runCatching { uriHandler.openUri(url) } },
                    icon = Icons.Rounded.PlayCircle,
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .fillMaxWidth()
                        .height(52.dp),
                )
            }
        }
        item(key = "bottom") { Spacer(Modifier.navigationBarsPadding()) }
    }
}

@Composable
private fun DetailSection(
    title: String,
    trailing: String? = null,
    content: @Composable () -> Unit,
) {
    Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = DapurColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            trailing?.let { Text(it, color = DapurColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
        }
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun InfoTag(text: String, icon: ImageVector? = null) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(DapurColors.SurfaceLight)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = DapurColors.TextPrimary, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(text, color = DapurColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ToolTag(tool: String, owned: Boolean) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (owned) DapurColors.Primary.copy(alpha = 0.45f) else Color.White)
            .border(1.dp, if (owned) DapurColors.PrimaryDark else DapurColors.SurfaceLight, CircleShape)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(toolIcon(tool), contentDescription = null, tint = DapurColors.PrimaryDark, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(tool, color = DapurColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        if (owned) {
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Rounded.CheckCircle, contentDescription = "Sudah punya", tint = DapurColors.PrimaryDark, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun ToolsNotice(missing: List<String>, needsOven: Boolean) {
    val allOwned = missing.isEmpty()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (allOwned) DapurColors.SurfaceLight else Color(0xFFFFF1E6))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (allOwned) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
            contentDescription = null,
            tint = if (allOwned) DapurColors.PrimaryDark else Color(0xFFB45309),
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = when {
                allOwned && !needsOven -> "Semua alat sudah kamu punya. Resep ini tanpa oven, aman untuk kos!"
                allOwned -> "Semua alat sudah kamu punya, siap masak!"
                else -> "Kamu belum punya: ${missing.joinToString()}. Atur di Akun → Alat Saya."
            },
            color = DapurColors.TextPrimary,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )
    }
}
