package nz.ac.canterbury.seng303.harmony.models

import nz.ac.canterbury.seng303.harmony.R

enum class Feeling(
    val value: Int, // TODO: map the value of the feeling to here
    val displayName: String,
    val emoji: String
) {
    HAPPY(0, R.string.feelings_happy.toString(), "\uD83D\uDE42"),
    NEUTRAL(1, R.string.feelings_neutral.toString(), "\uD83D\uDE10"),
    TIRED(2, R.string.feelings_tired.toString(), "\uD83D\uDE34"),
    GLOOMY(3, R.string.feelings_gloomy.toString(), "\uD83D\uDE15"),
    STRESSED(4, R.string.feelings_stressed.toString(), "\uD83D\uDE2C");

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