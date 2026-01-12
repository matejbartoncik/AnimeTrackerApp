package bartoncik.animetrackerapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import bartoncik.animetrackerapp.model.AnimeEntity
import bartoncik.animetrackerapp.model.EpisodeEntity

import kotlinx.coroutines.flow.Flow

@Dao
interface AnimeDao {

    @Query("SELECT * FROM anime ORDER BY titleEnglish ASC")
    fun getTrackedAnime(): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM episodes WHERE animeId = :animeId ORDER BY episodeNumber ASC")
    fun getEpisodesForAnime(animeId: Int): Flow<List<EpisodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnime(anime: AnimeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisodes(episodes: List<EpisodeEntity>)

    @Query("UPDATE episodes SET isWatched = :isWatched WHERE localId = :episodeId")
    suspend fun updateEpisodeStatus(episodeId: Int, isWatched: Boolean)

    @Query("UPDATE episodes SET isWatched = 1 WHERE animeId = :animeId")
    suspend fun markSeasonWatched(animeId: Int)

    @Query("DELETE FROM anime WHERE id = :animeId")
    suspend fun deleteAnime(animeId: Int)

}