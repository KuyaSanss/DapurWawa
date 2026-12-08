package com.gavin.dapurwawa.views

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SoupKitchen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gavin.dapurwawa.ui.theme.CardWhite
import com.gavin.dapurwawa.ui.theme.ErrorCoral
import com.gavin.dapurwawa.ui.theme.PrimaryAccent
import com.gavin.dapurwawa.ui.theme.SurfaceLavenderLight
import com.gavin.dapurwawa.ui.theme.TextPrimary

@Composable
fun ToolPillChip(
    tool: String,
    modifier: Modifier = Modifier,
    containerColor: Color = CardWhite,
    showIcon: Boolean = true,
    compact: Boolean = false
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 11.dp,
                vertical = if (compact) 4.dp else 6.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (showIcon) {
                Icon(
                    imageVector = Icons.Outlined.SoupKitchen,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = tool,
                color = TextPrimary,
                fontSize = if (compact) 10.sp else 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun HeroRecipeSkeleton(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "hero_shimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            SurfaceLavenderLight,
            Color(0xFFE5E9FF),
            SurfaceLavenderLight
        ),
        start = Offset(progress - 300f, progress - 300f),
        end = Offset(progress, progress)
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(388.dp),
        shape = RoundedCornerShape(24.dp),
        color = SurfaceLavenderLight
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(shimmerBrush)
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonPill(width = 68.dp, height = 24.dp)
                    SkeletonPill(width = 62.dp, height = 24.dp)
                }
                Box(
                    modifier = Modifier
                        .width(210.dp)
                        .height(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CardWhite.copy(alpha = 0.55f))
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonPill(width = 86.dp, height = 28.dp)
                    SkeletonPill(width = 112.dp, height = 28.dp)
                }
                Box(
                    modifier = Modifier
                        .width(210.dp)
                        .height(46.dp)
                        .clip(CircleShape)
                        .background(PrimaryAccent.copy(alpha = 0.45f))
                )
            }
        }
    }
}

@Composable
private fun SkeletonPill(width: androidx.compose.ui.unit.Dp, height: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(CircleShape)
            .background(CardWhite.copy(alpha = 0.5f))
    )
}

@Composable
fun ErrorBanner(message: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = CardWhite
    ) {
        Text(
            text = message,
            color = ErrorCoral,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}
