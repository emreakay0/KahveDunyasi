package com.example.kahvedunyasi.ui.components

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.kahvedunyasi.R
import com.example.kahvedunyasi.data.model.CartItem
import com.example.kahvedunyasi.util.UiFormatters
import com.google.android.material.button.MaterialButton

class CartAdapter(
    private val onIncrease: (CartItem) -> Unit,
    private val onDecrease: (CartItem) -> Unit,
    private val onRemove: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    private val items = mutableListOf<CartItem>()

    fun submitList(cartItems: List<CartItem>) {
        items.clear()
        items.addAll(cartItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart_product, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = items[position]
        holder.imageView.setImageResource(item.product.imageRes)
        holder.nameText.text = item.product.name
        holder.unitPriceText.text = "Birim Fiyat: ${UiFormatters.price(item.product.price)}"
        holder.totalPriceText.text = "Toplam: ${UiFormatters.price(item.totalPrice)}"
        holder.quantityText.text = item.quantity.toString()
        holder.increaseButton.setOnClickListener { onIncrease(item) }
        holder.decreaseButton.setOnClickListener { onDecrease(item) }
        holder.removeButton.setOnClickListener { onRemove(item) }
    }

    override fun getItemCount(): Int = items.size

    class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.cartProductImage)
        val nameText: TextView = view.findViewById(R.id.cartProductName)
        val unitPriceText: TextView = view.findViewById(R.id.cartUnitPrice)
        val totalPriceText: TextView = view.findViewById(R.id.cartTotalPrice)
        val quantityText: TextView = view.findViewById(R.id.quantityText)
        val increaseButton: TextView = view.findViewById(R.id.increaseButton)
        val decreaseButton: TextView = view.findViewById(R.id.decreaseButton)
        val removeButton: MaterialButton = view.findViewById(R.id.removeButton)
    }
}
