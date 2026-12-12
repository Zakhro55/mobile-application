package uz.ttpu.movieshelf.domain.usecase

import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.model.MoviesResult
import uz.ttpu.movieshelf.domain.repository.MovieRepository

// Task 5: in the first version this use case took MovieRepositoryImpl and imported it
// from the data package. Then the domain (inner layer) depended on the data layer
// (outer layer). That contradicts the Dependency Rule:
// source-code dependencies must point inward only.
// Task 6 fixed it: the use case now depends on the MovieRepository interface from the domain.
class GetMoviesUseCase(private val repository: MovieRepository) {
    // Business rule: best-rated first; ties sorted alphabetically by title.
    suspend operator fun invoke(): MoviesResult {
        val result = repository.getMovies()
        return result.copy(
            movies = result.movies.sortedWith(
                compareByDescending<Movie> { it.rating }.thenBy { it.title }
            )
        )
    }
}
