package com.shortdrama.app.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Single in-app store for this build. Coins/VIP/unlocks are simulated locally;
 *  in production these move to the server ledger behind the same function signatures. */
class AppStore {
    var balance by mutableStateOf(CoinBalance(purchased = 0, bonus = 80))
        private set
    var isVip by mutableStateOf(false)
        private set
    val unlocked = mutableStateListOf<String>()
    val follows = mutableStateListOf<String>()
    val history = mutableStateListOf<String>()
    val downloads = mutableStateListOf<String>()
    val claimedTasks = mutableStateListOf<String>()
    val checkedInDays = mutableStateListOf<Int>()
    var adsWatchedToday by mutableStateOf(0)
        private set
    val progress = mutableStateMapOf<String, Int>() // seriesId -> last episode number
    var subtitleLanguage by mutableStateOf("English")
    var defaultQuality by mutableStateOf("Auto")
    var autoplayNext by mutableStateOf(true)

    fun isUnlocked(ep: Episode): Boolean =
        ep.isFree || isVip || unlocked.contains(ep.id)

    /** Returns true if the episode is (now) unlocked. Bonus coins are always spent first. */
    fun unlockWithCoins(ep: Episode): Boolean {
        if (isUnlocked(ep)) return true
        if (balance.total < ep.coinPrice) return false
        val fromBonus = minOf(balance.bonus, ep.coinPrice)
        val fromPurchased = ep.coinPrice - fromBonus
        balance = CoinBalance(balance.purchased - fromPurchased, balance.bonus - fromBonus)
        unlocked.add(ep.id)
        return true
    }

    fun grantBonus(coins: Int) { balance = balance.copy(bonus = balance.bonus + coins) }
    fun grantPurchased(coins: Int) { balance = balance.copy(purchased = balance.purchased + coins) }
    fun activateVip() { isVip = true }

    fun watchAdReward(coins: Int): Boolean {
        if (adsWatchedToday >= 6) return false
        adsWatchedToday++
        grantBonus(coins)
        return true
    }

    fun toggleFollow(seriesId: String) {
        if (follows.contains(seriesId)) follows.remove(seriesId) else follows.add(seriesId)
    }

    fun recordWatch(seriesId: String, episodeNumber: Int) {
        progress[seriesId] = episodeNumber
        history.remove(seriesId)
        history.add(0, seriesId)
    }

    fun toggleDownload(episodeId: String) {
        if (downloads.contains(episodeId)) downloads.remove(episodeId) else downloads.add(episodeId)
    }

    fun claimCheckIn(dayIndex: Int, coins: Int): Boolean {
        if (checkedInDays.contains(dayIndex)) return false
        checkedInDays.add(dayIndex)
        grantBonus(coins)
        return true
    }

    fun claimTask(task: RewardTask): Boolean {
        if (claimedTasks.contains(task.id)) return false
        claimedTasks.add(task.id)
        grantBonus(task.coinReward)
        return true
    }
}
