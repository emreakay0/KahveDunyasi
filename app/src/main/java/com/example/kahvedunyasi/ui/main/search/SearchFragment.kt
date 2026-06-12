package com.example.kahvedunyasi.ui.main.search

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kahvedunyasi.R
import com.example.kahvedunyasi.data.repository.CartRepository
import com.example.kahvedunyasi.data.repository.ProductRepository
import com.example.kahvedunyasi.ui.components.ProductAdapter
import com.example.kahvedunyasi.ui.detail.ProductDetailActivity
import com.google.android.material.textfield.TextInputEditText

class SearchFragment : Fragment() {

    private lateinit var productAdapter: ProductAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_search, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        productAdapter = ProductAdapter(
            onProductSelected = { product ->
                val intent = Intent(requireContext(), ProductDetailActivity::class.java)
                intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, product.id)
                startActivity(intent)
            },
            onAddToCart = { product ->
                CartRepository.addToCart(product)
                Toast.makeText(requireContext(), "${product.name} sepete eklendi.", Toast.LENGTH_SHORT).show()
            }
        )

        val recyclerView = view.findViewById<RecyclerView>(R.id.searchRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = productAdapter
        productAdapter.submitList(ProductRepository.getProducts())

        view.findViewById<TextInputEditText>(R.id.searchInput).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                productAdapter.submitList(ProductRepository.searchProducts(s?.toString().orEmpty()))
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })
    }
}
