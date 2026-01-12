package bartoncik.animetrackerapp.data

import android.util.Log
import bartoncik.animetrackerapp.model.AnimeEntity
import bartoncik.animetrackerapp.model.EpisodeEntity
import bartoncik.animetrackerapp.model.JikanAnimeDto
import bartoncik.animetrackerapp.model.JikanSearchResponse
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow

class AnimeRepository(
    private val api: JikanApi,
    private val dao: AnimeDao
) {

    val libraryAnime: Flow<List<AnimeEntity>> = dao.getTrackedAnime()

    fun getEpisodes(animeId: Int): Flow<List<EpisodeEntity>> {
        return dao.getEpisodesForAnime(animeId)
    }

    suspend fun searchAnime(
        query: String,
        page: Int = 1,
    ): JikanSearchResponse? {
        return try {
            api.searchAnime(query, page = page)
        } catch (e: Exception) {
            Log.e("AnimeRepository", "Chyba vyhledávání: ${e.message}")
            null
        }
    }

    suspend fun addAnimeToLibrary(animeDto: JikanAnimeDto) {
        try {
            val animeEntity = AnimeEntity(
                id = animeDto.malId,
                titleEnglish = animeDto.title,
                titleJapanese = animeDto.titleJapanese ?: "",
                imageUrl = animeDto.images.jpg.imageUrl,
                totalEpisodes = animeDto.episodes ?: 0
            )
            dao.insertAnime(animeEntity)

            val allEpisodes = mutableListOf<bartoncik.animetrackerapp.model.JikanEpisodeDto>()
            var currentPage = 1
            var hasNextPage = true

            while (hasNextPage) {
                var retryCount = 0
                var success = false
                var episodesResponse: bartoncik.animetrackerapp.model.JikanEpisodesResponse? = null

                while (!success && retryCount < 3) {
                    try {
                        episodesResponse = api.getAnimeEpisodes(animeDto.malId, page = currentPage)
                        success = true
                    } catch (e: retrofit2.HttpException) {
                        if (e.code() == 429) {
                            retryCount++
                            val waitTime = retryCount * 2000L
                            delay(waitTime)
                        } else {
                            throw e
                        }
                    }
                }

                if (!success || episodesResponse == null) {
                    break
                }

                allEpisodes.addAll(episodesResponse.data)
                hasNextPage = episodesResponse.pagination.hasNextPage
                currentPage++

                if (hasNextPage) {
                    delay(1000)
                }
            }

            val episodeEntities = allEpisodes.map { epDto ->
                EpisodeEntity(
                    animeId = animeDto.malId,
                    episodeNumber = epDto.malId,
                    title = epDto.title ?: "Episode ${epDto.malId}",
                    isFiller = epDto.filler,
                    isRecap = epDto.recap,
                    isWatched = false
                )
            }

            dao.insertEpisodes(episodeEntities)

        } catch (e: Exception) {
            Log.e("AnimeRepository", "Chyba při přidávání anime: ${e.message}", e)
        }
    }

    suspend fun toggleEpisodeWatched(episodeId: Int, isWatched: Boolean) {
        dao.updateEpisodeStatus(episodeId, isWatched)
    }

    suspend fun markSeasonWatched(animeId: Int) {
        dao.markSeasonWatched(animeId)
    }

    suspend fun deleteAnime(animeId: Int) {
        try {
            dao.deleteAnime(animeId)
        } catch (e: Exception) {
            Log.e("AnimeRepository", "Chyba při mazání anime: ${e.message}")
        }
    }
}