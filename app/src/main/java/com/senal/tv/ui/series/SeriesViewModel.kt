package com.senal.tv.ui.series

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.senal.tv.data.repository.SeriesRepository
import com.senal.tv.domain.model.Series
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class SeriesViewModel @Inject constructor(
    seriesRepository: SeriesRepository,
) : ViewModel() {
    // Only fetched once the user enters "SERIES" — never preloaded from Home.
    val series: Flow<PagingData<Series>> = seriesRepository.getSeriesPaged().cachedIn(viewModelScope)
}
