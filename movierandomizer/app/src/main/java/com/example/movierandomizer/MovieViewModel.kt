package com.example.movierandomizer

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class Category(val label: String) {
    TOP("Top 100"), POPULAR("Popular"), SURPRISE("Surprise me")
}

class MovieViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("ratings", Context.MODE_PRIVATE)

    var genres by mutableStateOf<List<Genre>>(emptyList()); private set
    var selected by mutableStateOf<Set<Int>>(emptySet()); private set
    var category by mutableStateOf(Category.POPULAR); private set
    var movie by mutableStateOf<Movie?>(null); private set
    var rating by mutableStateOf(0); private set
    var loading by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set
    var apod by mutableStateOf<Apod?>(null); private set

    init {
        viewModelScope.launch {
            try { genres = Api.tmdb.genres().genres } catch (e: Exception) {
                error = "Failed to load genres. Check your TMDb API key and internet connection."
            }
        }
        viewModelScope.launch { // bonus: NASA APOD
            try { apod = Api.nasa.apod() } catch (_: Exception) { }
        }
    }

    fun toggleGenre(id: Int) { selected = if (id in selected) selected - id else selected + id }
    fun selectCategory(c: Category) { category = c }
    fun clearMovie() { movie = null }

    fun rate(stars: Int) {
        val m = movie ?: return
        rating = stars
        prefs.edit().putInt(m.id.toString(), stars).apply()
    }

    fun randomize() {
        viewModelScope.launch {
            loading = true; error = null
            try {
                // Surprise me: ignore genres, random page from a large pool
                val (sort, pages, minVotes) = when (category) {
                    Category.TOP -> Triple("vote_average.desc", 5, 1000)      // 5 x 20 = top 100
                    Category.POPULAR -> Triple("popularity.desc", 5, 100)
                    Category.SURPRISE -> Triple("popularity.desc", 30, 300)
                }
                val genreParam = if (category == Category.SURPRISE || selected.isEmpty()) null
                else selected.joinToString(",")           // "," = all genres
                var results = Api.tmdb.discover(genreParam, sort, minVotes, Random.nextInt(1, pages + 1)).results
                if (results.isEmpty())
                    results = Api.tmdb.discover(genreParam, sort, minVotes, 1).results
                val next = results.filter { it.id != movie?.id }.randomOrNull()
                if (next == null) error = "No movies found. Try selecting different genres."
                else { movie = next; rating = prefs.getInt(next.id.toString(), 0) }
            } catch (e: Exception) {
                error = "Failed to fetch movies. Check your internet connection."
            }
            loading = false
        }
    }
}
