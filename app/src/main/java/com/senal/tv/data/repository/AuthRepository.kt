package com.senal.tv.data.repository

import com.senal.tv.data.remote.ApiService
import com.senal.tv.data.remote.TokenManager
import com.senal.tv.data.remote.dto.LoginRequest
import com.senal.tv.domain.model.Resource
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val apiService: ApiService,
    private val tokenManager: TokenManager,
) {
    val tokenFlow: StateFlow<String?> = tokenManager.tokenFlow

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    suspend fun login(username: String, password: String): Resource<Unit> {
        return try {
            val response = apiService.login(LoginRequest(username, password))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                tokenManager.saveToken(body.token)
                Resource.Success(Unit)
            } else if (response.code() == 401 || response.code() == 403) {
                Resource.Error("Usuario o contraseña incorrectos")
            } else {
                Resource.Error("No se pudo iniciar sesión. Inténtalo de nuevo")
            }
        } catch (e: Exception) {
            Resource.Error("No hay conexión con el servidor")
        }
    }

    fun logout() {
        tokenManager.clearToken()
    }
}
