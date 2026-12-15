package com.gavin.dapurwawa.ui.discover.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gavin.dapurwawa.ui.discover.DiscoverColors

/** Search bar untuk mencari NAMA resep (TheMealDB search.php?s=). */
@Composable
fun RecipeSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(DiscoverColors.Surface)
            .border(1.dp, DiscoverColors.Line, RoundedCornerShape(14.dp))
            .padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = DiscoverColors.InkMuted,
            modifier = Modifier.size(20.dp),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) {
                Text(
                    text = "Search recipes, e.g. omelette",
                    fontSize = 15.sp,
                    color = DiscoverColors.InkMuted,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(fontSize = 15.sp, color = DiscoverColors.Ink),
                cursorBrush = SolidColor(DiscoverColors.Accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (value.isNotEmpty()) {
            IconButton(onClick = { onValueChange("") }, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Clear search",
                    tint = DiscoverColors.InkMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/**
 * Tombol dropdown berisi daftar pilihan dengan checkbox.
 * Boleh centang lebih dari satu; menu tetap terbuka sampai user tap di luar menu.
 */
@Composable
fun FilterDropdown(
    label: String,
    options: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // State buka/tutup menu cukup di UI (bukan data penting, jadi tidak perlu di ViewModel)
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    val isActive = selected.isNotEmpty()

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(if (isActive) DiscoverColors.AccentSoft else DiscoverColors.Surface)
                .border(1.dp, if (isActive) DiscoverColors.Accent else DiscoverColors.Line, shape)
                .clickable { expanded = true }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                // Contoh: "Ingredients" atau "Ingredients (2)"
                text = if (isActive) "$label (${selected.size})" else label,
                fontSize = 14.sp,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isActive) DiscoverColors.Accent else DiscoverColors.Ink,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = null,
                tint = if (isActive) DiscoverColors.Accent else DiscoverColors.InkMuted,
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = DiscoverColors.Surface,
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = option, fontSize = 14.sp, color = DiscoverColors.Ink) },
                    leadingIcon = {
                        // onCheckedChange = null: yang diklik seluruh baris, bukan hanya kotaknya
                        Checkbox(
                            checked = option in selected,
                            onCheckedChange = null,
                            colors = CheckboxDefaults.colors(checkedColor = DiscoverColors.Accent),
                        )
                    },
                    onClick = { onToggle(option) },
                )
            }
        }
    }
}

/** Tab kategori (TheMealDB filter.php?c=). null = semua kategori. */
@Composable
fun CategoryTabs(
    categories: List<String>,
    selected: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.background(DiscoverColors.Background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            CategoryTab(label = "All", isSelected = selected == null, onClick = { onSelect(null) })
            categories.forEach { category ->
                CategoryTab(
                    label = category,
                    isSelected = selected == category,
                    onClick = { onSelect(category) },
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = DiscoverColors.Line)
    }
}

@Composable
private fun CategoryTab(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(top = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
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
