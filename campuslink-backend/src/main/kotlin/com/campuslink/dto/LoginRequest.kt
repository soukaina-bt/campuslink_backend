package com.campuslink.dto

data class LoginRequest(
    val email: String,
    val password: String
)

data class SignupRequest(
    val nom: String,
    val prenom: String,
    val email: String,
    val password: String,
    val role: String,
    val numeroEtudiant: String? = null,
    val niveau: String? = null,
    val numeroApogee: String? = null,
    val specialite: String? = null,
    val departement: String? = null
)

data class AuthResponse(
    val token: String,
    val refreshToken: String,
    val type: String = "Bearer",
    val id: Long,
    val email: String,
    val nom: String,
    val prenom: String,
    val role: String
)

data class RefreshTokenRequest(
    val refreshToken: String
)

// 13. MessageDTO.kt