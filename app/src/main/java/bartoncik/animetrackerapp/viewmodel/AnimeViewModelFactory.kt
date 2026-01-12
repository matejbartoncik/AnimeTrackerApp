package bartoncik.animetrackerapp.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import bartoncik.animetrackerapp.data.AnimeRepository
import bartoncik.animetrackerapp.data.AppDatabase
import bartoncik.animetrackerapp.data.JikanApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AnimeViewModelFactory(private val application: Application) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // 1. Vytvoření instance Databáze
        val database = AppDatabase.getDatabase(application)
        val dao = database.animeDao()

        // 2. Vytvoření instance API (Retrofit)
        val api = Retrofit.Builder()
            .baseUrl("https://api.jikan.moe/v4/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JikanApi::class.java)

        // 3. Vytvoření Repository
        val repository = AnimeRepository(api, dao)

        // 4. Vrácení správného ViewModelu podle toho, o který si UI řeklo
        if (modelClass.isAssignableFrom(SearchViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SearchViewModel(repository) as T
        }
        if (modelClass.isAssignableFrom(LibraryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LibraryViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}