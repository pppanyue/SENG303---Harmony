package nz.ac.canterbury.seng303.harmony.models

import android.view.Display

enum class DrinkAmount(
    val value: Int, // TODO: map the value of the slider to here
    val displayName: String // TODO: use string resources to map the displayName
) {
    ZERO_LITERS(0, "0ml"),
    ONE_LITERS(1, "1000ml"),
    TWO_LITERS(2, "2000ml"),
    MORE_THAN_THREE_LITERS(3, "3000ml+");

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
