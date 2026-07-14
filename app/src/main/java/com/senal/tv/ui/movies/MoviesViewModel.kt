package com.senal.tv.ui.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.senal.tv.data.repository.MovieRepository
import com.senal.tv.domain.model.Movie
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class MoviesViewModel @Inject constructor(
    movieRepository: MovieRepository,
) : ViewModel() {
    // Only fetched once the user enters "PELÍCULAS" — never preloaded from Home.
    val movies: Flow<PagingData<Movie>> = movieRepository.getMoviesPaged().cachedIn(viewModelScope)
}
