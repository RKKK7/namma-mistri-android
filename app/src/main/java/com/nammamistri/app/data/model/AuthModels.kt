package com.nammamistri.app.data.model

data class RegisterRequest(
    val name: String,
    val phone: String,
    val password: String,
    val role: String
)

data class LoginRequest(
    val phone: String,
    val password: String,
    val role: String
)

data class LoginResponse(
    val access_token: String,
    val token_type: String,
    val role: String,
    val name: String,
    val user_id: String
)

data class MessageResponse(
    val message: String
)