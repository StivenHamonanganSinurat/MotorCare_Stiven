package com.motorcare.app.util

import java.text.NumberFormat
import java.util.*

object CurrencyUtils {

    private val idrFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
        maximumFractionDigits = 0
    }

    private val numberFormat = NumberFormat.getNumberInstance(Locale("id", "ID"))

    fun Double.toRupiah(): String = idrFormat.format(this)

    fun Double.toFormattedNumber(): String = numberFormat.format(this)

    fun Int.toFormattedKm(): String = "${numberFormat.format(this)} km"

    fun Double.toFormattedLiter(): String = "%.2f L".format(this)

    fun Double.toFormattedConsumption(): String = "%.1f km/L".format(this)

    fun String.parseRupiah(): Double {
        return try {
            this.replace("[^0-9]".toRegex(), "").toDouble()
        } catch (e: Exception) {
            0.0
        }
    }
}
