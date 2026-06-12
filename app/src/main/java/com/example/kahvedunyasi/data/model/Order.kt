package com.example.kahvedunyasi.data.model

data class Order(
    val id: Long,
    val dateLabel: String,
    val items: List<OrderLine>,
    val totalAmount: Double,
    val status: String
)
