package nz.ac.canterbury.seng303.harmony.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import nz.ac.canterbury.seng303.harmony.models.*
import java.time.LocalDate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.harmony.R
import nz.ac.canterbury.seng303.harmony.viewmodel.DailyLogViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogDayScreen(navController: NavController,
                 dailyLogViewModel: DailyLogViewModel,
                 selectedDate: LocalDate? = null) {

    val context = LocalContext.current

    val logDate = selectedDate ?: LocalDate.now()
    var taskList by remember { mutableStateOf(emptyList<Task>()) }

    val allLogs by dailyLogViewModel.allLogs.collectAsState()

    val existingLog = allLogs.find { it.date == dailyLogViewModel.convertLocalDateToLong(logDate) }

    var selectedFeeling by rememberSaveable { mutableStateOf(Feeling.HAPPY) }
    val feelings = Feeling.values()

    var selectedSleepDurationIndex by rememberSaveable { mutableStateOf(SleepDuration.LESS_THAN_FOUR_HOURS.value) }
    val sleepDurations = SleepDuration.values()

    var selectedDrinkAmountIndex by rememberSaveable { mutableStateOf(DrinkAmount.ZERO_LITERS.value) }
    val drinkAmounts = DrinkAmount.values()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row (
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ){
            Text(
                text = "Check In",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Image(
                painter = painterResource(id = R.drawable.inapplogo),
                contentDescription = "App Logo",
                modifier = Modifier.size(60.dp)
            )
        }

        Text(text = "How do you feel today?",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            feelings.forEach { feeling ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(
                        onClick = {
                            selectedFeeling = feeling
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (feeling == selectedFeeling) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                else Color.Transparent
                            )
                    ) {
                        Text(
                            text = feeling.emoji,
                            color = if (feeling == selectedFeeling) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Text(
                        text = feeling.name,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Text(text = "How many hours did you sleep?",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary)

        Column(modifier = Modifier.fillMaxWidth()) {
            Slider(
                value = selectedSleepDurationIndex.toFloat(),
                onValueChange = { newValue ->
                    selectedSleepDurationIndex = newValue.toInt()
                },
                valueRange = 0f..(sleepDurations.size - 1).toFloat(),
                steps = sleepDurations.size - 2,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                sleepDurations.forEach { duration ->
                    Text(
                        text = when (duration) {
                            SleepDuration.LESS_THAN_FOUR_HOURS -> "< 4 hours"
                            SleepDuration.FOUR_TO_SIX_HOURS -> "4-6 hours"
                            SleepDuration.SIX_TO_EIGHT_HOURS -> "6-8 hours"
                            SleepDuration.MORE_THAN_EIGHT_HOURS -> "8+ hours"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Text(text = "How much water did you drink?",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary)

        Column(modifier = Modifier.fillMaxWidth()) {
            Slider(
                value = selectedDrinkAmountIndex.toFloat(),
                onValueChange = { newValue ->
                    selectedDrinkAmountIndex = newValue.toInt()
                },
                valueRange = 0f..(drinkAmounts.size - 1).toFloat(),
                steps = drinkAmounts.size - 2,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                drinkAmounts.forEach { amount ->
                    Text(
                        text = when (amount) {
                            DrinkAmount.ZERO_LITERS -> "0mL"
                            DrinkAmount.ONE_LITERS -> "1000mL"
                            DrinkAmount.TWO_LITERS -> "2000mL"
                            DrinkAmount.MORE_THAN_THREE_LITERS -> "3000mL+"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // "Continue" Button
            Button(
                onClick = {
                    val sleepDurationEnum = sleepDurations[selectedSleepDurationIndex]
                    val drinkAmountEnum = drinkAmounts[selectedDrinkAmountIndex]

                    // Create DailyLog object
                    val updatedLog = DailyLog.create(
                        id = existingLog?.id ?: allLogs.size + 1,
                        date = dailyLogViewModel.convertLocalDateToLong(logDate), // Automatically uses the current date
                        feeling = selectedFeeling,
                        sleepDuration = sleepDurationEnum,
                        drinkAmount = drinkAmountEnum,
                        tasks = taskList
                    )

                    // If there's an existing log, update it, otherwise add a new one
                    if (existingLog != null) {
                        dailyLogViewModel.updateLog(updatedLog)
                    } else {
                        dailyLogViewModel.addLog(updatedLog)
                    }

                    navController.popBackStack() // Navigate back after saving or updating
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (existingLog != null) "Update Log" else "Save Log")
            }


            // "Do it later" clickable text
            Text(
                text = "Do it later",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.secondary
                ),
                modifier = Modifier.padding(top = 8.dp).clickable {
                    Toast.makeText(context, "Check-in postponed", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                }
            )
        }
    }
}
