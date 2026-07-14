package com.senal.tv.ui.player

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.senal.tv.data.repository.ContinueWatchingRepository
import com.senal.tv.data.repository.HistoryRepository
import com.senal.tv.data.repository.PlaybackRepository
import com.senal.tv.domain.model.MediaType
import com.senal.tv.domain.model.PlaybackInfo
import com.senal.tv.domain.model.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlayerUiState(
    val isLoading: Boolean = true,
    val playbackInfo: PlaybackInfo? = null,
    val errorMessage: String? = null,
    val startPositionMs: Long = 0L,
)

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playbackRepository: PlaybackRepository,
    private val continueWatchingRepository: ContinueWatchingRepository,
    private val historyRepository: HistoryRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val mediaType: MediaType = MediaType.fromApiValue(savedStateHandle.get<String>("mediaType").orEmpty())
    val mediaId: String = savedStateHandle.get<String>("mediaId").orEmpty()
    val title: String = savedStateHandle.get<String>("title").orEmpty()

    var uiState by mutableStateOf(PlayerUiState())
        private set

    init {
        loadPlayback()
    }

    private fun loadPlayback() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)

            val resumeSeconds = if (mediaType != MediaType.LIVE) {
                continueWatchingRepository.observeAll().first()
                    .firstOrNull { it.type == mediaType && it.id == mediaId }
                    ?.progressSeconds
            } else null

            when (val result = playbackRepository.getPlaybackInfo(mediaId, mediaType, resumeSeconds)) {
                is Resource.Success -> {
                    uiState = uiState.copy(
                        isLoading = false,
                        playbackInfo = result.data,
                        startPositionMs = (resumeSeconds ?: 0L) * 1000,
                    )
                    historyRepository.recordView(mediaId, mediaType, title, imageUrl = null)
                }
                is Resource.Error -> {
                    uiState = uiState.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun retry() = loadPlayback()

    /** Called periodically from the player UI to persist resume position for VOD content. */
    fun onProgress(positionMs: Long, durationMs: Long) {
        if (mediaType == MediaType.LIVE || durationMs <= 0) return
        viewModelScope.launch {
            continueWatchingRepository.saveProgress(
                id = mediaId,
                type = mediaType,
                title = title,
                imageUrl = null,
                progressSeconds = positionMs / 1000,
                durationSeconds = durationMs / 1000,
            )
        }
    }
}
