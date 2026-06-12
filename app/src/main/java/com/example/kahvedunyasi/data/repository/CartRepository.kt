package com.example.kahvedunyasi.data.repository

import com.example.kahvedunyasi.data.model.CartItem
import com.example.kahvedunyasi.data.model.Product

object CartRepository {

    private val cartItems = mutableListOf<CartItem>()
    private val listeners = linkedSetOf<() -> Unit>()

    fun getItems(): List<CartItem> = cartItems.map { it.copy() }

    fun addToCart(product: Product, quantity: Int = 1) {
        val existingItem = cartItems.find { it.product.id == product.id }
        if (existingItem == null) {
            cartItems += CartItem(product, quantity)
        } else {
            existingItem.quantity += quantity
        }
        notifyListeners()
    }

    fun updateQuantity(productId: Int, quantity: Int) {
        val item = cartItems.find { it.product.id == productId } ?: return
        if (quantity <= 0) {
            cartItems.remove(item)
        } else {
            item.quantity = quantity
        }
        notifyListeners()
    }

    fun removeItem(productId: Int) {
        cartItems.removeAll { it.product.id == productId }
        notifyListeners()
    }

    fun clear() {
        cartItems.clear()
        notifyListeners()
    }

    fun getTotalAmount(): Double = cartItems.sumOf { it.totalPrice }

    fun getTotalQuantity(): Int = cartItems.sumOf { it.quantity }

    fun isEmpty(): Boolean = cartItems.isEmpty()

    fun addListener(listener: () -> Unit) {
        listeners += listener
    }

    fun removeListener(listener: () -> Unit) {
        listeners -= listener
    }

    private fun notifyListeners() {
        listeners.forEach { it.invoke() }
    }
}
