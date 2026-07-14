package com.senal.tv.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.senal.tv.data.repository.ContinueWatchingRepository
import com.senal.tv.data.repository.FavoritesRepository
import com.senal.tv.data.repository.HistoryRepository
import com.senal.tv.domain.model.ContinueWatchingItem
import com.senal.tv.domain.model.FavoriteItem
import com.senal.tv.domain.model.HistoryItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val continueWatching: List<ContinueWatchingItem> = emptyList(),
    val recent: List<HistoryItem> = emptyList(),
    val favorites: List<FavoriteItem> = emptyList(),
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    continueWatchingRepository: ContinueWatchingRepository,
    historyRepository: HistoryRepository,
    favoritesRepository: FavoritesRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        continueWatchingRepository.observeAll(),
        historyRepository.observeRecent(20),
        favoritesRepository.observeFavorites(),
    ) { continueWatching, recent, favorites ->
        HomeUiState(continueWatching = continueWatching, recent = recent, favorites = favorites)
    }.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000), HomeUiState())

    init {
        // Home only ever syncs these lightweight, user-scoped lists — never the full live/movie/series catalogs.
        viewModelScope.launch {
            continueWatchingRepository.refreshFromServer()
        }
        viewModelScope.launch {
            historyRepository.refreshFromServer()
        }
        viewModelScope.launch {
            favoritesRepository.refreshFromServer()
        }
    }
}
