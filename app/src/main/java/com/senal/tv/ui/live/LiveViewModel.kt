package com.senal.tv.ui.live

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.senal.tv.data.repository.LiveRepository
import com.senal.tv.domain.model.Category
import com.senal.tv.domain.model.Channel
import com.senal.tv.domain.model.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LiveUiState(
    val isLoadingCategories: Boolean = true,
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: String? = null,
    val errorMessage: String? = null,
)

@HiltViewModel
class LiveViewModel @Inject constructor(
    private val liveRepository: LiveRepository,
) : ViewModel() {

    var uiState by mutableStateOf(LiveUiState())
        private set

    private val selectedCategory = MutableStateFlow<String?>(null)

    val channels: Flow<PagingData<Channel>> = selectedCategory
        .flatMapLatest { categoryId -> liveRepository.getChannelsPaged(categoryId) }
        .cachedIn(viewModelScope)

    init {
        // "TV EN VIVO" categories are fetched only now, on entering this screen.
        viewModelScope.launch {
            liveRepository.getCategories().collect { resource ->
                when (resource) {
                    is Resource.Success -> {
                        val firstId = resource.data.firstOrNull()?.id
                        uiState = uiState.copy(
                            isLoadingCategories = false,
                            categories = resource.data,
                            selectedCategoryId = firstId,
                        )
                        selectedCategory.value = firstId
                    }
                    is Resource.Error -> {
                        uiState = uiState.copy(isLoadingCategories = false, errorMessage = resource.message)
                    }
                }
            }
        }
    }

    fun selectCategory(categoryId: String) {
        if (uiState.selectedCategoryId == categoryId) return
        uiState = uiState.copy(selectedCategoryId = categoryId)
        selectedCategory.value = categoryId
    }
}
