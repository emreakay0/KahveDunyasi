package com.example.kahvedunyasi.ui.components

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.kahvedunyasi.R
import com.example.kahvedunyasi.data.model.ProductCategory

class CategoryAdapter(
    private val onCategorySelected: (ProductCategory) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    private val items = mutableListOf<ProductCategory>()
    private var selectedKey: String = "all"

    fun submitList(categories: List<ProductCategory>) {
        items.clear()
        items.addAll(categories)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_category, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = items[position]
        holder.textView.text = category.title
        val isSelected = category.key == selectedKey
        holder.textView.background = ContextCompat.getDrawable(
            holder.itemView.context,
            if (isSelected) R.drawable.coffee_chip_selected else R.drawable.coffee_chip_default
        )
        holder.textView.setTextColor(
            ContextCompat.getColor(
                holder.itemView.context,
                if (isSelected) android.R.color.white else R.color.coffee_text_primary
            )
        )
        holder.itemView.setOnClickListener {
            selectedKey = category.key
            notifyDataSetChanged()
            onCategorySelected(category)
        }
    }

    override fun getItemCount(): Int = items.size

    class CategoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textView: TextView = view.findViewById(R.id.categoryText)
    }
}
