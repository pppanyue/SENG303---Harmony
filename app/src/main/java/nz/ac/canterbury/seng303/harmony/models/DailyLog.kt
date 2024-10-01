package nz.ac.canterbury.seng303.harmony.models

import java.time.LocalDate
import java.time.LocalDateTime

data class DailyLog(
    val id: Int, // identify the dailyLog in PersistentStorage
    val date: LocalDate, // log date or date with time
    // TODO: determine the type of the date
    val feeling: Feeling,
    val sleepDuration: SleepDuration,
    val drinkAmount: DrinkAmount,
    val tasks: List<Task>
) : Identifiable  {
    companion object {
        fun create(id: Int, date: LocalDate, feeling: Feeling,
                   sleepDuration: SleepDuration, drinkAmount: DrinkAmount,
                   tasks: List<Task>): DailyLog {
            return DailyLog(id, date, feeling, sleepDuration, drinkAmount, tasks)
        }
    }

    override fun getIdentifier(): Int {
        return id;
    }
}