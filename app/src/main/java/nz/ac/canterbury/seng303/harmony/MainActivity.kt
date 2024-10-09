package nz.ac.canterbury.seng303.harmony

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import nz.ac.canterbury.seng303.harmony.screens.StartScreen
import nz.ac.canterbury.seng303.harmony.screens.CalendarScreen
import nz.ac.canterbury.seng303.harmony.screens.HomeScreen
import nz.ac.canterbury.seng303.harmony.screens.LogDayScreen
import nz.ac.canterbury.seng303.harmony.screens.NotificationSettingsScreen
import nz.ac.canterbury.seng303.harmony.screens.ProfileScreen
import nz.ac.canterbury.seng303.harmony.screens.RegisterScreen
import org.koin.androidx.viewmodel.ext.android.viewModel as koinViewModel

import nz.ac.canterbury.seng303.harmony.ui.theme.HarmonyTheme
import nz.ac.canterbury.seng303.harmony.viewmodel.SystemViewModel
import nz.ac.canterbury.seng303.harmony.viewmodel.ProfileViewModel
import java.time.LocalDate


class MainActivity : ComponentActivity() {
    private val profileViewModel: ProfileViewModel by koinViewModel()
    private val systemViewModel: SystemViewModel by koinViewModel()

    private lateinit var requestPermissionLauncher: ActivityResultLauncher<String>;

    // This method of implementing notifications requires API 33+
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createNotificationChannel();

        // Initialize the permission launcher
        requestPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            if (isGranted) {
                Toast.makeText(this, "Notification permission granted.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Notification permission denied.", Toast.LENGTH_SHORT).show()
            }
        }

        // launch permission request if necessary
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        // TODO: restore it and grant exact alarm permission, if exact alarm needed
//        // check if the app can schedule exact alarms
//        val alarmManager = getSystemService(AlarmManager::class.java)
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//            if (!alarmManager.canScheduleExactAlarms()) {
//
//                Toast.makeText(this, "You need to grant permission to schedule exact alarms.", Toast.LENGTH_SHORT).show()
//
//                // guide the user to the app settings
//                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
//                    data = Uri.fromParts("package", packageName, null)
//                }
//                startActivity(intent)
//            }
//        }

        // load default settings when launch the app first time
        systemViewModel.loadDefaultSettings()

        // load notification time from persistent storage
        systemViewModel.loadNotificationSetting()

        // this is temporary to check that if a profile exists, then it will load the home page instead
        profileViewModel.getProfile() // Updates the _profile

        setContent {
            HarmonyTheme {
                val navController = rememberNavController()
                val profile by profileViewModel.profile.collectAsState()

                // When the user's last logged in date was not today, then reset the tasks to not done
                if (profile != null) {
                    if (profile!!.lastLogin != LocalDate.now()) {
                        profile!!.targetTasks.forEach {
                            task -> if (task.isDone) task.isDone = false
                        }
                    }

                    profile!!.lastLogin = LocalDate.now()
                }

                // If a profile exists, it leads to the home page. Otherwise it leads to the Get Started screen
                val startDestination = if (profile == null) {
                    "GetStarted"
                } else {
                    "Home"
                }
                Scaffold {

                    Box(modifier = Modifier.padding(it)) {

                        NavHost(navController = navController, startDestination = startDestination) {
                            composable("GetStarted") {
                                StartScreen(navController = navController)
                            }

                            composable("Register") {
                                RegisterScreen(navController = navController,
                                    createProfileFn = {name, targetSleepDuration, tasks ->
                                        profileViewModel.createProfile(name, targetSleepDuration, tasks)
                                    },)
                            }

                            composable("Home") {
                                HomeScreen(navController = navController)
                            }
                            composable("Calendar"){
                                CalendarScreen(navController = navController)
                            }
                            composable("Profile"){
                                profile?.let { prof ->
                                    ProfileScreen(navController = navController,
                                        prof,
                                        profileViewModel
                                    )
                                }
                            }
                            composable("LogDay"){
                                LogDayScreen(navController = navController)
                            }
                            composable("NotificationSettings") {
                                NotificationSettingsScreen(
                                    navController = navController,
                                    systemViewModel = systemViewModel
//                                    showNotification = {context ->
//                                        notificationViewModel.showNotification(context)
//                                    },
//                                    setDailyNotification = {context ->
//                                        notificationViewModel.setDailyNotification(context)
//                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // create a notification channel. ref: https://developer.android.com/develop/ui/views/notifications/channels
    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            "daily_notifications",
            "Daily Notifications",
            NotificationManager.IMPORTANCE_HIGH // importance of the notification
        ).apply {
            description = "Receive daily task reminders."
        }
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }


}

