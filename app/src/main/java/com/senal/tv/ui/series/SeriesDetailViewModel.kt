package com.senal.tv.ui.series

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.senal.tv.data.repository.FavoritesRepository
import com.senal.tv.data.repository.SeriesRepository
import com.senal.tv.domain.model.MediaType
import com.senal.tv.domain.model.Resource
import com.senal.tv.domain.model.Series
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SeriesDetailUiState(
    val isLoading: Boolean = true,
    val series: Series? = null,
    val selectedSeason: Int = 1,
    val isFavorite: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class SeriesDetailViewModel @Inject constructor(
    private val seriesRepository: SeriesRepository,
    private val favoritesRepository: FavoritesRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val seriesId: String = savedStateHandle.get<String>("seriesId").orEmpty()

    var uiState by mutableStateOf(SeriesDetailUiState())
        private set

    init {
        viewModelScope.launch {
            when (val result = seriesRepository.getSeriesDetail(seriesId)) {
                is Resource.Success -> {
                    val isFav = favoritesRepository.isFavorite(seriesId, MediaType.SERIES)
                    uiState = uiState.copy(
                        isLoading = false,
                        series = result.data,
                        selectedSeason = result.data.seasons.firstOrNull()?.seasonNumber ?: 1,
                        isFavorite = isFav,
                    )
                }
                is Resource.Error -> uiState = uiState.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }

    fun selectSeason(seasonNumber: Int) {
        uiState = uiState.copy(selectedSeason = seasonNumber)
    }

    fun toggleFavorite() {
        val series = uiState.series ?: return
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(series.id, MediaType.SERIES, series.title, series.posterUrl)
            uiState = uiState.copy(isFavorite = !uiState.isFavorite)
        }
    }
}
