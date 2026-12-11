package uz.ttpu.movieshelf.domain.usecase

import uz.ttpu.movieshelf.domain.model.MoviesResult

// Task 14: reuses GetMoviesUseCase (so the sorting rule stays in one place)
// and keeps only the favorite movies. The repository is not touched.
class GetFavoriteMoviesUseCase(private val getMovies: GetMoviesUseCase) {
    suspend operator fun invoke(): MoviesResult {
        val result = getMovies()
        return result.copy(movies = result.movies.filter { it.isFavorite })
    }
}
