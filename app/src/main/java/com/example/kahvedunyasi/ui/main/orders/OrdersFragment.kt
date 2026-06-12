package com.example.kahvedunyasi.ui.main.orders

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kahvedunyasi.R
import com.example.kahvedunyasi.data.repository.OrderRepository
import com.example.kahvedunyasi.ui.components.OrderAdapter

class OrdersFragment : Fragment() {

    private lateinit var emptyText: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: OrderAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_orders, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        emptyText = view.findViewById(R.id.emptyOrdersText)
        recyclerView = view.findViewById(R.id.ordersRecyclerView)
        adapter = OrderAdapter()
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        val orders = OrderRepository.getOrders()
        adapter.submitList(orders)
        val hasOrders = orders.isNotEmpty()
        emptyText.visibility = if (hasOrders) View.GONE else View.VISIBLE
        recyclerView.visibility = if (hasOrders) View.VISIBLE else View.GONE
    }
}
