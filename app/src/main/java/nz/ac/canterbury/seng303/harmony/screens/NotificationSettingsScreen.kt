package nz.ac.canterbury.seng303.harmony.screens

import android.app.TimePickerDialog
import android.os.Build
import androidx.compose.material3.Button
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import nz.ac.canterbury.seng303.harmony.R
import nz.ac.canterbury.seng303.harmony.components.Navigation
import nz.ac.canterbury.seng303.harmony.util.Notification
import nz.ac.canterbury.seng303.harmony.viewmodel.SystemViewModel

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen(
    navController: NavController,
    systemViewModel: SystemViewModel
) {

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        systemViewModel.loadNotificationSetting()
    }

    // similar style with the profile Screen
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.background)
    ){
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row (
                modifier = Modifier.fillMaxWidth()
            ){
                Column(
                    modifier = Modifier.weight(1f)
                ){
                    Text(
                        text = stringResource(id = R.string.notification),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.inapplogo),
                        contentDescription = "App Logo",
                        modifier = Modifier.size(60.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.notification_setting_screen_toggle_prompt),

                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Switch(
                    checked = systemViewModel.isNotificationEnable,
                    onCheckedChange = { isChecked ->
                        systemViewModel.updateNotificationStatus(isChecked)
                        if (systemViewModel.isNotificationEnable) {
                            systemViewModel.setDailyNotification(context)
                        } else {
                            systemViewModel.cancelDailyNotification(context)
                        }
                    }
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.notification_setting_screen_check_in_Prompt),

                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Box(
                    modifier = Modifier
                        .padding(start = 16.dp)
                ) {

                    TimePickerDialog(
                        selectedHour = systemViewModel.notificationTimeHour,
                        selectedMinute = systemViewModel.notificationTimeMinute,
                        onTimeSet = { hour, minute ->
                            systemViewModel.updateNotificationTime(hour, minute)
                            if (systemViewModel.isNotificationEnable){
                                systemViewModel.setDailyNotification(context)
                            }
                            Toast.makeText(context, "${R.string.notification_set_time} ${String.format("%02d:%02d", hour, minute)}", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
            ) {
                Button(
                    onClick = {
                        Notification.showNotification(context)
                    }
                ) {
                    Text(text = stringResource(id = R.string.notification_test))
                }
            }

        }
    }
    Navigation(navController = navController, 3)

}


@Composable
fun TimePickerDialog(selectedHour: Int, selectedMinute: Int, onTimeSet: (hour: Int, minute: Int) -> Unit) {
    val context = LocalContext.current
    var timePickerDialog by rememberSaveable { mutableStateOf<TimePickerDialog?>(null) }

    // time picker button
    Button(
        onClick = {
            TimePickerDialog(context, { _, hour, minute ->
                onTimeSet(hour, minute)
            }, selectedHour, selectedMinute, true).show()
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)
    ) {
        Text(
            text = String.format("%02d:%02d", selectedHour, selectedMinute),
            fontSize = 24.sp,
            color = Color.Black
        )
    }


}