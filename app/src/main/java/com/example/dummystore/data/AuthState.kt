package com.example.dummystore.data

/**
 * Состояние сессии. Единственный источник правды об авторизации:
 * в DataStore лежит только access-токен, а данные пользователя берутся с /auth/me.
 */
sealed interface AuthState {

    /** Проверяем сохранённый токен или выполняем вход. */
    data object Loading : AuthState

    /** Токена нет или он больше не валиден (401) — пользователь не авторизован. */
    data object Unauthorized : AuthState

    /** Токен валиден, данные пользователя получены с /auth/me. */
    data class Authorized(val user: User) : AuthState

    /** Не удалось войти или проверить токен; message — текст для показа. */
    data class Error(val message: String) : AuthState
}
