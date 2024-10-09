package nz.ac.canterbury.seng303.harmony.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import nz.ac.canterbury.seng303.harmony.models.*
import java.time.LocalDate

class DailyLogViewModel : ViewModel() {

    // A MutableStateFlow to store the list of DailyLogs
    private val _dailyLogs = MutableStateFlow<List<DailyLog>>(initialDailyLogs())
    val allLogs = _dailyLogs.asStateFlow() // Public immutable Flow

    // Function to add a new log
    fun addLog(newLog: DailyLog) {
        _dailyLogs.value = _dailyLogs.value + newLog
    }

    fun deleteLog(logId: Int) {
        _dailyLogs.value = _dailyLogs.value.filter { it.id != logId }
    }

    fun updateLog(updatedLog: DailyLog) {
        _dailyLogs.value = _dailyLogs.value.map { log ->
            if (log.id == updatedLog.id) updatedLog else log
        }
    }

    // Initializes the list with some sample logs
    private fun initialDailyLogs(): List<DailyLog> {
        return listOf(
            DailyLog(
                id = 1,
                date = LocalDate.now().minusDays(1),
                feeling = Feeling.HAPPY,
                sleepDuration = SleepDuration.SIX_TO_EIGHT_HOURS,
                drinkAmount = DrinkAmount.TWO_LITERS,
                tasks = listOf(Task("Go for a walk", true))
            )
        )
    }
}
