package com.example.kahvedunyasi.ui.components

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.kahvedunyasi.R
import com.example.kahvedunyasi.data.model.Order
import com.example.kahvedunyasi.util.UiFormatters

class OrderAdapter : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    private val items = mutableListOf<Order>()

    fun submitList(orders: List<Order>) {
        items.clear()
        items.addAll(orders)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = items[position]
        holder.dateText.text = order.dateLabel
        holder.statusText.text = order.status
        holder.totalText.text = "Toplam Tutar: ${UiFormatters.price(order.totalAmount)}"
        holder.itemsText.text = order.items.joinToString("\n") { line ->
            "${line.productName} x${line.quantity} - ${UiFormatters.price(line.totalPrice)}"
        }
    }

    override fun getItemCount(): Int = items.size

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val dateText: TextView = view.findViewById(R.id.orderDateText)
        val statusText: TextView = view.findViewById(R.id.orderStatusText)
        val itemsText: TextView = view.findViewById(R.id.orderItemsText)
        val totalText: TextView = view.findViewById(R.id.orderTotalText)
    }
}
