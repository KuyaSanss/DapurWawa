package com.gavin.dapurwawa.ui.placeholder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gavin.dapurwawa.ui.components.PillButton
import com.gavin.dapurwawa.ui.theme.DapurColors
import com.gavin.dapurwawa.ui.theme.DapurWawaTheme
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun PlaceholderTabScreen(
    title: String,
    owner: String,
    description: String,
    onOpenRandomRecipe: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(DapurColors.SurfaceLight),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Construction, contentDescription = null, tint = DapurColors.PrimaryDark, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("Halaman $title", color = DapurColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Sedang dikerjakan oleh $owner.\n$description",
            color = DapurColors.TextSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        PillButton(text = "Buka resep acak", onClick = onOpenRandomRecipe, icon = Icons.Rounded.Shuffle)
    }
}

@Preview(name = "Home (placeholder)", showBackground = true, heightDp = 800)
@Composable
private fun PlaceholderTabPreview() {
    DapurWawaTheme {
        PlaceholderTabScreen(
            title = "Home",
            owner = "Rafi",
            description = "Ide Hari Ini, Resep Hemat, Masak Cepat, dan Terakhir Dilihat.",
            onOpenRandomRecipe = {},
        )
    }
}
