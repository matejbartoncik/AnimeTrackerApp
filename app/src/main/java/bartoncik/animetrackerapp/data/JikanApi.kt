package bartoncik.animetrackerapp.data

import bartoncik.animetrackerapp.model.JikanEpisodesResponse
import bartoncik.animetrackerapp.model.JikanSearchResponse

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface JikanApi {

    @GET("anime")
    suspend fun searchAnime(
        @Query("q") query: String,
        @Query("sfw") sfw: Boolean = true,
        @Query("page") page: Int,
        @Query("type") type: String = "tv",
    ): JikanSearchResponse

    @GET("anime/{id}/episodes")
    suspend fun getAnimeEpisodes(
        @Path("id") id: Int,
        @Query("page") page: Int = 1
    ): JikanEpisodesResponse
}