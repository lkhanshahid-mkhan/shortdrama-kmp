package com.shortdrama.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shortdrama.app.core.Series
import com.shortdrama.app.player.VideoPlayer

@Composable
fun ForYouScreen(openSeries: (Series) -> Unit) {
    val series = data.allSeries()
    val pager = rememberPagerState(pageCount = { series.size })
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        VerticalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            val s = series[page]
            val firstEp = data.episodesOf(s.id).first()
            Box(Modifier.fillMaxSize()) {
                VideoPlayer(url = firstEp.videoUrl, playing = pager.currentPage == page, modifier = Modifier.fillMaxSize())
                Column(Modifier.align(Alignment.BottomStart).padding(14.dp).clickable { openSeries(s) }) {
                    Text(s.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("${s.genres.joinToString(" · ")}  ·  Tap to watch series", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                    Text("Episode 1 (Free)", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                }
            }
        }
    }
}
