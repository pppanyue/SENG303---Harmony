package nz.ac.canterbury.seng303.harmony

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import nz.ac.canterbury.seng303.harmony.screens.StartScreen
import nz.ac.canterbury.seng303.harmony.screens.CalendarScreen
import nz.ac.canterbury.seng303.harmony.screens.HomeScreen
import nz.ac.canterbury.seng303.harmony.screens.LogDayScreen
import nz.ac.canterbury.seng303.harmony.screens.ProfileScreen
import nz.ac.canterbury.seng303.harmony.screens.RegisterScreen
import org.koin.androidx.viewmodel.ext.android.viewModel as koinViewModel

import nz.ac.canterbury.seng303.harmony.ui.theme.HarmonyTheme
import nz.ac.canterbury.seng303.harmony.viewmodel.ProfileViewModel
import java.time.LocalDate


class MainActivity : ComponentActivity() {
    private val profileViewModel: ProfileViewModel by koinViewModel()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
                        }
                    }
                }
            }
        }
    }
}

