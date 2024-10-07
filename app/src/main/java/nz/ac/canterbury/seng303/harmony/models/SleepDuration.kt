package nz.ac.canterbury.seng303.harmony.models

import android.view.Display
import nz.ac.canterbury.seng303.harmony.R

enum class SleepDuration(
    val value: Int, // TODO: map the value of the slider to here
    val displayName: String
) {
    LESS_THAN_FOUR_HOURS(0, R.string.sleep_duration_less_than_four_hours.toString()),
    FOUR_TO_SIX_HOURS(1, R.string.sleep_duration_four_to_six_hours.toString()),
    SIX_TO_EIGHT_HOURS(2, R.string.sleep_duration_six_to_eight_hours.toString()),
    MORE_THAN_EIGHT_HOURS(3, R.string.sleep_duration_more_than_eight_hours.toString());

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
