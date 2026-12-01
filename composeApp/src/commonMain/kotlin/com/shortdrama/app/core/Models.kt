package com.shortdrama.app.core

enum class AudioType { DUBBED, SUBTITLED }
enum class ShelfType { TRENDING, NEW, RANKING, CONTINUE_WATCHING, RECOMMENDED, VIP }
enum class CoinKind { PURCHASED, BONUS }
enum class TxType { PURCHASE, BONUS, UNLOCK_SPEND, AD_REWARD, CHECKIN, REFUND }

data class CoinBalance(val purchased: Int = 0, val bonus: Int = 0) {
    val total: Int get() = purchased + bonus
}

data class Series(
    val id: String,
    val title: String,
    val synopsis: String,
    val genres: List<String>,
    val tags: List<String>,
    val rating: Double,
    val viewCount: Long,
    val freeEpisodeCount: Int = 3,
    val episodeCount: Int = 12,
    val audioType: AudioType = AudioType.DUBBED,
    val isExclusive: Boolean = false,
    val isVipOnly: Boolean = false,
    val releaseYear: Int = 2026,
    val colorA: Long,
    val colorB: Long,
)

data class Episode(
    val id: String,
    val seriesId: String,
    val number: Int,
    val durationSec: Int = 90,
    val videoUrl: String,
    val coinPrice: Int,
) {
    val isFree: Boolean get() = coinPrice == 0
}

data class WatchProgress(
    val seriesId: String,
    val episodeNumber: Int,
    val positionMs: Long = 0L,
)

data class RewardTask(
    val id: String,
    val title: String,
    val coinReward: Int,
    val oneTime: Boolean = true,
)

data class CoinPack(val id: String, val coins: Int, val bonusCoins: Int, val priceText: String)
data class VipPlan(val id: String, val title: String, val priceText: String, val periodDays: Int, val benefits: List<String>)

data class Shelf(val title: String, val type: ShelfType, val series: List<Series>)

/**
 * Content source contract. Today the app ships with [com.shortdrama.app.data.SampleContentDataSource].
 * Later, a remote implementation will return the exact same models from Laiba's own APIs
 * (including AI-generated content) and no UI code will change.
 */
interface ContentDataSource {
    fun allSeries(): List<Series>
    fun seriesById(id: String): Series?
    fun episodesOf(seriesId: String): List<Episode>
    fun shelves(): List<Shelf>
    fun search(query: String): List<Series>
}
