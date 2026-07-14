package com.senal.tv.data

import com.senal.tv.data.local.entity.CachedCategoryEntity
import com.senal.tv.data.local.entity.CachedChannelEntity
import com.senal.tv.data.local.entity.ContinueWatchingEntity
import com.senal.tv.data.local.entity.FavoriteEntity
import com.senal.tv.data.local.entity.HistoryEntity
import com.senal.tv.data.remote.dto.CategoryDto
import com.senal.tv.data.remote.dto.ChannelDto
import com.senal.tv.data.remote.dto.ContinueItemDto
import com.senal.tv.data.remote.dto.EpgProgramDto
import com.senal.tv.data.remote.dto.EpisodeDto
import com.senal.tv.data.remote.dto.FavoriteItemDto
import com.senal.tv.data.remote.dto.HistoryItemDto
import com.senal.tv.data.remote.dto.MovieDto
import com.senal.tv.data.remote.dto.PlaybackResponse
import com.senal.tv.data.remote.dto.SeasonDto
import com.senal.tv.data.remote.dto.SeriesDto
import com.senal.tv.data.remote.dto.SubtitleTrackDto
import com.senal.tv.domain.model.Category
import com.senal.tv.domain.model.Channel
import com.senal.tv.domain.model.ContinueWatchingItem
import com.senal.tv.domain.model.Episode
import com.senal.tv.domain.model.EpgProgram
import com.senal.tv.domain.model.FavoriteItem
import com.senal.tv.domain.model.HistoryItem
import com.senal.tv.domain.model.MediaType
import com.senal.tv.domain.model.Movie
import com.senal.tv.domain.model.PlaybackInfo
import com.senal.tv.domain.model.Season
import com.senal.tv.domain.model.Series
import com.senal.tv.domain.model.SubtitleTrack

fun EpgProgramDto.toDomain() = EpgProgram(title, startTime, endTime)

fun ChannelDto.toDomain() = Channel(
    id = id,
    name = name,
    logoUrl = logoUrl,
    channelNumber = channelNumber,
    categoryId = categoryId,
    categoryName = categoryName,
    currentProgram = currentProgram?.toDomain(),
    nextProgram = nextProgram?.toDomain(),
)

fun CategoryDto.toDomain() = Category(id, name, itemCount)

fun MovieDto.toDomain() = Movie(
    id = id,
    title = title,
    posterUrl = posterUrl,
    year = year,
    durationMinutes = durationMinutes,
    rating = rating,
    synopsis = synopsis,
    genres = genres,
)

fun EpisodeDto.toDomain() = Episode(id, title, episodeNumber, durationMinutes, description)

fun SeasonDto.toDomain() = Season(seasonNumber, episodes.map { it.toDomain() })

fun SeriesDto.toDomain() = Series(
    id = id,
    title = title,
    posterUrl = posterUrl,
    description = description,
    genres = genres,
    seasons = seasons.map { it.toDomain() },
)

fun SubtitleTrackDto.toDomain() = SubtitleTrack(language, url, label)

fun PlaybackResponse.toDomain() = PlaybackInfo(
    streamUrl = streamUrl,
    drmLicenseUrl = drmLicenseUrl,
    headers = headers,
    subtitleTracks = subtitleTracks.map { it.toDomain() },
)

fun FavoriteItemDto.toDomain() = FavoriteItem(id, MediaType.fromApiValue(type), title, imageUrl, addedAt)

fun HistoryItemDto.toDomain() = HistoryItem(id, MediaType.fromApiValue(type), title, imageUrl, watchedAt)

fun ContinueItemDto.toDomain() = ContinueWatchingItem(
    id = id,
    type = MediaType.fromApiValue(type),
    title = title,
    imageUrl = imageUrl,
    progressSeconds = progressSeconds,
    durationSeconds = durationSeconds,
    updatedAt = updatedAt,
)

// --- Room entity <-> domain ---

fun FavoriteEntity.toDomain() = FavoriteItem(itemId, MediaType.fromApiValue(type), title, imageUrl, addedAt)

fun FavoriteItem.toEntity() = FavoriteEntity(
    key = "${type.apiValue}:$id",
    itemId = id,
    type = type.apiValue,
    title = title,
    imageUrl = imageUrl,
    addedAt = addedAt,
)

fun HistoryEntity.toDomain() = HistoryItem(itemId, MediaType.fromApiValue(type), title, imageUrl, watchedAt)

fun HistoryItem.toEntity() = HistoryEntity(
    key = "${type.apiValue}:$id",
    itemId = id,
    type = type.apiValue,
    title = title,
    imageUrl = imageUrl,
    watchedAt = watchedAt,
)

fun ContinueWatchingEntity.toDomain() = ContinueWatchingItem(
    id = itemId,
    type = MediaType.fromApiValue(type),
    title = title,
    imageUrl = imageUrl,
    progressSeconds = progressSeconds,
    durationSeconds = durationSeconds,
    updatedAt = updatedAt,
)

fun ContinueWatchingItem.toEntity() = ContinueWatchingEntity(
    key = "${type.apiValue}:$id",
    itemId = id,
    type = type.apiValue,
    title = title,
    imageUrl = imageUrl,
    progressSeconds = progressSeconds,
    durationSeconds = durationSeconds,
    updatedAt = updatedAt,
)

fun CategoryDto.toCacheEntity(cachedAt: Long) = CachedCategoryEntity(id, name, itemCount, cachedAt)

fun CachedCategoryEntity.toDomain() = Category(id, name, itemCount)

fun ChannelDto.toCacheEntity(cachedAt: Long) = CachedChannelEntity(
    id = id,
    name = name,
    logoUrl = logoUrl,
    channelNumber = channelNumber,
    categoryId = categoryId,
    categoryName = categoryName,
    currentProgramTitle = currentProgram?.title,
    currentProgramStart = currentProgram?.startTime,
    currentProgramEnd = currentProgram?.endTime,
    nextProgramTitle = nextProgram?.title,
    nextProgramStart = nextProgram?.startTime,
    nextProgramEnd = nextProgram?.endTime,
    cachedAt = cachedAt,
)

fun CachedChannelEntity.toDomain() = Channel(
    id = id,
    name = name,
    logoUrl = logoUrl,
    channelNumber = channelNumber,
    categoryId = categoryId,
    categoryName = categoryName,
    currentProgram = if (currentProgramTitle != null && currentProgramStart != null && currentProgramEnd != null) {
        EpgProgram(currentProgramTitle, currentProgramStart, currentProgramEnd)
    } else null,
    nextProgram = if (nextProgramTitle != null && nextProgramStart != null && nextProgramEnd != null) {
        EpgProgram(nextProgramTitle, nextProgramStart, nextProgramEnd)
    } else null,
)
