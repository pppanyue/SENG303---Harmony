package nz.ac.canterbury.seng303.harmony.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.harmony.datastore.Storage
import nz.ac.canterbury.seng303.harmony.models.*
import java.time.LocalDate
import java.time.ZoneId
import kotlin.random.Random

class DailyLogViewModel(private val dailyLogStorage: Storage<DailyLog>) : ViewModel() {

    // A MutableStateFlow to store the list of DailyLogs
    private val _dailyLogs = MutableStateFlow<List<DailyLog>>(emptyList())
    //    val allLogs: StateFlow<List<DailyLog>> = _dailyLogs.asStateFlow() // Public immutable Flow
    val allLogs: StateFlow<List<DailyLog>> get() = _dailyLogs// Public immutable Flow

    var currentLog = MutableStateFlow<DailyLog?>(null)

    fun loadLogByDate(date: Long, currentTask: List<Task>) = viewModelScope.launch {
        currentLog.value = dailyLogStorage.get { it.date == date }.firstOrNull()
        if (currentLog.value == null) {
            currentLog.value = DailyLog(
                Random.nextInt(0, Int.MAX_VALUE),
                date = date,
                feeling = Feeling.HAPPY,
                sleepDuration = SleepDuration.LESS_THAN_FOUR_HOURS,
                drinkAmount = DrinkAmount.ZERO_LITERS,
                tasks = currentTask
            )
        }
    }

    fun updateCurrentLog(log: DailyLog) {
        currentLog.value = log
    }

    fun getLogs() = viewModelScope.launch {
        dailyLogStorage.getAll()
            .catch { Log.e("DAILYLOG_VIEWMODEL", it.toString()) }
            .collect {
                Log.i("DAILYLOG_VIEWMODEL", "Daily logs loaded.")
                Log.i("DAILYLOG_VIEWMODEL", allLogs.value.toString())
                _dailyLogs.emit(it)
            }

    }

    // Function to add a new log
    fun addLog(newLog: DailyLog) = viewModelScope.launch {
        _dailyLogs.value += newLog
        dailyLogStorage.insert(newLog)
            .catch { Log.e("DAILYLOG_VIEWMODEL", it.toString()) }
            .collect { Log.i("DAILYLOG_VIEWMODEL", "Daily log added: ${newLog.getFormattedDate()}") }
    }

    fun deleteLog(logId: Int) = viewModelScope.launch {
        _dailyLogs.value = _dailyLogs.value.filter { it.id != logId }
        dailyLogStorage.delete(logId)
            .catch { Log.e("DAILYLOG_VIEWMODEL", it.toString()) }
            .collect {Log.i("DAILYLOG_VIEWMODEL", "Daily log deleted: id:${logId}")}
    }

    fun updateLog(updatedLog: DailyLog) = viewModelScope.launch  {
        _dailyLogs.value = _dailyLogs.value.map { log ->
            if (log.id == updatedLog.id) {
                dailyLogStorage.edit(log.id, updatedLog)
                    .catch { Log.e("DAILYLOG_VIEWMODEL", it.toString()) }
                    .collect {Log.i("DAILYLOG_VIEWMODEL", "Daily log updated: ${log.getFormattedDate()}")}
                updatedLog
            } else log
        }
    }

    // convert date to milliseconds
    fun convertLocalDateToLong(date: LocalDate): Long{
        // Convert LocalDate to LocalDateTime at start of the day
        val localDateTime = date.atStartOfDay()

        // Convert LocalDateTime to Instant in the system's default time zone
        val instant = localDateTime.atZone(ZoneId.systemDefault()).toInstant()

        // Return the milliseconds since epoch
        return instant.toEpochMilli()
    }

}
