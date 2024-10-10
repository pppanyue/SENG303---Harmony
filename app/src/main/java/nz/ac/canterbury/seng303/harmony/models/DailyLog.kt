package nz.ac.canterbury.seng303.harmony.models

import android.util.Log
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class DailyLog(
    val id: Int, // identify the dailyLog in PersistentStorage
    val date: Long, // log date, in milliseconds, e.g. : Calendar.getInstance().timeInMillis
    var feeling: Feeling,
    var sleepDuration: SleepDuration,
    var drinkAmount: DrinkAmount,
    var tasks: List<Task>
) : Identifiable  {
    companion object {

        fun create(id: Int, date: Long, feeling: Feeling,
                   sleepDuration: SleepDuration, drinkAmount: DrinkAmount,
                   tasks: List<Task>): DailyLog {
            return DailyLog(id, date, feeling, sleepDuration, drinkAmount, tasks)
        }

        fun getSampleLogs(): List<DailyLog> {
            val oneDayInMillis = 24 * 60 * 60 * 1000
            val todayInMillis = LocalDate.now().atStartOfDay()
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            Log.w("DAILYLOG", "Local Date Now:"
                    + dateFormat.format(System.currentTimeMillis())
            )

            return listOf(
                DailyLog(
                    id = 1,
                    date = todayInMillis - oneDayInMillis,
                    feeling = Feeling.HAPPY,
                    sleepDuration = SleepDuration.SIX_TO_EIGHT_HOURS,
                    drinkAmount = DrinkAmount.TWO_LITERS,
                    tasks = listOf(Task("Go for a walk", true))
                ),
                DailyLog(
                    id = 2,
                    date = todayInMillis - 2 * oneDayInMillis,
                    feeling = Feeling.GLOOMY,
                    sleepDuration = SleepDuration.SIX_TO_EIGHT_HOURS,
                    drinkAmount = DrinkAmount.TWO_LITERS,
                    tasks = listOf(
                        Task("Finish the assignment!", false),
                        Task("Do the lab!", true)
                    )
                )
            )
        }
    }

    fun getFormattedDate(): String{
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        return dateFormat.format(date)
    }

    override fun getIdentifier(): Int {
        return id;
    }
}