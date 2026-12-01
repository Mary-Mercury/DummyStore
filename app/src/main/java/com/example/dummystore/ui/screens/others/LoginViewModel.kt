package com.example.dummystore.ui.screens.others

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dummystore.data.AuthRequest
import com.example.dummystore.data.AuthState
import com.example.dummystore.data.ProductRepository
import com.example.dummystore.data.User
import com.example.dummystore.data.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState

    /** Удобный для UI срез состояния: null — пользователь не авторизован. */
    val currentUser: StateFlow<User?> = _authState
        .map { state -> (state as? AuthState.Authorized)?.user }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    private val _username = MutableStateFlow("")
    val username: StateFlow<String> = _username

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password

    init {
        restoreSession()
    }

    fun updateUsername(newUsername: String) {
        _username.value = newUsername
        resetFormError()
    }

    fun updatePassword(newPassword: String) {
        _password.value = newPassword
        resetFormError()
    }

    /** Пользователь начал править форму — старую ошибку входа больше не показываем. */
    private fun resetFormError() {
        if (_authState.value is AuthState.Error) {
            _authState.value = AuthState.Unauthorized
        }
    }

    /** Очищает поля формы: логин и пароль не должны переезжать между сессиями. */
    private fun clearCredentials() {
        _username.value = ""
        _password.value = ""
    }

    /**
     * Проверяет сохранённый токен: если он есть — запрашивает данные через /auth/me,
     * если сервер ответил 401 — стирает токен.
     */
    fun restoreSession() {
        viewModelScope.launch {
            val savedToken = userPreferencesRepository.token.first()
            if (savedToken.isNullOrBlank()) {
                _authState.value = AuthState.Unauthorized
                return@launch
            }
            _authState.value = AuthState.Loading
            _authState.value = fetchCurrentUser(savedToken)
        }
    }

    fun login() {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val token = productRepository.login(
                    AuthRequest(
                        username = _username.value.trim(),
                        password = _password.value
                    )
                ).accessToken

                if (token.isNullOrBlank()) {
                    _authState.value = AuthState.Error("Сервер не вернул access-токен")
                    return@launch
                }

                userPreferencesRepository.saveToken(token)

                // Данные пользователя берём единообразно через /auth/me
                val session = fetchCurrentUser(token)
                _authState.value = when (session) {
                    // Токен только что выдан, но /auth/me его не принял — это ошибка, а не "гость"
                    AuthState.Unauthorized -> AuthState.Error("Сервер отклонил выданный токен")
                    else -> session
                }
                if (_authState.value is AuthState.Authorized) {
                    // Вход удался — не оставляем введённые данные на форме
                    clearCredentials()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                _authState.value = AuthState.Error(
                    if (e.code() == 400) "Неверный логин или пароль"
                    else "Ошибка сервера (${e.code()})"
                )
            } catch (e: IOException) {
                _authState.value = AuthState.Error("Нет соединения с интернетом")
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Неизвестная ошибка")
            }
        }
    }

    /** Запрашивает текущего пользователя по токену; 401 — сессия недействительна. */
    private suspend fun fetchCurrentUser(token: String): AuthState {
        return try {
            val user = productRepository.getAuthUser("Bearer $token")
            AuthState.Authorized(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            if (e.code() == 401) {
                userPreferencesRepository.clearSession()
                AuthState.Unauthorized
            } else {
                AuthState.Error("Ошибка сервера (${e.code()})")
            }
        } catch (e: IOException) {
            AuthState.Error("Нет соединения с интернетом")
        } catch (e: Exception) {
            AuthState.Error(e.message ?: "Неизвестная ошибка")
        }
    }

    fun logout() {
        viewModelScope.launch {
            userPreferencesRepository.clearSession()
            _authState.value = AuthState.Unauthorized
        }
    }
}
