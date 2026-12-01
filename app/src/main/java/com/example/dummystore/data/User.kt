package com.example.dummystore.data

data class User(
    val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val gender: String,
    val image: String,
    // /auth/me токенов не возвращает, поэтому здесь они nullable
    val accessToken: String? = null,
    val refreshToken: String? = null
)
