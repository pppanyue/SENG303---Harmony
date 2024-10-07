package nz.ac.canterbury.seng303.harmony.models

import android.view.Display
import nz.ac.canterbury.seng303.harmony.R

enum class DrinkAmount(
    val value: Int, // TODO: map the value of the slider to here
    val displayName: String
) {
    ZERO_LITERS(0, R.string.drink_amount_0ml.toString()),
    ONE_LITERS(1, R.string.drink_amount_1000ml.toString()),
    TWO_LITERS(2, R.string.drink_amount_1000ml.toString()),
    MORE_THAN_THREE_LITERS(3, R.string.drink_amount_3000ml_plus.toString());

    companion object {
        // find the corresponding enum by value
        fun fromInt(value: Int): DrinkAmount? {
            return values().find { it.value == value }
        }

        // get displayName by value
        fun nameByValue(value: Int): String? {
            var sleepEnum = values().find { it.value == value }
            if (sleepEnum != null) {
                return sleepEnum.displayName
            }
            return null
        }

    }

}
