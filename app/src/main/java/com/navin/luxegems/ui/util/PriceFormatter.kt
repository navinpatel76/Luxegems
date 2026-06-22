package com.navin.luxegems.ui.util

import java.text.NumberFormat
import java.util.Locale

object PriceFormatter {

    private val indianFormat: NumberFormat =
        NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }

    fun format(price: Double): String = "₹${indianFormat.format(price)}"
}
