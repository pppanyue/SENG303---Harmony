package nz.ac.canterbury.seng303.harmony

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import nz.ac.canterbury.seng303.harmony.components.Navigation
import nz.ac.canterbury.seng303.harmony.screens.StartScreen
import nz.ac.canterbury.seng303.harmony.screens.CalendarScreen

import nz.ac.canterbury.seng303.harmony.ui.theme.HarmonyTheme


class MainActivity : ComponentActivity() {


    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            HarmonyTheme {
                val navController = rememberNavController()
                Scaffold {

                    Box(modifier = Modifier.padding(it)) {
                        // TODO: right now it leads straight to get started, but eventually if a
                        //  profile exists, then leads to the check in screen if the user has not
                        //  checked in for the day, or the home page if they have
                        NavHost(navController = navController, startDestination = "GetStarted") {
                            composable("GetStarted") {
                                StartScreen(navController = navController)
                            }

                            // TODO: register screen if profile storage is empty?

                            composable("Home") {
                                Home(navController = navController)
                            }
                            composable("Calendar"){
                                CalendarScreen(navController = navController)
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun Home(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text("This is content")
    }
    Navigation(navController = navController, 0)
}