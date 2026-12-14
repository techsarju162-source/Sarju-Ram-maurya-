package com.example.ui.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val indianNumberFormat: NumberFormat by lazy {
    NumberFormat.getNumberInstance(Locale("en", "IN"))
}

fun formatInr(amount: Int): String = "₹${indianNumberFormat.format(amount)}"

fun formatReviewCount(count: Int): String {
    return if (count >= 1000) {
        val k = count / 1000.0
        String.format(Locale.US, "%.1fk", k)
    } else {
        count.toString()
    }
}

fun formatOrderDate(timestampMillis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale("en", "IN"))
    return formatter.format(Date(timestampMillis))
}

fun resolveProductDrawableName(imageUri: String): String? {
    return if (imageUri.startsWith("drawable:")) {
        imageUri.removePrefix("drawable:")
    } else {
        null
    }
}
