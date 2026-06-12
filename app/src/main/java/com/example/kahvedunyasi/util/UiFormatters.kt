package com.example.kahvedunyasi.util

import java.util.Locale

object UiFormatters {

    fun price(amount: Double): String = String.format(Locale.US, "%.2f TL", amount)

    fun rating(value: Double): String = String.format(Locale.US, "★ %.1f", value)
}
