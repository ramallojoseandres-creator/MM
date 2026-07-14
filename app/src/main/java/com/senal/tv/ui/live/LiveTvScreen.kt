package com.senal.tv.ui.live

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.tv.foundation.lazy.list.TvLazyColumn
import androidx.tv.foundation.lazy.list.items
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.senal.tv.ui.components.ChannelCard
import com.senal.tv.ui.components.ElegantErrorBanner
import com.senal.tv.ui.components.FocusableCard
import com.senal.tv.ui.components.LoadingSpinner
import com.senal.tv.ui.theme.GraphiteBlack
import com.senal.tv.ui.theme.SenalPurple
import com.senal.tv.ui.theme.SenalWhite
import com.senal.tv.ui.theme.SurfaceElevated

@Composable
fun LiveTvScreen(
    onBack: () -> Unit,
    onPlayChannel: (channelId: String, channelName: String) -> Unit,
    viewModel: LiveViewModel = hiltViewModel(),
) {
    val state = viewModel.uiState
    val channels = viewModel.channels.collectAsLazyPagingItems()

    androidx.activity.compose.BackHandler(onBack = onBack)

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBlack),
    ) {
        // Left rail: categories.
        Box(
            modifier = Modifier
                .width(240.dp)
                .fillMaxHeight()
                .background(SurfaceElevated)
                .padding(vertical = 24.dp, horizontal = 12.dp),
        ) {
            when {
                state.isLoadingCategories -> LoadingSpinner()
                state.categories.isEmpty() -> Text("Sin categorías disponibles", color = SenalWhite)
                else -> TvLazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(state.categories, key = { it.id }) { category ->
                        val isSelected = category.id == state.selectedCategoryId
                        FocusableCard(
                            modifier = Modifier.width(216.dp),
                            onClick = { viewModel.selectCategory(category.id) },
                        ) { isFocused ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (isSelected) SenalPurple.copy(alpha = 0.25f) else SurfaceElevated,
                                    )
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                            ) {
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected || isFocused) SenalWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Right: channel list for the selected category with EPG now/next.
        Box(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            if (state.errorMessage != null && state.categories.isEmpty()) {
                ElegantErrorBanner(message = state.errorMessage)
            } else if (state.selectedCategoryId == null) {
                LoadingSpinner()
            } else {
                TvLazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(channels.itemCount) { index ->
                        val channel = channels[index]
                        if (channel != null) {
                            ChannelCard(
                                name = channel.name,
                                logoUrl = channel.logoUrl,
                                channelNumber = channel.channelNumber,
                                currentProgramTitle = channel.currentProgram?.title,
                                nextProgramTitle = channel.nextProgram?.title,
                                onClick = { onPlayChannel(channel.id, channel.name) },
                            )
                        }
                    }
                }
            }
        }
    }
}
