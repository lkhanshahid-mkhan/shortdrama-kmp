package com.shortdrama.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shortdrama.app.core.AppStore
import com.shortdrama.app.core.Series
import com.shortdrama.app.data.SampleContentDataSource
import com.shortdrama.app.design.Accent
import com.shortdrama.app.design.Bg
import com.shortdrama.app.design.ShortDramaTheme
import com.shortdrama.app.design.Surface
import com.shortdrama.app.design.TextMuted
import com.shortdrama.app.ui.DetailScreen
import com.shortdrama.app.ui.DownloadsScreen
import com.shortdrama.app.ui.ForYouScreen
import com.shortdrama.app.ui.HomeScreen
import com.shortdrama.app.ui.MyListScreen
import com.shortdrama.app.ui.PaywallScreen
import com.shortdrama.app.ui.PlayerScreen
import com.shortdrama.app.ui.ProfileScreen
import com.shortdrama.app.ui.RewardsScreen
import com.shortdrama.app.ui.SettingsScreen
import com.shortdrama.app.ui.WalletScreen

sealed interface Route {
    data object Tabs : Route
    data class Detail(val seriesId: String) : Route
    data class Player(val seriesId: String, val episode: Int) : Route
    data object Wallet : Route
    data object Paywall : Route
    data object Downloads : Route
    data object Settings : Route
}

@Composable
fun App() {
    ShortDramaTheme {
        val store = remember { AppStore() }
        val stack = remember { mutableStateListOf<Route>(Route.Tabs) }
        var tab by remember { mutableStateOf("Home") }
        val route = stack.last()
        fun push(r: Route) { stack.add(r) }
        fun back() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
        fun openSeries(s: Series) { push(Route.Detail(s.id)) }

        Box(Modifier.fillMaxSize().background(Bg)) {
            when (route) {
                is Route.Detail -> {
                    val s = SampleContentDataSource.seriesById(route.seriesId)
                    if (s != null) DetailScreen(store, s, back = { back() },
                        play = { ep -> push(Route.Player(s.id, ep)) })
                }
                is Route.Player -> {
                    val s = SampleContentDataSource.seriesById(route.seriesId)
                    if (s != null) PlayerScreen(store, s, route.episode, back = { back() },
                        openPaywall = { push(Route.Paywall) }, openWallet = { push(Route.Wallet) })
                }
                Route.Wallet -> WalletScreen(store, back = { back() })
                Route.Paywall -> PaywallScreen(store, back = { back() })
                Route.Downloads -> DownloadsScreen(store, back = { back() })
                Route.Settings -> SettingsScreen(store, back = { back() })
                Route.Tabs -> {
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f)) {
                            when (tab) {
                                "Home" -> HomeScreen(store, openSeries = { openSeries(it) }, openWallet = { push(Route.Wallet) })
                                "For You" -> ForYouScreen(openSeries = { openSeries(it) })
                                "Rewards" -> RewardsScreen(store, openWallet = { push(Route.Wallet) })
                                "My List" -> MyListScreen(store, openSeries = { openSeries(it) })
                                else -> ProfileScreen(store,
                                    openWallet = { push(Route.Wallet) },
                                    openPaywall = { push(Route.Paywall) },
                                    openDownloads = { push(Route.Downloads) },
                                    openSettings = { push(Route.Settings) })
                            }
                        }
                        Row(Modifier.fillMaxWidth().background(Surface).padding(vertical = 9.dp)) {
                            listOf("Home" to "⌂", "For You" to "▶", "Rewards" to "●", "My List" to "♥", "Profile" to "◉")
                                .forEach { (name, icon) ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f).clickable { tab = name },
                                    ) {
                                        Text(icon, fontSize = 19.sp, color = if (tab == name) Accent else TextMuted)
                                        Text(name, fontSize = 11.sp,
                                            color = if (tab == name) Accent else TextMuted,
                                            fontWeight = if (tab == name) FontWeight.Bold else FontWeight.Normal)
                                    }
                                }
                        }
                    }
                }
            }
        }
    }
}
