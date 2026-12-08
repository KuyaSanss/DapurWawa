package com.gavin.dapurwawa.ui.upload

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gavin.dapurwawa.data.model.CookingTools
import com.gavin.dapurwawa.data.model.RecipeCategories
import com.gavin.dapurwawa.ui.components.PillButton
import com.gavin.dapurwawa.ui.components.RecipeImage
import com.gavin.dapurwawa.ui.components.dashedBorder
import com.gavin.dapurwawa.ui.components.toolIcon
import com.gavin.dapurwawa.ui.theme.DapurColors

@Composable
fun UploadRecipeScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: UploadRecipeViewModel = viewModel(factory = UploadRecipeViewModel.Factory),
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.onImagePicked(uri)
    }

    Scaffold(
        containerColor = DapurColors.Background,
        topBar = { UploadTopBar(title = if (form.isEditing) "Edit Resep" else "Upload Resep", onBack = onBack) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "photo") {
                PhotoPicker(
                    imageUri = form.imageUri,
                    isLoading = form.isImageLoading,
                    onPick = { pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    onRemove = viewModel::removeImage,
                )
            }
            item(key = "name") {
                FormLabel("Nama resep")
                FormField(form.name, viewModel::onNameChange, "Contoh: Nasi Telur Kecap")
            }
            item(key = "category-time") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        FormLabel("Kategori")
                        CategoryDropdown(form.category, viewModel::onCategoryChange)
                    }
                    Column(Modifier.weight(1f)) {
                        FormLabel("Waktu masak")
                        FormField(form.cookTime, viewModel::onCookTimeChange, "20", suffix = "menit", keyboardType = KeyboardType.Number)
                    }
                }
            }
            item(key = "servings") {
                FormLabel("Porsi")
                FormField(form.servings, viewModel::onServingsChange, "2", suffix = "porsi", keyboardType = KeyboardType.Number)
            }
            ingredientRows(form, viewModel)
            stepRows(form, viewModel)
            item(key = "tools") {
                FormLabel("Alat masak")
                ToolChips(form.tools, viewModel::onToolToggle)
            }
            item(key = "video") {
                FormLabel("Link video (opsional)")
                FormField(form.videoUrl, viewModel::onVideoUrlChange, "https://youtube.com/...", keyboardType = KeyboardType.Uri)
            }
            item(key = "visibility") {
                FormLabel("Siapa yang bisa melihat?")
                VisibilityOption(
                    selected = form.isPublic,
                    icon = Icons.Rounded.Public,
                    title = "Publik",
                    helper = "Tampil di Discover, bisa dilihat anak kos lain.",
                    onClick = { viewModel.onVisibilityChange(true) },
                )
                Spacer(Modifier.height(8.dp))
                VisibilityOption(
                    selected = !form.isPublic,
                    icon = Icons.Rounded.Lock,
                    title = "Privat",
                    helper = "Hanya untukmu, tersimpan di Resep Saya.",
                    onClick = { viewModel.onVisibilityChange(false) },
                )
            }
            item(key = "save") {
                Column(Modifier.navigationBarsPadding().padding(bottom = 16.dp)) {
                    form.error?.let {
                        Text(
                            text = it,
                            color = DapurColors.Danger,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                        )
                    }
                    PillButton(
                        text = if (form.isEditing) "Simpan Perubahan" else "Simpan Resep",
                        onClick = { if (viewModel.save()) onSaved() },
                        icon = Icons.Rounded.Check,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun UploadTopBar(title: String, onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(44.dp)
                .clip(CircleShape)
                .background(DapurColors.SurfaceLight),
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = DapurColors.TextPrimary)
        }
        Text(
            text = title,
            color = DapurColors.TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
private fun PhotoPicker(imageUri: String?, isLoading: Boolean, onPick: () -> Unit, onRemove: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .dashedBorder(DapurColors.PrimaryDark.copy(alpha = 0.5f))
            .clip(RoundedCornerShape(20.dp))
            .background(DapurColors.SurfaceLight.copy(alpha = 0.6f))
            .clickable(onClick = onPick),
        contentAlignment = Alignment.Center,
    ) {
        when {
            isLoading -> CircularProgressIndicator(color = DapurColors.PrimaryDark)
            imageUri != null -> {
                RecipeImage(url = imageUri, contentDescription = "Foto resep", modifier = Modifier.fillMaxSize())
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.9f)),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Hapus foto", tint = DapurColors.TextPrimary, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = "Ketuk untuk ganti foto",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(10.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
            else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = DapurColors.PrimaryDark, modifier = Modifier.size(32.dp))
                Spacer(Modifier.height(8.dp))
                Text("Tambah foto", color = DapurColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Text("JPG atau PNG dari galeri", color = DapurColors.TextSecondary, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun FormLabel(text: String) {
    Text(
        text = text,
        color = DapurColors.TextPrimary,
        fontSize = 14.sp,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(bottom = 6.dp),
    )
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedBorderColor = DapurColors.PrimaryDark,
    unfocusedBorderColor = DapurColors.SurfaceLight,
    focusedTextColor = DapurColors.TextPrimary,
    unfocusedTextColor = DapurColors.TextPrimary,
    cursorColor = DapurColors.PrimaryDark,
)

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    suffix: String? = null,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = { Text(placeholder, color = DapurColors.TextSecondary.copy(alpha = 0.7f), fontSize = 14.sp) },
        suffix = suffix?.let { { Text(it, color = DapurColors.TextSecondary, fontSize = 13.sp) } },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = fieldColors(),
    )
}

@Composable
private fun CategoryDropdown(selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .border(1.dp, DapurColors.SurfaceLight, RoundedCornerShape(16.dp))
                .clickable { expanded = true }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(selected, color = DapurColors.TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = DapurColors.TextPrimary)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp),
        ) {
            RecipeCategories.ALL.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category, fontWeight = if (category == selected) FontWeight.Bold else FontWeight.Normal) },
                    onClick = {
                        onSelect(category)
                        expanded = false
                    },
                )
            }
        }
    }
}

private fun LazyListScope.ingredientRows(form: UploadFormState, viewModel: UploadRecipeViewModel) {
    item(key = "ingredients-label") { FormLabel("Bahan & takaran") }
    itemsIndexed(form.ingredients, key = { _, it -> "ing-${it.key}" }) { _, ingredient ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FormField(
                value = ingredient.name,
                onValueChange = { viewModel.updateIngredient(ingredient.key, name = it.take(40)) },
                placeholder = "Bahan",
                modifier = Modifier.weight(1.5f),
            )
            FormField(
                value = ingredient.measure,
                onValueChange = { viewModel.updateIngredient(ingredient.key, measure = it.take(20)) },
                placeholder = "Takaran",
                modifier = Modifier.weight(1f),
            )
            RemoveButton(enabled = form.ingredients.size > 1) { viewModel.removeIngredient(ingredient.key) }
        }
    }
    item(key = "ingredients-add") { AddRowButton("Tambah bahan", viewModel::addIngredient) }
}

private fun LazyListScope.stepRows(form: UploadFormState, viewModel: UploadRecipeViewModel) {
    item(key = "steps-label") { FormLabel("Langkah memasak") }
    itemsIndexed(form.steps, key = { _, it -> "step-${it.key}" }) { index, step ->
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(DapurColors.Primary),
                contentAlignment = Alignment.Center,
            ) {
                Text("${index + 1}", color = DapurColors.TextPrimary, fontWeight = FontWeight.ExtraBold)
            }
            FormField(
                value = step.text,
                onValueChange = { viewModel.updateStep(step.key, it.take(300)) },
                placeholder = "Tulis langkah ${index + 1}...",
                singleLine = false,
                modifier = Modifier.weight(1f),
            )
            Box(Modifier.padding(top = 4.dp)) {
                RemoveButton(enabled = form.steps.size > 1) { viewModel.removeStep(step.key) }
            }
        }
    }
    item(key = "steps-add") { AddRowButton("Tambah langkah", viewModel::addStep) }
}

@Composable
private fun RemoveButton(enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(40.dp)) {
        Icon(
            Icons.Rounded.Close,
            contentDescription = "Hapus baris",
            tint = if (enabled) DapurColors.TextSecondary else DapurColors.SurfaceLight,
        )
    }
}

@Composable
private fun AddRowButton(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .dashedBorder(DapurColors.PrimaryDark.copy(alpha = 0.5f), cornerRadius = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(DapurColors.SurfaceLight.copy(alpha = 0.5f))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Add, contentDescription = null, tint = DapurColors.TextPrimary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = DapurColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ToolChips(selected: Set<String>, onToggle: (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        (CookingTools.DEFAULTS + selected.filterNot { it in CookingTools.DEFAULTS }).forEach { tool ->
            val isSelected = tool in selected
            FilterChip(
                selected = isSelected,
                onClick = { onToggle(tool) },
                label = { Text(tool, fontWeight = FontWeight.SemiBold) },
                leadingIcon = { Icon(toolIcon(tool), contentDescription = null, modifier = Modifier.size(18.dp)) },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.White,
                    labelColor = DapurColors.TextPrimary,
                    iconColor = DapurColors.PrimaryDark,
                    selectedContainerColor = DapurColors.Primary,
                    selectedLabelColor = DapurColors.TextPrimary,
                    selectedLeadingIconColor = DapurColors.TextPrimary,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = DapurColors.SurfaceLight,
                    selectedBorderColor = DapurColors.PrimaryDark,
                ),
            )
        }
    }
}

@Composable
private fun VisibilityOption(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    helper: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) DapurColors.Primary.copy(alpha = 0.3f) else Color.White)
            .border(1.5.dp, if (selected) DapurColors.PrimaryDark else DapurColors.SurfaceLight, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = DapurColors.PrimaryDark)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = DapurColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            Text(helper, color = DapurColors.TextSecondary, fontSize = 12.sp)
        }
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = DapurColors.PrimaryDark, unselectedColor = DapurColors.Secondary),
        )
    }
}
