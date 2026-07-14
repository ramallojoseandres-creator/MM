package com.senal.tv.domain.model

data class Category(
    val id: String,
    val name: String,
    val itemCount: Int? = null,
)

data class EpgProgram(
    val title: String,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
)

data class Channel(
    val id: String,
    val name: String,
    val logoUrl: String?,
    val channelNumber: Int?,
    val categoryId: String?,
    val categoryName: String?,
    val currentProgram: EpgProgram?,
    val nextProgram: EpgProgram?,
)
