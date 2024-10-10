package nz.ac.canterbury.seng303.harmony.models

import android.content.Context
import android.view.Display
import nz.ac.canterbury.seng303.harmony.R

enum class DrinkAmount(val value: Int, val displayNameResId: Int) {
    ZERO_LITERS(0, R.string.drink_amount_0ml),
    ONE_LITERS(1, R.string.drink_amount_1000ml),
    TWO_LITERS(2, R.string.drink_amount_2000ml),
    MORE_THAN_THREE_LITERS(3, R.string.drink_amount_3000ml_plus);

    companion object {
        // Find the corresponding enum by value
        fun fromInt(value: Int): DrinkAmount? {
            return values().find { it.value == value }
        }

        // Get the displayName string from resources using the context
        fun getDisplayName(context: Context, value: Int): String? {
            return values().find { it.value == value }?.let { context.getString(it.displayNameResId) }
        }
    }
}