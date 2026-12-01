package com.example.dummystore.data

data class AuthRequest(
    val username: String,
    val password: String,
    val expiresInMins: Int = 30
)
