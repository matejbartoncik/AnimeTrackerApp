package bartoncik.animetrackerapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bartoncik.animetrackerapp.data.AnimeRepository
import bartoncik.animetrackerapp.model.AnimeEntity
import bartoncik.animetrackerapp.model.EpisodeEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(private val repository: AnimeRepository) : ViewModel() {

    val libraryList: StateFlow<List<AnimeEntity>> = repository.libraryAnime
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getEpisodes(animeId: Int): Flow<List<EpisodeEntity>> {
        return repository.getEpisodes(animeId)
    }

    fun toggleEpisode(episodeId: Int, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleEpisodeWatched(episodeId, !currentStatus)
        }
    }

    fun markWholeSeasonWatched(animeId: Int) {
        viewModelScope.launch {
            repository.markSeasonWatched(animeId)
        }
    }

    fun deleteAnime(animeId: Int) {
        viewModelScope.launch {
            repository.deleteAnime(animeId)
        }
    }
}