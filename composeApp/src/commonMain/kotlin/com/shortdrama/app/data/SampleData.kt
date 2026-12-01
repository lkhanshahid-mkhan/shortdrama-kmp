package com.shortdrama.app.data

import com.shortdrama.app.core.AudioType
import com.shortdrama.app.core.ContentDataSource
import com.shortdrama.app.core.Episode
import com.shortdrama.app.core.Series
import com.shortdrama.app.core.Shelf
import com.shortdrama.app.core.ShelfType

/**
 * Built-in SAMPLE catalog used until Laiba connects her own APIs / AI content pipeline.
 * Videos are public sample streams only (Google sample bucket + Mux test HLS).
 * Posters are drawn in Compose from the series colours - no third-party artwork is used.
 */
object SampleContentDataSource : ContentDataSource {

    private val sampleVideos = listOf(
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
        "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
    )

    private val catalog: List<Series> = listOf(
        Series("s1", "The CEO's Secret Bride", "A contract marriage with the city's most powerful CEO hides a ten-year-old secret that could destroy both families.",
            listOf("Romance", "CEO"), listOf("Hidden Identity", "Contract Marriage"), 4.8, 92_400_000, colorA = 0xFF8E2DE2, colorB = 0xFFFF416C, isExclusive = true),
        Series("s2", "Revenge of the Heiress", "Betrayed by her own sister, the true heiress returns under a new name to take back everything that was stolen from her.",
            listOf("Revenge", "Drama"), listOf("Strong Heroine", "Face Slap"), 4.7, 78_100_000, colorA = 0xFF232526, colorB = 0xFFB3122F),
        Series("s3", "My Werewolf Husband", "She married a stranger to save her family. On the first full moon, she learns who he really is.",
            listOf("Fantasy", "Werewolf"), listOf("Alpha", "Fated Mate"), 4.6, 64_700_000, colorA = 0xFF0F2027, colorB = 0xFF2C5364, audioType = AudioType.SUBTITLED),
        Series("s4", "Love After Divorce", "Five years after a painful divorce, fate seats them across the same boardroom table - this time, she owns the company.",
            listOf("Romance", "Second Chance"), listOf("Divorce", "Boss Lady"), 4.7, 51_300_000, colorA = 0xFFFF5F6D, colorB = 0xFFFFC371),
        Series("s5", "The Mafia King's Captive", "A debt she never owed puts her in the mansion of the man the whole city fears - and he refuses to let her leave.",
            listOf("Thriller", "Mafia"), listOf("Dangerous Love", "Suspense"), 4.5, 43_900_000, colorA = 0xFF141E30, colorB = 0xFF8E0E00, isVipOnly = true),
        Series("s6", "A Mother's Second Life", "Given a second chance at the day everything went wrong, a mother rewrites her family's destiny one choice at a time.",
            listOf("Family", "Time Travel"), listOf("Rebirth", "Family"), 4.9, 38_200_000, colorA = 0xFF11998E, colorB = 0xFF38EF7D, audioType = AudioType.SUBTITLED),
    )

    private val episodesCache = mutableMapOf<String, List<Episode>>()

    override fun allSeries(): List<Series> = catalog
    override fun seriesById(id: String): Series? = catalog.firstOrNull { it.id == id }

    override fun episodesOf(seriesId: String): List<Episode> {
        return episodesCache.getOrPut(seriesId) {
            val s = seriesById(seriesId) ?: return emptyList()
            val start = seriesId.removePrefix("s").toIntOrNull() ?: 1
            (1..s.episodeCount).map { n ->
                Episode(
                    id = "$seriesId-e$n",
                    seriesId = seriesId,
                    number = n,
                    durationSec = 60 + (n * 7) % 60,
                    videoUrl = sampleVideos[(start + n - 1) % sampleVideos.size],
                    coinPrice = if (n <= s.freeEpisodeCount) 0 else 40 + (n % 3) * 10,
                )
            }
        }
    }

    override fun shelves(): List<Shelf> = listOf(
        Shelf("Trending Now", ShelfType.TRENDING, catalog.sortedByDescending { it.viewCount }),
        Shelf("New Releases", ShelfType.NEW, catalog.reversed()),
        Shelf("Top Rated", ShelfType.RANKING, catalog.sortedByDescending { it.rating }),
        Shelf("VIP Only", ShelfType.VIP, catalog.filter { it.isVipOnly || it.isExclusive }),
    )

    override fun search(query: String): List<Series> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return catalog
        return catalog.filter {
            it.title.lowercase().contains(q) ||
            it.genres.any { g -> g.lowercase().contains(q) } ||
            it.tags.any { t -> t.lowercase().contains(q) }
        }
    }
}
