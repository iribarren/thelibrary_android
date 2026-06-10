package com.biblioteca.android.domain.model

data class User(
    val id: Int,
    val email: String,
    val roles: List<String>,
)
