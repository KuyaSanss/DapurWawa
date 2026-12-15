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
import com.gavin.dapurwawa.ui.discover.DiscoverColors
import com.gavin.dapurwawa.ui.theme.DapurWawaTheme
import androidx.compose.ui.tooling.preview.Preview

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
    UploadRecipeContent(
        form = form,
        actions = viewModel,
        onBack = onBack,
        onPickImage = { pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        onSave = { if (viewModel.save()) onSaved() },
    )
}

/** Stateless: hanya menggambar form Upload / Edit recipe dari [form]. Dipakai juga oleh Preview. */
@Composable
fun UploadRecipeContent(
    form: UploadFormState,
    actions: UploadFormActions,
    onBack: () -> Unit,
    onPickImage: () -> Unit,
    onSave: () -> Unit,
) {
    Scaffold(
        containerColor = DiscoverColors.Background,
        topBar = { UploadTopBar(title = if (form.isEditing) "Edit recipe" else "Upload recipe", onBack = onBack) },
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
                    onPick = onPickImage,
                    onRemove = actions::removeImage,
                )
            }
            item(key = "name") {
                FormLabel("Recipe name")
                FormField(form.name, actions::onNameChange, "e.g. Soy sauce egg rice")
            }
            item(key = "category-time") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        FormLabel("Category")
                        CategoryDropdown(form.category, actions::onCategoryChange)
                    }
                    Column(Modifier.weight(1f)) {
                        FormLabel("Cooking time")
                        FormField(form.cookTime, actions::onCookTimeChange, "20", suffix = "min", keyboardType = KeyboardType.Number)
                    }
                }
            }
            item(key = "servings") {
                FormLabel("Servings")
                FormField(form.servings, actions::onServingsChange, "2", suffix = "servings", keyboardType = KeyboardType.Number)
            }
            ingredientRows(form, actions)
            stepRows(form, actions)
            item(key = "tools") {
                FormLabel("Cooking tools")
                ToolChips(form.tools, actions::onToolToggle)
            }
            item(key = "video") {
                FormLabel("Video link (optional)")
                FormField(form.videoUrl, actions::onVideoUrlChange, "https://youtube.com/...", keyboardType = KeyboardType.Uri)
            }
            item(key = "visibility") {
                FormLabel("Who can see it?")
                VisibilityOption(
                    selected = form.isPublic,
                    icon = Icons.Rounded.Public,
                    title = "Public",
                    helper = "Shown in Discover for other students to see.",
                    onClick = { actions.onVisibilityChange(true) },
                )
                Spacer(Modifier.height(8.dp))
                VisibilityOption(
                    selected = !form.isPublic,
                    icon = Icons.Rounded.Lock,
                    title = "Private",
                    helper = "Only for you, kept in My Recipes.",
                    onClick = { actions.onVisibilityChange(false) },
                )
            }
            item(key = "save") {
                Column(Modifier.navigationBarsPadding().padding(bottom = 16.dp)) {
                    form.error?.let {
                        Text(
                            text = it,
                            color = DiscoverColors.Missing,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                        )
                    }
                    PillButton(
                        text = if (form.isEditing) "Save changes" else "Save recipe",
                        onClick = onSave,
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
                .background(DiscoverColors.Surface)
                .border(1.dp, DiscoverColors.Line, CircleShape),
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = DiscoverColors.Ink)
        }
        Text(
            text = title,
            color = DiscoverColors.Ink,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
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
            .dashedBorder(DiscoverColors.Line)
            .clip(RoundedCornerShape(20.dp))
            .background(DiscoverColors.Surface)
            .clickable(onClick = onPick),
        contentAlignment = Alignment.Center,
    ) {
        when {
            isLoading -> CircularProgressIndicator(color = DiscoverColors.Accent)
            imageUri != null -> {
                RecipeImage(url = imageUri, contentDescription = "Recipe photo", modifier = Modifier.fillMaxSize())
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.9f)),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = DiscoverColors.Ink, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = "Tap to change photo",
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
                Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = DiscoverColors.Accent, modifier = Modifier.size(32.dp))
                Spacer(Modifier.height(8.dp))
                Text("Add a photo", color = DiscoverColors.Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text("JPG or PNG from your gallery", color = DiscoverColors.InkMuted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun FormLabel(text: String) {
    Text(
        text = text,
        color = DiscoverColors.Ink,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 6.dp),
    )
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = DiscoverColors.Surface,
    unfocusedContainerColor = DiscoverColors.Surface,
    focusedBorderColor = DiscoverColors.Accent,
    unfocusedBorderColor = DiscoverColors.Line,
    focusedTextColor = DiscoverColors.Ink,
    unfocusedTextColor = DiscoverColors.Ink,
    cursorColor = DiscoverColors.Accent,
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
        placeholder = { Text(placeholder, color = DiscoverColors.InkMuted, fontSize = 14.sp) },
        suffix = suffix?.let { { Text(it, color = DiscoverColors.InkMuted, fontSize = 13.sp) } },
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
                .background(DiscoverColors.Surface)
                .border(1.dp, DiscoverColors.Line, RoundedCornerShape(16.dp))
                .clickable { expanded = true }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(selected, color = DiscoverColors.Ink, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = DiscoverColors.Ink)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = DiscoverColors.Surface,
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

private fun LazyListScope.ingredientRows(form: UploadFormState, actions: UploadFormActions) {
    item(key = "ingredients-label") { FormLabel("Ingredients & amounts") }
    itemsIndexed(form.ingredients, key = { _, it -> "ing-${it.key}" }) { _, ingredient ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FormField(
                value = ingredient.name,
                onValueChange = { actions.updateIngredient(ingredient.key, name = it.take(40)) },
                placeholder = "Ingredient",
                modifier = Modifier.weight(1.5f),
            )
            FormField(
                value = ingredient.measure,
                onValueChange = { actions.updateIngredient(ingredient.key, measure = it.take(20)) },
                placeholder = "Amount",
                modifier = Modifier.weight(1f),
            )
            RemoveButton(enabled = form.ingredients.size > 1) { actions.removeIngredient(ingredient.key) }
        }
    }
    item(key = "ingredients-add") { AddRowButton("Add ingredient", actions::addIngredient) }
}

private fun LazyListScope.stepRows(form: UploadFormState, actions: UploadFormActions) {
    item(key = "steps-label") { FormLabel("Steps") }
    itemsIndexed(form.steps, key = { _, it -> "step-${it.key}" }) { index, step ->
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(DiscoverColors.AccentSoft),
                contentAlignment = Alignment.Center,
            ) {
                Text("${index + 1}", color = DiscoverColors.Accent, fontWeight = FontWeight.SemiBold)
            }
            FormField(
                value = step.text,
                onValueChange = { actions.updateStep(step.key, it.take(300)) },
                placeholder = "Describe step ${index + 1}...",
                singleLine = false,
                modifier = Modifier.weight(1f),
            )
            Box(Modifier.padding(top = 4.dp)) {
                RemoveButton(enabled = form.steps.size > 1) { actions.removeStep(step.key) }
            }
        }
    }
    item(key = "steps-add") { AddRowButton("Add step", actions::addStep) }
}

@Composable
private fun RemoveButton(enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(40.dp)) {
        Icon(
            Icons.Rounded.Close,
            contentDescription = "Remove row",
            tint = if (enabled) DiscoverColors.InkMuted else DiscoverColors.Line,
        )
    }
}

@Composable
private fun AddRowButton(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .dashedBorder(DiscoverColors.Line, cornerRadius = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(DiscoverColors.Surface)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Add, contentDescription = null, tint = DiscoverColors.Ink, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = DiscoverColors.Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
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
                label = { Text(tool, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal) },
                leadingIcon = {
                    Icon(
                        if (isSelected) Icons.Rounded.Check else toolIcon(tool),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                shape = RoundedCornerShape(10.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = DiscoverColors.Surface,
                    labelColor = DiscoverColors.Ink,
                    iconColor = DiscoverColors.InkMuted,
                    selectedContainerColor = DiscoverColors.AccentSoft,
                    selectedLabelColor = DiscoverColors.Accent,
                    selectedLeadingIconColor = DiscoverColors.Accent,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = DiscoverColors.Line,
                    selectedBorderColor = DiscoverColors.Accent,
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
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) DiscoverColors.AccentSoft else DiscoverColors.Surface)
            .border(1.dp, if (selected) DiscoverColors.Accent else DiscoverColors.Line, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = DiscoverColors.Accent)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = DiscoverColors.Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(helper, color = DiscoverColors.InkMuted, fontSize = 12.sp)
        }
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = DiscoverColors.Accent, unselectedColor = DiscoverColors.InkMuted),
        )
    }
}

// Preview: buka panel Split / Design di Android Studio. Klik bagian mana pun untuk lompat ke kodenya.

/** Versi kosong dari [UploadFormActions], hanya untuk Preview. */
private object PreviewUploadActions : UploadFormActions {
    override fun onNameChange(value: String) {}
    override fun onCategoryChange(value: String) {}
    override fun onCookTimeChange(value: String) {}
    override fun onServingsChange(value: String) {}
    override fun onVideoUrlChange(value: String) {}
    override fun onVisibilityChange(isPublic: Boolean) {}
    override fun onToolToggle(tool: String) {}
    override fun addIngredient() {}
    override fun updateIngredient(key: Long, name: String?, measure: String?) {}
    override fun removeIngredient(key: Long) {}
    override fun addStep() {}
    override fun updateStep(key: Long, text: String) {}
    override fun removeStep(key: Long) {}
    override fun removeImage() {}
}

@Preview(name = "Upload recipe - empty", showBackground = true, heightDp = 1600)
@Composable
private fun UploadRecipeEmptyPreview() {
    DapurWawaTheme {
        UploadRecipeContent(
            form = UploadFormState(),
            actions = PreviewUploadActions,
            onBack = {},
            onPickImage = {},
            onSave = {},
        )
    }
}

@Preview(name = "Edit recipe - filled (with error)", showBackground = true, heightDp = 1900)
@Composable
private fun UploadRecipeFilledPreview() {
    DapurWawaTheme {
        UploadRecipeContent(
            form = UploadFormState(
                isEditing = true,
                name = "Nasi telur kecap",
                category = "Breakfast",
                cookTime = "15",
                servings = "1",
                ingredients = listOf(
                    IngredientInput(0, "Rice", "1 plate"),
                    IngredientInput(1, "Egg", "2"),
                    IngredientInput(2, "Sweet soy sauce", "2 tbsp"),
                ),
                steps = listOf(
                    StepInput(3, "Fry the eggs sunny side up."),
                    StepInput(4, "Put the eggs on the rice and pour the soy sauce on top."),
                ),
                tools = setOf(CookingTools.KOMPOR, CookingTools.TEFLON),
                videoUrl = "https://youtube.com/watch?v=example",
                isPublic = false,
                error = "The video link must start with http:// or https://",
            ),
            actions = PreviewUploadActions,
            onBack = {},
            onPickImage = {},
            onSave = {},
        )
    }
}
