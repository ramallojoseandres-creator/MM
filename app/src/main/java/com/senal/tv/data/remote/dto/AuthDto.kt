package com.senal.tv.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val username: String,
    val password: String,
)

@Serializable
data class LoginResponse(
    val token: String,
    val expiresIn: Long? = null,
    val user: UserDto? = null,
)

@Serializable
data class UserDto(
    val id: String,
    val name: String? = null,
)
