package com.gavin.dapurwawa.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Blender
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Microwave
import androidx.compose.material.icons.rounded.OutdoorGrill
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.material.icons.rounded.SoupKitchen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.gavin.dapurwawa.data.model.CookingTools
import com.gavin.dapurwawa.ui.discover.DiscoverColors
import com.gavin.dapurwawa.ui.theme.DapurColors
import com.gavin.dapurwawa.ui.theme.DapurWawaTheme
import androidx.compose.ui.tooling.preview.Preview

// Komponen bersama, memakai palet yang sama dengan halaman Discover.

fun toolIcon(tool: String): ImageVector = when (tool) {
    CookingTools.KOMPOR -> Icons.Rounded.LocalFireDepartment
    CookingTools.RICE_COOKER -> Icons.Rounded.RiceBowl
    CookingTools.MICROWAVE -> Icons.Rounded.Microwave
    CookingTools.OVEN -> Icons.Rounded.Kitchen
    CookingTools.TEFLON -> Icons.Rounded.OutdoorGrill
    CookingTools.PANCI -> Icons.Rounded.SoupKitchen
    else -> Icons.Rounded.Blender
}

fun Modifier.dashedBorder(
    color: Color = DiscoverColors.Line,
    cornerRadius: Dp = 16.dp,
    strokeWidth: Dp = 1.5.dp,
): Modifier = drawBehind {
    drawRoundRect(
        color = color,
        cornerRadius = CornerRadius(cornerRadius.toPx()),
        style = Stroke(
            width = strokeWidth.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
        ),
    )
}

@Composable
fun RecipeImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    SubcomposeAsyncImage(
        model = url,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier.background(DiscoverColors.Placeholder),
        loading = {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = DiscoverColors.Accent,
                    strokeWidth = 2.dp,
                )
            }
        },
        error = {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = DiscoverColors.InkMuted)
            }
        },
    )
}

/** Keadaan kosong bergaya Discover: teks di tengah, tanpa kotak berwarna. */
@Composable
fun EmptyStateCard(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = DiscoverColors.InkMuted, modifier = Modifier.size(32.dp))
        }
        Text(
            text = title,
            color = DiscoverColors.Ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = message,
            color = DiscoverColors.InkMuted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            PillButton(text = actionLabel, onClick = onAction, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = DapurColors.Action, // warna tombol aksi utama
    contentColor: Color = DapurColors.OnAction,
    outlined: Boolean = false,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        border = if (outlined) BorderStroke(1.dp, DiscoverColors.Line) else null,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = DiscoverColors.Placeholder,
            disabledContentColor = DiscoverColors.InkMuted,
        ),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

/** Judul bagian, sama dengan label bagian di Discover. */
@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    trailing: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, color = DiscoverColors.Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        if (trailing != null) {
            Text(trailing, color = DiscoverColors.InkMuted, fontSize = 12.sp)
        }
    }
}

@Composable
fun LoadingState(message: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = DiscoverColors.Accent)
        Spacer(Modifier.height(16.dp))
        Text(message, color = DiscoverColors.InkMuted, fontSize = 13.sp)
    }
}

// Preview: buka panel Split / Design di Android Studio. Klik bagian mana pun untuk lompat ke kodenya.

@Preview(name = "Buttons, section title, empty state", showBackground = true, backgroundColor = 0xFFF7F6F2)
@Composable
private fun CommonComponentsPreview() {
    DapurWawaTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle("Saved recipes", trailing = "3 recipes")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillButton(text = "Save", onClick = {})
                PillButton(
                    text = "Cancel",
                    onClick = {},
                    containerColor = DiscoverColors.Surface,
                    contentColor = DiscoverColors.Ink,
                    outlined = true,
                )
                PillButton(text = "Disabled", onClick = {}, enabled = false)
            }
            EmptyStateCard(
                title = "No favorites yet",
                message = "Tap the heart on a recipe you like so you can open it again quickly.",
                actionLabel = "Explore recipes",
                onAction = {},
            )
        }
    }
}
