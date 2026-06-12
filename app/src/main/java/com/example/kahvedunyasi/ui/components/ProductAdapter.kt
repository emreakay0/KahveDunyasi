package com.example.kahvedunyasi.ui.components

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.kahvedunyasi.R
import com.example.kahvedunyasi.data.model.Product
import com.example.kahvedunyasi.util.UiFormatters
import com.google.android.material.button.MaterialButton

class ProductAdapter(
    private val onProductSelected: (Product) -> Unit,
    private val onAddToCart: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    private val items = mutableListOf<Product>()

    fun submitList(products: List<Product>) {
        items.clear()
        items.addAll(products)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = items[position]
        holder.imageView.setImageResource(product.imageRes)
        holder.nameText.text = product.name
        holder.categoryText.text = product.categoryName
        holder.ratingText.text = UiFormatters.rating(product.rating)
        holder.priceText.text = UiFormatters.price(product.price)
        holder.itemView.setOnClickListener { onProductSelected(product) }
        holder.addButton.setOnClickListener { onAddToCart(product) }
    }

    override fun getItemCount(): Int = items.size

    class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.productImage)
        val nameText: TextView = view.findViewById(R.id.productName)
        val categoryText: TextView = view.findViewById(R.id.productCategory)
        val ratingText: TextView = view.findViewById(R.id.productRating)
        val priceText: TextView = view.findViewById(R.id.productPrice)
        val addButton: MaterialButton = view.findViewById(R.id.addToCartButton)
    }
}
