package com.example.kahvedunyasi.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.kahvedunyasi.R
import com.example.kahvedunyasi.data.repository.CartRepository
import com.example.kahvedunyasi.ui.main.cart.CartFragment
import com.example.kahvedunyasi.ui.main.home.HomeFragment
import com.example.kahvedunyasi.ui.main.orders.OrdersFragment
import com.example.kahvedunyasi.ui.main.profile.ProfileFragment
import com.example.kahvedunyasi.ui.main.search.SearchFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView
    private val cartListener: () -> Unit = { updateCartBadge() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomNavigation = findViewById(R.id.bottomNavigation)
        bottomNavigation.itemIconTintList = ContextCompat.getColorStateList(this, R.color.bottom_nav_colors)
        bottomNavigation.itemTextColor = ContextCompat.getColorStateList(this, R.color.bottom_nav_colors)
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> showFragment(HomeFragment())
                R.id.navigation_search -> showFragment(SearchFragment())
                R.id.navigation_cart -> showFragment(CartFragment())
                R.id.navigation_orders -> showFragment(OrdersFragment())
                R.id.navigation_profile -> showFragment(ProfileFragment())
                else -> return@setOnItemSelectedListener false
            }
            true
        }

        if (savedInstanceState == null) {
            bottomNavigation.selectedItemId = R.id.navigation_home
        }
    }

    override fun onStart() {
        super.onStart()
        CartRepository.addListener(cartListener)
        updateCartBadge()
    }

    override fun onStop() {
        CartRepository.removeListener(cartListener)
        super.onStop()
    }

    fun openOrdersTab() {
        bottomNavigation.selectedItemId = R.id.navigation_orders
    }

    private fun showFragment(fragment: androidx.fragment.app.Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.mainContainer, fragment)
            .commit()
    }

    private fun updateCartBadge() {
        val totalQuantity = CartRepository.getTotalQuantity()
        if (totalQuantity > 0) {
            val badge = bottomNavigation.getOrCreateBadge(R.id.navigation_cart)
            badge.isVisible = true
            badge.number = totalQuantity
        } else {
            bottomNavigation.removeBadge(R.id.navigation_cart)
        }
    }
}
