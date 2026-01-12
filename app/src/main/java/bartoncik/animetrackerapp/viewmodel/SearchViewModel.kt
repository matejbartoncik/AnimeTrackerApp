package bartoncik.animetrackerapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bartoncik.animetrackerapp.data.AnimeRepository
import bartoncik.animetrackerapp.model.JikanAnimeDto
import kotlinx.coroutines.launch

class SearchViewModel(private val repository: AnimeRepository) : ViewModel() {

    var searchQuery by mutableStateOf("")
        private set

    var searchResults by mutableStateOf<List<JikanAnimeDto>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isLoadingMore by mutableStateOf(false)
        private set

    var addingAnimeId by mutableStateOf<Int?>(null)
        private set

    var onAnimeAdded: ((String) -> Unit)? = null

    private var currentPage by mutableStateOf(1)
    private var hasNextPage by mutableStateOf(false)
    private var isSearchInProgress = false

    fun onQueryChange(newQuery: String) {
        searchQuery = newQuery
    }

    fun search() {
        if (searchQuery.isBlank()) return

        viewModelScope.launch {
            isLoading = true
            currentPage = 1
            searchResults = emptyList()

            val response = repository.searchAnime(searchQuery, page = 1)

            if (response != null) {
                searchResults = response.data
                hasNextPage = response.pagination.hasNextPage
                currentPage = response.pagination.currentPage
            }

            isLoading = false
        }
    }

    fun loadNextPage() {
        if (!hasNextPage || isLoadingMore || isSearchInProgress || searchQuery.isBlank()) return

        viewModelScope.launch {
            isSearchInProgress = true
            isLoadingMore = true

            val nextPage = currentPage + 1
            val response = repository.searchAnime(searchQuery, page = nextPage)

            if (response != null) {
                searchResults = searchResults + response.data
                hasNextPage = response.pagination.hasNextPage
                currentPage = response.pagination.currentPage
            }

            isLoadingMore = false
            isSearchInProgress = false
        }
    }

    fun addAnime(anime: JikanAnimeDto) {
        viewModelScope.launch {
            addingAnimeId = anime.malId
            repository.addAnimeToLibrary(anime)
            addingAnimeId = null
            onAnimeAdded?.invoke(anime.title)
        }
    }
}