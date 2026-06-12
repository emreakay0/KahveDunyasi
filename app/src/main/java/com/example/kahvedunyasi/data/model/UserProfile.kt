package com.example.kahvedunyasi.data.model

data class UserProfile(
    val username: String,
    val email: String,
    val password: String,
    val notificationsEnabled: Boolean,
    val isGuest: Boolean
)
