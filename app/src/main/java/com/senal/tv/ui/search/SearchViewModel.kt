package com.senal.tv.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.senal.tv.data.repository.SearchRepository
import com.senal.tv.domain.model.Resource
import com.senal.tv.domain.model.SearchResults
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class SearchUiState(
    val isSearching: Boolean = false,
    val results: SearchResults = SearchResults(emptyList(), emptyList(), emptyList()),
    val errorMessage: String? = null,
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")

    fun onQueryChange(value: String) {
        query.value = value
    }

    @OptIn(FlowPreview::class)
    val uiState: StateFlow<SearchUiState> = query
        .debounce(350)
        .distinctUntilChanged()
        .flatMapLatest { text ->
            flow {
                if (text.isBlank()) {
                    emit(SearchUiState())
                    return@flow
                }
                emit(SearchUiState(isSearching = true))
                when (val result = searchRepository.search(text)) {
                    is Resource.Success -> emit(SearchUiState(isSearching = false, results = result.data))
                    is Resource.Error -> emit(SearchUiState(isSearching = false, errorMessage = result.message))
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchUiState())
}
