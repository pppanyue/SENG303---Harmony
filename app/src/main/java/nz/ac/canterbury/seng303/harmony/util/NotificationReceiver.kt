package nz.ac.canterbury.seng303.harmony.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import nz.ac.canterbury.seng303.harmony.viewmodel.SystemViewModel

class NotificationReceiver : BroadcastReceiver() {
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onReceive(context: Context, intent: Intent) {
        Log.i("NOTIFICATION_RECEIVER", "BroadcastReceiver triggered")
        Notification.showNotification(context)
        // Reschedule the alarm for the same time the next day
        rescheduleAlarm(context)
    }

    // alarm to repeat every day
    private fun rescheduleAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            action = "n.ACTION_ALARM"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // get the next trigger time, may not accurate?
        val nextTriggerTime = System.currentTimeMillis() + AlarmManager.INTERVAL_DAY

        // schedule the alarm for the next day at the same time
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            nextTriggerTime,
            pendingIntent
        )

        Log.i("NOTIFICATION_RECEIVER", "Next alarm rescheduled for: $nextTriggerTime")
    }
}

