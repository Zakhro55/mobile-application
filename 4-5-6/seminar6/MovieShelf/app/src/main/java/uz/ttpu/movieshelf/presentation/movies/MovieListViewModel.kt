/*
 * Task 15: one heart tap traced with Logcat (tag CleanFlow).
 *
 * (1) Order of calls (flow of control goes inward, the answer comes back out):
 *     MovieItem (UI) -> MovieListViewModel.onFavoriteClick -> ToggleFavoriteUseCase.invoke
 *     -> MovieRepositoryImpl.toggleFavorite -> SharedPrefsMovieLocalDataSource.setFavorite
 *     The new value (true/false) then returns the same way back to the ViewModel,
 *     which updates the state, and the UI shows the new heart.
 *
 * (2) Source-code dependencies between the same five classes:
 *     MovieItem -> MovieListViewModel (through the onFavoriteClick lambda)
 *     MovieListViewModel -> ToggleFavoriteUseCase
 *     ToggleFavoriteUseCase -> MovieRepository (interface in the domain)
 *     MovieRepositoryImpl -> MovieRepository (it implements the interface)
 *     MovieRepositoryImpl -> MovieLocalDataSource <- SharedPrefsMovieLocalDataSource
 *     The arrow between the use case and the repository points the opposite way to the call:
 *     at runtime the use case calls MovieRepositoryImpl, but in the code MovieRepositoryImpl
 *     depends on the domain interface. This is Dependency Inversion: the interface is owned by
 *     the domain, so all source-code arrows still point inward.
 *
 * (3) The use case is in the pure Kotlin domain module. android.util.Log is not on its
 *     classpath, so Log.d does not compile there (we used println instead). The clean way:
 *     declare an interface Logger { fun d(tag: String, message: String) } in the domain,
 *     implement it in an outer layer with android.util.Log, and pass it to the use case
 *     from AppContainer. That is Dependency Inversion again.
 */
package uz.ttpu.movieshelf.presentation.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.usecase.GetFavoriteMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.GetMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.ToggleFavoriteUseCase
import java.io.IOException

sealed interface MovieListUiState {
    data object Loading : MovieListUiState
    data class Success(
        val movies: List<Movie>,
        val isFromCache: Boolean,
        val favoritesOnly: Boolean = false,
    ) : MovieListUiState
    data class Error(val message: String) : MovieListUiState
}

class MovieListViewModel(
    private val getMovies: GetMoviesUseCase,
    private val getFavoriteMovies: GetFavoriteMoviesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<MovieListUiState>(MovieListUiState.Loading)
    val state: StateFlow<MovieListUiState> = _state.asStateFlow()

    private var favoritesOnly = false

    init { load() }

    fun onRefresh() = load()

    fun onFavoritesOnlyChange(enabled: Boolean) {
        favoritesOnly = enabled
        load()
    }

    fun onFavoriteClick(movieId: Int) {
        viewModelScope.launch {
            val isFavorite = toggleFavorite(movieId)
            // Only the flag of this one movie changes; no network reload.
            // In the Favorites view an un-favorited movie disappears at once.
            _state.update { current ->
                if (current is MovieListUiState.Success) {
                    val updated = current.movies.map {
                        if (it.id == movieId) it.copy(isFavorite = isFavorite) else it
                    }
                    current.copy(
                        movies = if (current.favoritesOnly) updated.filter { it.isFavorite } else updated
                    )
                } else current
            }
        }
    }

    private fun load() {
        _state.value = MovieListUiState.Loading
        val onlyFavorites = favoritesOnly
        viewModelScope.launch {
            _state.value = try {
                val result = if (onlyFavorites) getFavoriteMovies() else getMovies()
                MovieListUiState.Success(result.movies, result.isFromCache, onlyFavorites)
            } catch (e: IOException) {
                MovieListUiState.Error("Can't load movies. Check your connection and try again.")
            }
        }
    }
}
