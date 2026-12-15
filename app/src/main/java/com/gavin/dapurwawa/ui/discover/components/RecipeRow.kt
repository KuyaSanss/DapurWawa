package com.gavin.dapurwawa.ui.discover.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.gavin.dapurwawa.data.model.Recipe
import com.gavin.dapurwawa.ui.discover.DiscoverColors
import com.gavin.dapurwawa.ui.discover.formatPrice

@Composable
fun RecipeRow(
    recipe: Recipe,
    price: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DiscoverColors.Surface)
            .border(1.dp, DiscoverColors.Line, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        AsyncImage(
            model = recipe.imageUrl,
            contentDescription = recipe.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(92.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(DiscoverColors.Placeholder),
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // Hasil dari filter.php kadang tidak punya area/kategori, jadi yang kosong dilewati
            val origin = listOf(recipe.area, recipe.category)
                .filter { it.isNotBlank() }
                .joinToString(" · ")
            if (origin.isNotEmpty()) {
                Text(
                    text = origin.uppercase(),
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DiscoverColors.InkMuted,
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
            // Jumlah bahan hanya diketahui kalau datanya lengkap (dari search.php)
            val details = mutableListOf<String>()
            if (recipe.ingredients.isNotEmpty()) {
                details.add("${recipe.ingredients.size} ingredients")
            }
            if (recipe.tools.isNotEmpty()) {
                details.add(recipe.tools.joinToString())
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
            // Perkiraan harga dari DapurWawa API ("-" kalau belum ada)
            Text(
                text = "Est. price: ${formatPrice(price)}",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = DiscoverColors.Accent,
            )
        }
    }
}

/** Kerangka abu-abu selama data masih loading. */
@Composable
fun RecipeRowPlaceholder(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DiscoverColors.Surface)
            .border(1.dp, DiscoverColors.Line, RoundedCornerShape(16.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier
                .size(92.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(DiscoverColors.Placeholder),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(0.35f, 0.8f, 0.55f).forEach { width ->
                Box(
                    Modifier
                        .fillMaxWidth(width)
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(DiscoverColors.Placeholder),
                )
            }
        }
    }
}
