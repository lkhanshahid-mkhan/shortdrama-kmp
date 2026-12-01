package com.shortdrama.app.design

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shortdrama.app.core.Series

val Bg = Color(0xFF0E0E12)
val Surface = Color(0xFF1A1A21)
val Accent = Color(0xFFE8435F)
val CoinGold = Color(0xFFF5C542)
val TextMuted = Color(0xFF9A9AA5)

@Composable
fun ShortDramaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg, surface = Surface, primary = Accent,
            onBackground = Color.White, onSurface = Color.White,
        ),
        content = content,
    )
}

fun formatViews(v: Long): String = when {
    v >= 1_000_000 -> "${(v / 100_000) / 10.0}M"
    v >= 1_000 -> "${v / 1_000}K"
    else -> v.toString()
}

@Composable
fun PosterCard(series: Series, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier = modifier.clickable { onClick() }) {
        Box(
            modifier = Modifier.fillMaxWidth().aspectRatio(0.68f).clip(RoundedCornerShape(10.dp))
                .background(Brush.verticalGradient(listOf(Color(series.colorA), Color(series.colorB)))),
        ) {
            Text(
                series.title.take(1),
                color = Color.White.copy(alpha = 0.35f),
                fontSize = 54.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center),
            )
            if (series.isExclusive || series.isVipOnly) {
                Text(
                    if (series.isVipOnly) "VIP" else "HOT",
                    color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                        .background(CoinGold, RoundedCornerShape(4.dp)).padding(horizontal = 5.dp, vertical = 2.dp),
                )
            }
            Text(
                "▶ ${formatViews(series.viewCount)}",
                color = Color.White, fontSize = 11.sp,
                modifier = Modifier.align(Alignment.BottomStart).padding(6.dp),
            )
        }
        Spacer(Modifier.height(5.dp))
        Text(series.title, color = Color.White, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(series.genres.joinToString(" · "), color = TextMuted, fontSize = 11.sp, maxLines = 1)
    }
}

@Composable
fun CoinBadge(total: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.background(Surface, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text("●", color = CoinGold, fontSize = 13.sp)
        Spacer(Modifier.width(5.dp))
        Text(total.toString(), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp))
}
