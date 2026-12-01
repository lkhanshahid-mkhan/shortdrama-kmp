package com.shortdrama.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shortdrama.app.core.AppStore
import com.shortdrama.app.core.CoinPack
import com.shortdrama.app.core.RewardTask
import com.shortdrama.app.core.Series
import com.shortdrama.app.core.VipPlan
import com.shortdrama.app.data.SampleContentDataSource
import com.shortdrama.app.design.Accent
import com.shortdrama.app.design.CoinBadge
import com.shortdrama.app.design.CoinGold
import com.shortdrama.app.design.PosterCard
import com.shortdrama.app.design.SectionTitle
import com.shortdrama.app.design.Surface
import com.shortdrama.app.design.TextMuted

val data = SampleContentDataSource

@Composable
fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text, fontSize = 13.sp,
        color = if (selected) Color.White else TextMuted,
        modifier = Modifier
            .background(if (selected) Accent else Surface, RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 13.dp, vertical = 7.dp),
    )
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Accent),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.fillMaxWidth().height(48.dp),
    ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1) }
}

/* ------------------------------- HOME ------------------------------- */
@Composable
fun HomeScreen(store: AppStore, openSeries: (Series) -> Unit, openWallet: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("Popular") }
    val tabs = listOf("Popular", "New", "Rankings", "Categories", "VIP", "Anime")
    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("ShortDrama", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.weight(1f))
            Box(Modifier.clickable { openWallet() }) { CoinBadge(store.balance.total) }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            placeholder = { Text("Search dramas, genres...", color = TextMuted, fontSize = 14.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            tabs.forEach { t -> Chip(t, tab == t) { tab = t } }
        }
        if (query.isNotBlank()) {
            SectionTitle("Results")
            LazyVerticalGrid(GridCells.Fixed(3), horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
                items(data.search(query)) { s -> PosterCard(s) { openSeries(s) } }
            }
            return
        }
        val shelves = when (tab) {
            "New" -> data.shelves().sortedBy { it.title }
            "Rankings" -> data.shelves().filter { it.type.name == "RANKING" || it.type.name == "TRENDING" }
            "VIP" -> data.shelves().filter { it.type.name == "VIP" }
            "Categories" -> data.shelves()
            "Anime" -> data.shelves().take(1)
            else -> data.shelves()
        }
        LazyColumn(Modifier.fillMaxSize()) {
            if (store.history.isNotEmpty() && tab == "Popular") {
                item {
                    SectionTitle("Continue Watching")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        items(store.history.mapNotNull { data.seriesById(it) }) { s ->
                            PosterCard(s, Modifier.width(105.dp)) { openSeries(s) }
                        }
                    }
                }
            }
            items(shelves) { shelf ->
                SectionTitle(shelf.title)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    items(shelf.series) { s -> PosterCard(s, Modifier.width(105.dp)) { openSeries(s) } }
                }
                Spacer(Modifier.height(8.dp))
            }
            item {
                SectionTitle("All Dramas")
                val all = data.allSeries()
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    all.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            row.forEach { s -> PosterCard(s, Modifier.weight(1f)) { openSeries(s) } }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

/* ------------------------------- SERIES DETAIL ------------------------------- */
@Composable
fun DetailScreen(store: AppStore, series: Series, back: () -> Unit, play: (Int) -> Unit) {
    val episodes = data.episodesOf(series.id)
    val following = store.follows.contains(series.id)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(
            Modifier.fillMaxWidth().height(230.dp)
                .background(Brush.verticalGradient(listOf(Color(series.colorA), Color(series.colorB)))),
        ) {
            Text("‹", color = Color.White, fontSize = 34.sp,
                modifier = Modifier.padding(12.dp).clickable { back() })
            Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                Text(series.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("★ ${series.rating}  ·  ${series.episodeCount} episodes  ·  ${series.audioType.name.lowercase()}",
                    color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
            }
        }
        Column(Modifier.padding(14.dp)) {
            Text(series.synopsis, color = Color(0xFFD8D8DE), fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            Text(series.tags.joinToString("  ") { "#$it" }, color = Accent, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { play(store.progress[series.id] ?: 1) },
                    colors = ButtonDefaults.buttonColors(containerColor = Accent),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) { Text("▶  Watch Now", fontWeight = FontWeight.Bold, maxLines = 1) }
                Button(
                    onClick = { store.toggleFollow(series.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = Surface),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) { Text(if (following) "♥ Following" else "♡ Follow", maxLines = 1) }
            }
            SectionTitle("Episodes")
            episodes.chunked(5).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                    row.forEach { ep ->
                        val unlocked = store.isUnlocked(ep)
                        Box(
                            Modifier.weight(1f).height(52.dp).clip(RoundedCornerShape(9.dp))
                                .background(if (unlocked) Surface else Color(0xFF26262E))
                                .clickable { play(ep.number) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(ep.number.toString(), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                if (!unlocked) Text("🔒 ${ep.coinPrice}", color = CoinGold, fontSize = 10.sp)
                            }
                        }
                    }
                    repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/* ------------------------------- REWARDS ------------------------------- */
@Composable
fun RewardsScreen(store: AppStore, openWallet: () -> Unit) {
    val checkInCoins = listOf(10, 15, 20, 25, 30, 40, 50)
    val tasks = listOf(
        RewardTask("login", "Sign in to your account", 60),
        RewardTask("notify", "Turn on notifications", 60),
        RewardTask("follow_social", "Follow us on social media", 30),
        RewardTask("first_follow", "Follow your first drama", 20),
    )
    var msg by remember { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize().padding(14.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Rewards", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.weight(1f))
                Box(Modifier.clickable { openWallet() }) { CoinBadge(store.balance.total) }
            }
            Text("Earn free bonus coins every day. Bonus coins are spent before purchased coins.",
                color = TextMuted, fontSize = 13.sp, modifier = Modifier.padding(vertical = 8.dp))
            SectionTitle("Daily Check-In")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                checkInCoins.forEachIndexed { i, coins ->
                    val claimed = store.checkedInDays.contains(i)
                    val isNext = i == store.checkedInDays.size
                    Box(
                        Modifier.weight(1f).height(62.dp).clip(RoundedCornerShape(9.dp))
                            .background(if (claimed) Accent else Surface)
                            .clickable(enabled = isNext) {
                                if (store.claimCheckIn(i, coins)) msg = "+$coins bonus coins added"
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Day ${i + 1}", color = Color.White, fontSize = 10.sp)
                            Text(if (claimed) "✓" else "+$coins", color = CoinGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            PrimaryButton("Watch Ad  ·  +30 Coins  (${store.adsWatchedToday}/6 today)") {
                msg = if (store.watchAdReward(30)) "+30 bonus coins added (simulated ad)" else "Daily ad limit reached"
            }
            if (msg.isNotEmpty()) Text(msg, color = CoinGold, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
            SectionTitle("Tasks")
        }
        items(tasks) { task ->
            Row(
                Modifier.fillMaxWidth().padding(bottom = 8.dp).background(Surface, RoundedCornerShape(10.dp)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(task.title, color = Color.White, fontSize = 14.sp)
                    Text("+${task.coinReward} bonus coins", color = CoinGold, fontSize = 12.sp)
                }
                val done = store.claimedTasks.contains(task.id)
                Button(
                    onClick = { if (store.claimTask(task)) msg = "+${task.coinReward} bonus coins added" },
                    enabled = !done,
                    colors = ButtonDefaults.buttonColors(containerColor = Accent),
                ) { Text(if (done) "Done" else "Claim", maxLines = 1) }
            }
        }
    }
}

/* ------------------------------- MY LIST ------------------------------- */
@Composable
fun MyListScreen(store: AppStore, openSeries: (Series) -> Unit) {
    var tab by remember { mutableStateOf("Following") }
    Column(Modifier.fillMaxSize().padding(14.dp)) {
        Text("My List", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Following", "History", "Reminders").forEach { t -> Chip(t, tab == t) { tab = t } }
        }
        Spacer(Modifier.height(12.dp))
        val ids = when (tab) {
            "Following" -> store.follows
            "History" -> store.history
            else -> store.follows // reminders ride on follows in this build
        }
        if (ids.isEmpty()) {
            Text(
                if (tab == "History") "Nothing watched yet. Start a drama from Home."
                else "Nothing here yet. Follow a drama and it will appear here.",
                color = TextMuted, fontSize = 14.sp,
            )
        } else {
            LazyVerticalGrid(GridCells.Fixed(3), horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(ids.mapNotNull { data.seriesById(it) }) { s -> PosterCard(s) { openSeries(s) } }
            }
        }
    }
}

/* ------------------------------- PROFILE ------------------------------- */
@Composable
fun ProfileScreen(store: AppStore, openWallet: () -> Unit, openPaywall: () -> Unit,
                   openDownloads: () -> Unit, openSettings: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(58.dp).clip(CircleShape).background(Accent), contentAlignment = Alignment.Center) {
                Text("G", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Guest User", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(if (store.isVip) "VIP Member" else "Free account", color = if (store.isVip) CoinGold else TextMuted, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        if (!store.isVip) {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF3A2A00), Color(0xFF7A5A00))))
                .clickable { openPaywall() }.padding(14.dp)) {
                Column {
                    Text("Join VIP", color = CoinGold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Unlock all episodes, no ads, early access.", color = Color.White, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        listOf(
            "My Wallet  ·  ${store.balance.total} coins" to openWallet,
            "Coin Store" to openWallet,
            "Downloads  ·  ${store.downloads.size}" to openDownloads,
            "Settings" to openSettings,
            "Language  ·  ${store.subtitleLanguage}" to openSettings,
        ).forEach { (label, action) ->
            Row(
                Modifier.fillMaxWidth().padding(bottom = 8.dp).background(Surface, RoundedCornerShape(10.dp))
                    .clickable { action() }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(label, color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Text("›", color = TextMuted, fontSize = 18.sp)
            }
        }
        Text("Coins: ${store.balance.purchased} purchased + ${store.balance.bonus} bonus. Bonus coins are spent first.",
            color = TextMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
    }
}

/* ------------------------------- WALLET ------------------------------- */
@Composable
fun WalletScreen(store: AppStore, back: () -> Unit) {
    val packs = listOf(
        CoinPack("p1", 100, 10, "$0.99"), CoinPack("p2", 300, 45, "$2.99"),
        CoinPack("p3", 680, 120, "$5.99"), CoinPack("p4", 1280, 300, "$9.99"),
    )
    var msg by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
        Text("‹  Wallet", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { back() })
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().background(Surface, RoundedCornerShape(12.dp)).padding(16.dp)) {
            Column {
                Text("Balance", color = TextMuted, fontSize = 13.sp)
                Text("${store.balance.total} coins", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("${store.balance.purchased} purchased  ·  ${store.balance.bonus} bonus", color = TextMuted, fontSize = 12.sp)
            }
        }
        SectionTitle("Coin Packs (simulated purchase in this build)")
        packs.forEach { pack ->
            Row(
                Modifier.fillMaxWidth().padding(bottom = 8.dp).background(Surface, RoundedCornerShape(10.dp)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("${pack.coins} coins", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("+${pack.bonusCoins} bonus free", color = CoinGold, fontSize = 12.sp)
                }
                Button(onClick = {
                    store.grantPurchased(pack.coins); store.grantBonus(pack.bonusCoins)
                    msg = "Added ${pack.coins + pack.bonusCoins} coins (simulated)"
                }, colors = ButtonDefaults.buttonColors(containerColor = Accent)) {
                    Text(pack.priceText, maxLines = 1)
                }
            }
        }
        if (msg.isNotEmpty()) Text(msg, color = CoinGold, fontSize = 13.sp)
    }
}

/* ------------------------------- PAYWALL ------------------------------- */
@Composable
fun PaywallScreen(store: AppStore, back: () -> Unit) {
    val plans = listOf(
        VipPlan("weekly", "Weekly VIP", "$19.99 / week", 7, listOf("All episodes unlocked", "No ads", "1080p quality")),
        VipPlan("annual", "Annual VIP", "$149.99 / year", 365, listOf("All episodes unlocked", "No ads", "1080p quality", "Early access to new series")),
    )
    var selected by remember { mutableStateOf("annual") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
        Text("‹  VIP Membership", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { back() })
        Spacer(Modifier.height(14.dp))
        plans.forEach { plan ->
            val sel = selected == plan.id
            Column(
                Modifier.fillMaxWidth().padding(bottom = 10.dp)
                    .background(if (sel) Color(0xFF3A2A00) else Surface, RoundedCornerShape(12.dp))
                    .clickable { selected = plan.id }.padding(14.dp),
            ) {
                Text(plan.title, color = if (sel) CoinGold else Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(plan.priceText, color = Color.White, fontSize = 14.sp)
                plan.benefits.forEach { b -> Text("✓  $b", color = TextMuted, fontSize = 13.sp) }
            }
        }
        PrimaryButton(if (store.isVip) "VIP Active" else "Subscribe (simulated)") {
            if (!store.isVip) store.activateVip()
        }
        Text("Auto-renews until cancelled. In production this is billed by Google Play / App Store and verified on the server.",
            color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 10.dp))
        Text("Restore Purchases", color = Accent, fontSize = 13.sp,
            modifier = Modifier.padding(top = 10.dp).clickable { })
    }
}

/* ------------------------------- DOWNLOADS ------------------------------- */
@Composable
fun DownloadsScreen(store: AppStore, back: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(14.dp)) {
        Text("‹  Downloads", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { back() })
        Spacer(Modifier.height(12.dp))
        if (store.downloads.isEmpty()) {
            Text("No downloads yet. Open an unlocked episode in the player and tap Download.", color = TextMuted, fontSize = 14.sp)
        } else {
            store.downloads.toList().forEach { epId ->
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp).background(Surface, RoundedCornerShape(10.dp)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(epId.replace("-e", " · Episode "), color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text("Delete", color = Accent, fontSize = 13.sp, modifier = Modifier.clickable { store.toggleDownload(epId) })
                }
            }
        }
    }
}

/* ------------------------------- SETTINGS ------------------------------- */
@Composable
fun SettingsScreen(store: AppStore, back: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
        Text("‹  Settings", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { back() })
        Spacer(Modifier.height(14.dp))
        SectionTitle("Subtitle Language")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("English", "Urdu", "Spanish", "Arabic").forEach { lang ->
                Chip(lang, store.subtitleLanguage == lang) { store.subtitleLanguage = lang }
            }
        }
        SectionTitle("Default Quality")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Auto", "1080p", "720p", "540p").forEach { q ->
                Chip(q, store.defaultQuality == q) { store.defaultQuality = q }
            }
        }
        SectionTitle("Playback")
        Row(
            Modifier.fillMaxWidth().background(Surface, RoundedCornerShape(10.dp)).padding(14.dp)
                .clickable { store.autoplayNext = !store.autoplayNext },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Autoplay next episode", color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Text(if (store.autoplayNext) "ON" else "OFF", color = if (store.autoplayNext) Accent else TextMuted, fontWeight = FontWeight.Bold)
        }
    }
}
