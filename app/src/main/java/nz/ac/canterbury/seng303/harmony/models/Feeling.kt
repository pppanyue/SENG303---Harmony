package nz.ac.canterbury.seng303.harmony.models

import android.view.Display
import nz.ac.canterbury.seng303.harmony.R

enum class Feeling(
    val value: Int, // TODO: map the value of the feeling to here
    val displayName: String
) {
    HAPPY(0, R.string.feelings_happy.toString()),
    NEUTRAL(1, R.string.feelings_neutral.toString()),
    TIRED(2, R.string.feelings_tired.toString()),
    GLOOMY(3, R.string.feelings_gloomy.toString()),
    STRESSED(4, R.string.feelings_stressed.toString());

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
