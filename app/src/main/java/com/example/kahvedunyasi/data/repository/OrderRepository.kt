package com.example.kahvedunyasi.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.kahvedunyasi.data.model.CartItem
import com.example.kahvedunyasi.data.model.Order
import com.example.kahvedunyasi.data.model.OrderLine
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object OrderRepository {

    private const val PREFS_NAME = "kahve_orders"
    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getOrders(): List<Order> {
        ensureInitialized()
        val json = prefs.getString(getOrdersKey(), "[]").orEmpty()
        val array = JSONArray(json)
        val orders = mutableListOf<Order>()
        for (index in 0 until array.length()) {
            orders += array.getJSONObject(index).toOrder()
        }
        return orders.sortedByDescending { it.id }
    }

    fun placeOrder(cartItems: List<CartItem>) {
        ensureInitialized()
        if (cartItems.isEmpty()) return

        val order = Order(
            id = System.currentTimeMillis(),
            dateLabel = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("tr", "TR")).format(Date()),
            items = cartItems.map {
                OrderLine(
                    productName = it.product.name,
                    quantity = it.quantity,
                    unitPrice = it.product.price
                )
            },
            totalAmount = cartItems.sumOf { it.totalPrice },
            status = "Hazirlaniyor"
        )

        val currentOrders = JSONArray(prefs.getString(getOrdersKey(), "[]").orEmpty())
        currentOrders.put(order.toJson())
        prefs.edit().putString(getOrdersKey(), currentOrders.toString()).apply()
    }

    private fun ensureInitialized() {
        check(::prefs.isInitialized) { "OrderRepository must be initialized before use." }
    }

    private fun getOrdersKey(): String {
        val username = UserRepository.getCurrentUser()?.username?.lowercase(Locale.ROOT) ?: "guest"
        return "orders_$username"
    }

    private fun Order.toJson(): JSONObject {
        val itemsJson = JSONArray()
        items.forEach { item ->
            itemsJson.put(
                JSONObject()
                    .put("productName", item.productName)
                    .put("quantity", item.quantity)
                    .put("unitPrice", item.unitPrice)
            )
        }
        return JSONObject()
            .put("id", id)
            .put("dateLabel", dateLabel)
            .put("totalAmount", totalAmount)
            .put("status", status)
            .put("items", itemsJson)
    }

    private fun JSONObject.toOrder(): Order {
        val itemsJson = getJSONArray("items")
        val lines = mutableListOf<OrderLine>()
        for (index in 0 until itemsJson.length()) {
            val itemObject = itemsJson.getJSONObject(index)
            lines += OrderLine(
                productName = itemObject.getString("productName"),
                quantity = itemObject.getInt("quantity"),
                unitPrice = itemObject.getDouble("unitPrice")
            )
        }
        return Order(
            id = getLong("id"),
            dateLabel = getString("dateLabel"),
            items = lines,
            totalAmount = getDouble("totalAmount"),
            status = getString("status")
        )
    }
}
