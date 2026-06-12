package com.example.kahvedunyasi.ui.detail

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.kahvedunyasi.R
import com.example.kahvedunyasi.data.model.Product
import com.example.kahvedunyasi.data.repository.CartRepository
import com.example.kahvedunyasi.data.repository.ProductRepository
import com.example.kahvedunyasi.util.UiFormatters
import android.view.View
import com.google.android.material.button.MaterialButton

class ProductDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
    }

    private lateinit var product: Product
    private lateinit var quantityText: TextView
    private lateinit var addToCartButton: MaterialButton
    private var quantity = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_detail)

        val productId = intent.getIntExtra(EXTRA_PRODUCT_ID, -1)
        product = ProductRepository.getProductById(productId) ?: run {
            finish()
            return
        }

        quantityText = findViewById(R.id.quantityText)
        addToCartButton = findViewById(R.id.addToCartButton)

        bindProduct()
        setupQuantityControls()
        addToCartButton.setOnClickListener {
            CartRepository.addToCart(product, quantity)
            Toast.makeText(this, "${product.name} sepete eklendi.", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun bindProduct() {
        findViewById<ImageView>(R.id.detailImage).setImageResource(product.imageRes)
        findViewById<TextView>(R.id.detailName).text = product.name
        findViewById<TextView>(R.id.detailRating).text = UiFormatters.rating(product.rating)
        findViewById<TextView>(R.id.detailDescription).text = product.description
        findViewById<TextView>(R.id.detailPrice).text = UiFormatters.price(product.price)
        updateQuantityViews()
    }

    private fun setupQuantityControls() {
        findViewById<View>(R.id.decreaseButton).setOnClickListener {
            if (quantity > 1) {
                quantity -= 1
                updateQuantityViews()
            }
        }
        findViewById<View>(R.id.increaseButton).setOnClickListener {
            quantity += 1
            updateQuantityViews()
        }
    }

    private fun updateQuantityViews() {
        quantityText.text = quantity.toString()
        addToCartButton.text = "Sepete Ekle - ${UiFormatters.price(product.price * quantity)}"
    }
}
