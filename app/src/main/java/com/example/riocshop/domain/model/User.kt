package com.example.riocshop.domain.model

data class User (
    val id: Int,
    val username: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val image: String
)

val User.displayName: String
    get() = "$firstName $lastName".trim().ifEmpty { username }