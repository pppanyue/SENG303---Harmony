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
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import nz.ac.canterbury.seng303.harmony.screens.StartScreen
import nz.ac.canterbury.seng303.harmony.screens.CalendarScreen
import nz.ac.canterbury.seng303.harmony.screens.HomeScreen
import nz.ac.canterbury.seng303.harmony.screens.LogDayScreen
import nz.ac.canterbury.seng303.harmony.screens.NotificationSettingsScreen
import nz.ac.canterbury.seng303.harmony.screens.ProfileScreen
import nz.ac.canterbury.seng303.harmony.screens.RegisterScreen
import org.koin.androidx.viewmodel.ext.android.viewModel as koinViewModel

import nz.ac.canterbury.seng303.harmony.ui.theme.HarmonyTheme
import nz.ac.canterbury.seng303.harmony.viewmodel.DailyLogViewModel
import nz.ac.canterbury.seng303.harmony.viewmodel.SystemViewModel
import nz.ac.canterbury.seng303.harmony.viewmodel.ProfileViewModel
import java.time.LocalDate


class MainActivity : ComponentActivity() {
    private val profileViewModel: ProfileViewModel by koinViewModel()
    private val systemViewModel: SystemViewModel by koinViewModel()
    private val dailyLogViewModel: DailyLogViewModel by koinViewModel()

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
            != PackageManager.PERMISSION_GRANTED
        ) {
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

        // load logs to dailyLogViewModel when launch
        dailyLogViewModel.getLogs()

        // this is temporary to check that if a profile exists, then it will load the home page instead
        profileViewModel.getProfile() // Updates the _profile


        setContent {
            HarmonyTheme {
                val navController = rememberNavController()
                val profile by profileViewModel.profile.collectAsState()
                val allLogs by dailyLogViewModel.allLogs.collectAsState(initial = emptyList())
                val today = LocalDate.now()

                var isLoading by remember { mutableStateOf(profile != null) }

                // When the user's last logged in date was not today, then reset the tasks to not done
                if (profile != null) {
                    if (profile!!.lastLogin != LocalDate.now()) {
                        profile!!.targetTasks.forEach { task ->
                            if (task.isDone) task.isDone = false
                        }
                    }

                    profile!!.lastLogin = LocalDate.now()
                }

                LaunchedEffect(profile, allLogs) {
                    if (profile != null && allLogs.isNotEmpty()) {
                        isLoading = false
                    }
                }


                val logForTodayExists =
                    allLogs.any { it.date == dailyLogViewModel.convertLocalDateToLong(today) }

                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    // Determine start destination
                    val startDestination = when {
                        profile == null -> "GetStarted" // No profile exists, navigate to the registration process
                        !logForTodayExists -> "LogDay" // Profile exists, but no log for today
                        else -> "Home" // Profile exists and log for today exists
                    }
                    Scaffold {

                        Box(modifier = Modifier.padding(it)) {

                            NavHost(
                                navController = navController,
                                startDestination = startDestination
                            ) {
                                composable("GetStarted") {
                                    StartScreen(navController = navController)
                                }

                                composable("Register") {
                                    RegisterScreen(
                                        navController = navController,
                                        createProfileFn = { name, targetSleepDuration, tasks ->
                                            profileViewModel.createProfile(
                                                name,
                                                targetSleepDuration,
                                                tasks
                                            )
                                        },
                                    )
                                }

                                composable("Home") {
                                    profile?.let { prof ->
                                        HomeScreen(navController = navController, profile = prof, dailyLogViewModel = dailyLogViewModel)
                                    }
                                }
                                composable("Calendar") {
                                    CalendarScreen(
                                        navController = navController,
                                        dailyLogViewModel = dailyLogViewModel
                                    )
                                }
                                composable("Profile") {
                                    profile?.let { prof ->
                                        ProfileScreen(
                                            navController = navController,
                                            prof,
                                            profileViewModel
                                        )
                                    }
                                }
                                composable(
                                    "LogDay/{selectedDate}",
                                    arguments = listOf(navArgument("selectedDate") {
                                        type = NavType.StringType // Pass date as string
                                    })
                                ) { backStackEntry ->
                                    // Convert the string date back to LocalDate
                                    val date =
                                        LocalDate.parse(backStackEntry.arguments?.getString("selectedDate"))
                                    LogDayScreen(
                                        navController = navController,
                                        dailyLogViewModel = dailyLogViewModel,
                                        profileViewModel = profileViewModel,
                                        selectedDate = date
                                    )
                                }
                                composable("LogDay") {
                                    // Log for today's date if no date is passed
                                    LogDayScreen(
                                        navController = navController,
                                        dailyLogViewModel = dailyLogViewModel,
                                        profileViewModel = profileViewModel
                                    )
                                }
                                composable("NotificationSettings") {
                                    NotificationSettingsScreen(
                                        navController = navController,
                                        systemViewModel = systemViewModel
                                    )
                                }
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

