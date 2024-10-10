package nz.ac.canterbury.seng303.harmony.models

import android.content.Context
import android.view.Display
import nz.ac.canterbury.seng303.harmony.R

enum class SleepDuration(val value: Int, val displayNameResId: Int) {
    LESS_THAN_FOUR_HOURS(0, R.string.sleep_duration_less_than_four_hours),
    FOUR_TO_SIX_HOURS(1, R.string.sleep_duration_four_to_six_hours),
    SIX_TO_EIGHT_HOURS(2, R.string.sleep_duration_six_to_eight_hours),
    MORE_THAN_EIGHT_HOURS(3, R.string.sleep_duration_more_than_eight_hours);

    companion object {
        fun fromInt(value: Int): SleepDuration? {
            return values().find { it.value == value }
        }

        fun getDisplayName(context: Context, value: Int): String? {
            return values().find { it.value == value }?.let { context.getString(it.displayNameResId) }
        }
    }
}