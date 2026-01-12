package bartoncik.animetrackerapp.model

import com.google.gson.annotations.SerializedName

data class JikanSearchResponse(
    val data: List<JikanAnimeDto>,
    val pagination: JikanPagination
)

data class JikanPagination(
    @SerializedName("last_visible_page") val lastVisiblePage: Int,
    @SerializedName("has_next_page") val hasNextPage: Boolean,
    @SerializedName("current_page") val currentPage: Int
)

data class JikanEpisodesResponse(
    val data: List<JikanEpisodeDto>,
    val pagination: JikanPagination
)

data class JikanAnimeDto(
    @SerializedName("mal_id") val malId: Int,
    val title: String,
    @SerializedName("title_japanese") val titleJapanese: String?,
    val images: JikanImagesDto,
    val episodes: Int?
)

data class JikanImagesDto(
    val jpg: JikanJpgDto
)

data class JikanJpgDto(
    @SerializedName("image_url") val imageUrl: String
)

data class JikanEpisodeDto(
    @SerializedName("mal_id") val malId: Int,
    val title: String?,
    val filler: Boolean,
    val recap: Boolean
)