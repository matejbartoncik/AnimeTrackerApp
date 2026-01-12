package bartoncik.animetrackerapp.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "anime")
data class AnimeEntity(
    @PrimaryKey val id: Int,
    val titleEnglish: String,
    val titleJapanese: String,
    val imageUrl: String,
    val totalEpisodes: Int
)

@Entity(
    tableName = "episodes",
    foreignKeys = [ForeignKey(
        entity = AnimeEntity::class,
        parentColumns = ["id"],
        childColumns = ["animeId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class EpisodeEntity(
    @PrimaryKey(autoGenerate = true) val localId: Int = 0,
    val animeId: Int,
    val episodeNumber: Int,
    val title: String,
    val isFiller: Boolean,
    val isRecap: Boolean,
    val isWatched: Boolean = false
)