package com.example.kahvedunyasi.ui.main.cart

import android.os.Bundle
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
import com.example.kahvedunyasi.data.repository.OrderRepository
import com.example.kahvedunyasi.ui.components.CartAdapter
import com.example.kahvedunyasi.ui.main.MainActivity
import com.example.kahvedunyasi.util.UiFormatters
import com.google.android.material.button.MaterialButton

class CartFragment : Fragment() {

    private lateinit var adapter: CartAdapter
    private lateinit var emptyText: TextView
    private lateinit var totalText: TextView
    private lateinit var confirmButton: MaterialButton
    private lateinit var recyclerView: RecyclerView
    private val cartListener: () -> Unit = { refreshCart() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_cart, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        emptyText = view.findViewById(R.id.emptyCartText)
        totalText = view.findViewById(R.id.cartTotalText)
        confirmButton = view.findViewById(R.id.confirmCartButton)
        recyclerView = view.findViewById(R.id.cartRecyclerView)

        adapter = CartAdapter(
            onIncrease = { item -> CartRepository.updateQuantity(item.product.id, item.quantity + 1) },
            onDecrease = { item -> CartRepository.updateQuantity(item.product.id, item.quantity - 1) },
            onRemove = { item -> CartRepository.removeItem(item.product.id) }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        confirmButton.setOnClickListener {
            val items = CartRepository.getItems()
            if (items.isEmpty()) {
                Toast.makeText(requireContext(), "Sepetiniz bos.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            OrderRepository.placeOrder(items)
            Toast.makeText(requireContext(), getString(R.string.order_confirmed), Toast.LENGTH_SHORT).show()
            CartRepository.clear()
            (activity as? MainActivity)?.openOrdersTab()
        }

        refreshCart()
    }

    override fun onStart() {
        super.onStart()
        CartRepository.addListener(cartListener)
        refreshCart()
    }

    override fun onStop() {
        CartRepository.removeListener(cartListener)
        super.onStop()
    }

    private fun refreshCart() {
        val items = CartRepository.getItems()
        adapter.submitList(items)
        val hasItems = items.isNotEmpty()
        recyclerView.visibility = if (hasItems) View.VISIBLE else View.GONE
        emptyText.visibility = if (hasItems) View.GONE else View.VISIBLE
        totalText.visibility = if (hasItems) View.VISIBLE else View.GONE
        confirmButton.visibility = if (hasItems) View.VISIBLE else View.GONE
        totalText.text = "Sepet Toplami: ${UiFormatters.price(CartRepository.getTotalAmount())}"
    }
}
