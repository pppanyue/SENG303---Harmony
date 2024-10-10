package nz.ac.canterbury.seng303.harmony.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModel
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.harmony.R
import nz.ac.canterbury.seng303.harmony.datastore.Storage
import nz.ac.canterbury.seng303.harmony.models.AppSetting
import nz.ac.canterbury.seng303.harmony.models.DailyLog
import nz.ac.canterbury.seng303.harmony.util.NotificationReceiver
import java.text.SimpleDateFormat
import java.util.*


class SystemViewModel(private val appSettingsStorage: Storage<AppSetting>, private val dailyLogStorage: Storage<DailyLog>): ViewModel() {

    var notificationTimeHour by mutableStateOf(0)
    var notificationTimeMinute by mutableStateOf(0)
    var isNotificationEnable by mutableStateOf(false)

    private val _appSettings = MutableStateFlow<List<AppSetting>>(emptyList())
    val appSettings: StateFlow<List<AppSetting>> get() = _appSettings

    fun loadNotificationSetting() = viewModelScope.launch {
        // id of DailyNotificationTime is 1 in AppSetting(by default)
        val appSetting = appSettingsStorage.get { it.getIdentifier() == 1 }.first()
        updateNotificationTime(appSetting.value[0].toInt(), appSetting.value[1].toInt())
        updateNotificationStatus(appSetting.enable)
        Log.i("SYSTEM_VIEWMODEL", "Notify time has been loaded: ${appSetting.value[0].toInt()}" +
                ":${appSetting.value[1].toInt()}")
    }

    fun updateNotificationTime(newHour: Int, newMinute: Int)  = viewModelScope.launch {
        notificationTimeHour = newHour
        notificationTimeMinute = newMinute
        Log.i("SYSTEM_VIEWMODEL", "Notification Setting has been updated: ${newHour}:${newMinute}")
        storageNotificationSetting()
    }

    fun updateNotificationStatus(isEnable: Boolean)  = viewModelScope.launch {
        isNotificationEnable = isEnable
        Log.i("SYSTEM_VIEWMODEL", "Notification Setting has been updated: $isEnable")
        storageNotificationSetting()

    }

    private fun storageNotificationSetting()  = viewModelScope.launch {
        val updatedAppSetting = AppSetting(
            1,
            "DailyNotificationTime",
            isNotificationEnable,
            listOf(notificationTimeHour.toString(), notificationTimeMinute.toString())
        )
        appSettingsStorage.edit(1, updatedAppSetting)
            .catch { Log.e("SYSTEM_VIEWMODEL", "Could not update notification setting") }
            .collect { Log.i("SYSTEM_VIEWMODEL", "Notification Setting has been storage.") }
    }

    fun updateAppSettings(id: Int, settingName: String, enable: Boolean, value: List<String>) = viewModelScope.launch {
        val updatedSetting = AppSetting(
            id = id,
            settingName = settingName,
            enable = enable,
            value = value
        )
        appSettingsStorage.edit(id, updatedSetting)
            .catch { Log.e("SYSTEM_VIEWMODEL", "Could not update appSetting.") }
            .collect {}
        appSettingsStorage.getAll()
            .catch { Log.e("SYSTEM_VIEWMODEL", it.toString()) }
            .collect { _appSettings.emit(it) }
    }

    // load default settings when launch the app first time
    fun loadDefaultSettings() = viewModelScope.launch {
        val currentSetting = appSettingsStorage.getAll().first()
        if (currentSetting.isEmpty()) {
            Log.d("SYSTEM_VIEWMODEL", "Inserting default settings...")
            appSettingsStorage.insertAll(AppSetting.getDefaultSettings())
                .catch { exception ->
                    Log.w("SYSTEM_VIEWMODEL", "Could not insert default settings: ${exception.message}", exception)
                }
                .collect {
                    Log.d("SYSTEM_VIEWMODEL", "Default settings inserted successfully")
                    _appSettings.emit(AppSetting.getDefaultSettings())
                }

            // insert sample logs on the first launch
            Log.d("SYSTEM_VIEWMODEL", "Inserting sample daily logs...")
            dailyLogStorage.insertAll(DailyLog.getSampleLogs())
                .catch { Log.e("SYSTEM_VIEWMODEL", it.toString()) }
                .collect {
                    Log.d("SYSTEM_VIEWMODEL", "Default logs inserted successfully")
                    // Check if logs are inserted after settings
                    val logs = dailyLogStorage.getAll().first()
                    Log.i("SYSTEM_VIEWMODEL", "Logs after insertion: $logs")
                }
        }
    }


    fun setDailyNotification(context: Context) {
        // check permission
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(context, "Notification permission is not granted", Toast.LENGTH_SHORT).show()
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            action = "n.ACTION_ALARM"
        }
        val pendingIntent = PendingIntent.getBroadcast(context, 0, intent
            , PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, notificationTimeHour)
            set(Calendar.MINUTE, notificationTimeMinute)
            set(Calendar.SECOND, 0)
            // if the time is in the past, schedule it for tomorrow
            if (timeInMillis < System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

        Log.i("SYSTEM_VIEWMODEL", "Calendar set time: ${dateFormat.format(calendar.timeInMillis)}, ${calendar.timeInMillis}")
        Log.i("SYSTEM_VIEWMODEL", "System current time: ${dateFormat.format(System.currentTimeMillis())}, ${System.currentTimeMillis()}")
        Log.i("SYSTEM_VIEWMODEL", "Alarm set for: ${calendar.time}")


        // This alarm cannot sound at the very exact time due to battery management issues.
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
        // TODO: restore it, grant exact alarm permission and modify NotificationReceiver, if exact alarm needed
//        alarmManager.setExact(
//            AlarmManager.RTC_WAKEUP,
//            calendar.timeInMillis,
//            pendingIntent
//        )

        Log.i("SYSTEM_VIEWMODEL", "The daily alarm has been set: " +
                "${String.format("%02d:%02d", notificationTimeHour, notificationTimeMinute)}")
    }

    fun cancelDailyNotification(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            action = "n.ACTION_ALARM"
        }

        val pendingIntent = PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        alarmManager.cancel(pendingIntent)

        Log.i("SYSTEM_VIEWMODEL", "The daily alarm has been canceled.")
    }

}