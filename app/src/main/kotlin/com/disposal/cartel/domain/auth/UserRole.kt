package com.disposal.cartel.domain.auth

enum class UserRole {
    ADMIN,
    OPERATOR,
    VIEWER
}

data class User(
    val id: String,
    val email: String,
    val name: String,
    val role: UserRole
)
