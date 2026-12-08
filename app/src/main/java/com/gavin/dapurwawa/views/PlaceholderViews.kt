package com.gavin.dapurwawa.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gavin.dapurwawa.ui.theme.BackgroundLavender
import com.gavin.dapurwawa.ui.theme.CardWhite
import com.gavin.dapurwawa.ui.theme.SurfaceLavenderLight
import com.gavin.dapurwawa.ui.theme.TextPrimary
import com.gavin.dapurwawa.ui.theme.TextSecondary

@Composable
fun DiscoverPlaceholderView(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        icon = Icons.Rounded.Search,
        title = "Discover Resep",
        subtitle = "Jelajahi resep hemat dan praktis khusus anak kos akan segera hadir di sini.",
        modifier = modifier
    )
}

@Composable
fun AccountPlaceholderView(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        icon = Icons.Outlined.Person,
        title = "Akun Wawa",
        subtitle = "Atur preferensi alat masak kos dan profil kamu di sini nanti.",
        modifier = modifier
    )
}

@Composable
private fun PlaceholderScreen(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLavender)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = CardWhite,
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceLavenderLight
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
