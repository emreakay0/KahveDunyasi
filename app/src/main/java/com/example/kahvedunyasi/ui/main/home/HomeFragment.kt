package com.example.kahvedunyasi.ui.main.home

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kahvedunyasi.R
import com.example.kahvedunyasi.data.repository.CartRepository
import com.example.kahvedunyasi.data.repository.ProductRepository
import com.example.kahvedunyasi.data.repository.UserRepository
import com.example.kahvedunyasi.ui.components.CategoryAdapter
import com.example.kahvedunyasi.ui.components.ProductAdapter
import com.example.kahvedunyasi.ui.detail.ProductDetailActivity
import com.google.android.material.textfield.TextInputEditText

class HomeFragment : Fragment() {

    private lateinit var productAdapter: ProductAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    private var selectedCategoryKey: String = "all"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.greetingText).text =
            "Merhaba, ${UserRepository.getCurrentUser()?.username ?: "Kahve Sever"}"

        setupCategories(view.findViewById(R.id.categoryRecyclerView))
        setupProducts(view.findViewById(R.id.productRecyclerView))
        setupSearch(view.findViewById(R.id.homeSearchInput))
        filterProducts("")
    }

    private fun setupCategories(recyclerView: RecyclerView) {
        categoryAdapter = CategoryAdapter { category ->
            selectedCategoryKey = category.key
            filterProducts(view?.findViewById<TextInputEditText>(R.id.homeSearchInput)?.text?.toString().orEmpty())
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        recyclerView.adapter = categoryAdapter
        categoryAdapter.submitList(ProductRepository.getCategories())
    }

    private fun setupProducts(recyclerView: RecyclerView) {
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
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = productAdapter
    }

    private fun setupSearch(searchInput: TextInputEditText) {
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterProducts(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun filterProducts(query: String) {
        productAdapter.submitList(ProductRepository.searchProducts(query, selectedCategoryKey))
    }
}
