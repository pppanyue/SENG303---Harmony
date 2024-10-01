package nz.ac.canterbury.seng303.harmony.models

import android.view.Display

enum class Feeling(
    val value: Int, // TODO: map the value of the feeling to here
    val displayName: String // TODO: use string resources to map the displayName
) {
    HAPPY(0, "Happy"),
    NEUTRAL(1, "Neutral"),
    TIRED(2, "Tired"),
    GLOOMY(3, "Gloomy"),
    STRESSED(4, "Stressed");

    companion object {
        // find the corresponding enum by value
        fun fromInt(value: Int): Feeling? {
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
