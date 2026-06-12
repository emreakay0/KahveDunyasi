package com.example.kahvedunyasi.data.model

data class Product(
    val id: Int,
    val name: String,
    val categoryKey: String,
    val categoryName: String,
    val description: String,
    val price: Double,
    val rating: Double,
    val imageRes: Int
)
