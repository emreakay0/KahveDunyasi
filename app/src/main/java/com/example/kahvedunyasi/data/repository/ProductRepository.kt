package com.example.kahvedunyasi.data.repository

import android.R
import com.example.kahvedunyasi.data.model.Product
import com.example.kahvedunyasi.data.model.ProductCategory

object ProductRepository {

    private val categories = listOf(
        ProductCategory("all", "Tum Urunler"),
        ProductCategory("coffee_types", "Kahve Turleri"),
        ProductCategory("cup_types", "Fincan Turleri"),
        ProductCategory("coffee_equipment", "Kahve Ekipmanlari"),
        ProductCategory("coffee_sets", "Kahve Setleri")
    )

    private val products = listOf(
        Product(
            id = 1,
            name = "Espresso",
            categoryKey = "coffee_types",
            categoryName = "Kahve Turleri",
            description = "Yogun aromali, kisa ve guclu kahve deneyimi.",
            price = 62.0,
            rating = 4.8,
            imageRes = com.example.kahvedunyasi.R.drawable.ic_espresso
        ),
        Product(
            id = 2,
            name = "Latte",
            categoryKey = "coffee_types",
            categoryName = "Kahve Turleri",
            description = "Yumusak icimli espresso ve sut dengesi.",
            price = 78.0,
            rating = 4.7,
            imageRes = com.example.kahvedunyasi.R.drawable.ic_latte
        ),
        Product(
            id = 3,
            name = "Cappuccino",
            categoryKey = "coffee_types",
            categoryName = "Kahve Turleri",
            description = "Kadifemsi kopuk ve dengeli espresso lezzeti.",
            price = 74.0,
            rating = 4.9,
            imageRes = com.example.kahvedunyasi.R.drawable.ic_cappuccino
        ),
        Product(
            id = 4,
            name = "Turk Kahvesi",
            categoryKey = "coffee_types",
            categoryName = "Kahve Turleri",
            description = "Geleneksel pisirim ve uzun bitis notalari.",
            price = 58.0,
            rating = 4.9,
            imageRes = com.example.kahvedunyasi.R.drawable.ic_turkish_coffee
        ),
        Product(
            id = 5,
            name = "Seramik Fincan",
            categoryKey = "cup_types",
            categoryName = "Fincan Turleri",
            description = "Isiyi koruyan modern seramik servis fincani.",
            price = 89.0,
            rating = 4.6,
            imageRes = R.drawable.ic_menu_crop
        ),
        Product(
            id = 6,
            name = "Cam Fincan",
            categoryKey = "cup_types",
            categoryName = "Fincan Turleri",
            description = "Icimi gosteren seffaf ve zarif tasarim.",
            price = 94.0,
            rating = 4.5,
            imageRes = R.drawable.ic_menu_gallery
        ),
        Product(
            id = 7,
            name = "French Press",
            categoryKey = "coffee_equipment",
            categoryName = "Kahve Ekipmanlari",
            description = "Evde pratik demleme icin cam French Press.",
            price = 249.0,
            rating = 4.8,
            imageRes = R.drawable.ic_menu_upload
        ),
        Product(
            id = 8,
            name = "Kahve Ogutucu",
            categoryKey = "coffee_equipment",
            categoryName = "Kahve Ekipmanlari",
            description = "Cekirdegi taze oguten kompakt el degirmeni.",
            price = 329.0,
            rating = 4.7,
            imageRes = R.drawable.ic_menu_manage
        ),
        Product(
            id = 9,
            name = "Barista Kahve Seti",
            categoryKey = "coffee_sets",
            categoryName = "Kahve Setleri",
            description = "Kahve, fincan ve ekipmani bir araya getiren set.",
            price = 499.0,
            rating = 4.9,
            imageRes = R.drawable.ic_menu_agenda
        )
    )

    fun getCategories(): List<ProductCategory> = categories

    fun getProducts(): List<Product> = products

    fun getProductById(productId: Int): Product? = products.find { it.id == productId }

    fun searchProducts(query: String, categoryKey: String = "all"): List<Product> {
        val normalizedQuery = query.trim()
        return products.filter { product ->
            val categoryMatches = categoryKey == "all" || product.categoryKey == categoryKey
            val queryMatches = normalizedQuery.isBlank() ||
                product.name.contains(normalizedQuery, ignoreCase = true) ||
                product.description.contains(normalizedQuery, ignoreCase = true)
            categoryMatches && queryMatches
        }
    }
}
