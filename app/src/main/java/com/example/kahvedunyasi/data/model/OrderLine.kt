package com.example.kahvedunyasi.data.model

data class OrderLine(
    val productName: String,
    val quantity: Int,
    val unitPrice: Double
) {
    val totalPrice: Double
        get() = quantity * unitPrice
}
