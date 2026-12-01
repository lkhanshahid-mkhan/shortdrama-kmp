package com.shortdrama.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shortdrama.app.core.AppStore
import com.shortdrama.app.core.Episode
import com.shortdrama.app.core.Series
import com.shortdrama.app.design.Accent
import com.shortdrama.app.design.CoinGold
import com.shortdrama.app.design.TextMuted
import com.shortdrama.app.player.VideoPlayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PlayerScreen(store: AppStore, series: Series, startEpisode: Int, back: () -> Unit, openPaywall: () -> Unit, openWallet: () -> Unit) {
    val episodes = data.episodesOf(series.id)
    val initial = (startEpisode - 1).coerceIn(0, episodes.lastIndex)
    val pager = rememberPagerState(initialPage = initial, pageCount = { episodes.size })
    LaunchedEffect(pager.currentPage) {
        store.recordWatch(series.id, episodes[pager.currentPage].number)
    }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        VerticalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            EpisodePage(store, series, episodes[page], pager.currentPage == page, openPaywall, openWallet)
        }
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Color.White, fontSize = 32.sp, modifier = Modifier.clickable { back() })
            Column(Modifier.padding(start = 8.dp)) {
                Text(series.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Episode ${episodes[pager.currentPage].number} of ${episodes.size}", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            }
            Spacer(Modifier.weight(1f))
            Text(if (store.follows.contains(series.id)) "♥" else "♡", color = Accent, fontSize = 24.sp,
                modifier = Modifier.clickable { store.toggleFollow(series.id) })
        }
    }
}

@Composable
private fun EpisodePage(store: AppStore, series: Series, ep: Episode, isCurrent: Boolean,
                          openPaywall: () -> Unit, openWallet: () -> Unit) {
    var playing by remember(ep.id) { mutableStateOf(true) }
    var speedLabel by remember { mutableStateOf("1x") }
    var msg by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val unlocked = store.isUnlocked(ep)
    Box(Modifier.fillMaxSize()) {
        if (unlocked) {
            VideoPlayer(url = ep.videoUrl, playing = isCurrent && playing, modifier = Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().clickable { playing = !playing }) {
                if (!playing) Text("▶", color = Color.White, fontSize = 56.sp, modifier = Modifier.align(Alignment.Center))
            }
            Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("CC ${store.subtitleLanguage}", store.defaultQuality, speedLabel).forEach { label ->
                        Text(label, color = Color.White, fontSize = 12.sp,
                            modifier = Modifier.background(Color.Black.copy(alpha = 0.55f)).clickable {
                                if (label == speedLabel) speedLabel = when (speedLabel) {
                                    "1x" -> "1.5x"; "1.5x" -> "2x"; else -> "1x"
                                }
                            }.padding(horizontal = 9.dp, vertical = 5.dp))
                    }
                    Text(if (store.downloads.contains(ep.id)) "Downloaded ✓" else "Download", color = Color.White, fontSize = 12.sp,
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.55f))
                            .clickable { store.toggleDownload(ep.id) }.padding(horizontal = 9.dp, vertical = 5.dp))
                }
                Spacer(Modifier.height(30.dp))
            }
        } else {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(series.colorA), Color(series.colorB)))),
                contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(22.dp)) {
                    Text("🔒", fontSize = 40.sp)
                    Text("Episode ${ep.number} is locked", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Your balance: ${store.balance.total} coins", color = CoinGold, fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 8.dp))
                    PrimaryButton("Unlock for ${ep.coinPrice} coins") {
                        msg = if (store.unlockWithCoins(ep)) "Unlocked. Enjoy!" else "Not enough coins. Get more below."
                        if (msg.startsWith("Not")) openWallet()
                    }
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton("Watch Ad to Unlock (free)") {
                        scope.launch {
                            msg = "Playing ad..."
                            delay(2000)
                            store.unlocked.add(ep.id)
                            msg = "Unlocked by ad"
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton("Join VIP - Unlock Everything") { openPaywall() }
                    if (msg.isNotEmpty()) Text(msg, color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
                    Text("Subtitles: ${store.subtitleLanguage} · Quality: ${store.defaultQuality}", color = TextMuted, fontSize = 12.sp,
                        modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}
