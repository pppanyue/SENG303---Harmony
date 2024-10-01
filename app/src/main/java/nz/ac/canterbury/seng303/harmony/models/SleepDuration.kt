package nz.ac.canterbury.seng303.harmony.models

import android.view.Display

enum class SleepDuration(
    val value: Int, // TODO: map the value of the slider to here
    val displayName: String // TODO: use string resources to map the displayName
) {
    LESS_THAN_FOUR_HOURS(0, "< 4 hours"),
    FOUR_TO_SIX_HOURS(1, "4-6 hours"),
    SIX_TO_EIGHT_HOURS(2, "6-8 hours"),
    MORE_THAN_EIGHT_HOURS(3, "8+ hours");

    // TODO: how to check if the target duration is reached?

    companion object {
        // find the corresponding enum by value
        fun fromInt(value: Int): SleepDuration? {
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
