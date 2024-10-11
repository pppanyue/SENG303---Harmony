package nz.ac.canterbury.seng303.harmony.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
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
import androidx.navigation.Navigation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.harmony.R
import nz.ac.canterbury.seng303.harmony.viewmodel.DailyLogViewModel
import nz.ac.canterbury.seng303.harmony.viewmodel.ProfileViewModel
import kotlin.random.Random

@Composable
fun LogDayScreen(navController: NavController,
                 dailyLogViewModel: DailyLogViewModel,
                 profileViewModel: ProfileViewModel,
                 selectedDate: LocalDate? = null) {

    val context = LocalContext.current
    val currProfile by profileViewModel.profile.collectAsState()

    val logDate = selectedDate ?: LocalDate.now()

    LaunchedEffect(selectedDate) {
//        logDate = selectedDate ?: LocalDate.now()
        profileViewModel.profile.value?.let {
            dailyLogViewModel.loadLogByDate(dailyLogViewModel.convertLocalDateToLong(logDate), it.targetTasks)
        }
    }

    val currentLog by dailyLogViewModel.currentLog.collectAsState()

//    var taskList = currentLog?.tasks

    val allLogs by dailyLogViewModel.allLogs.collectAsState()

    val existingLog = allLogs.find { it.date == dailyLogViewModel.convertLocalDateToLong(logDate) }

//    var selectedFeeling = currentLog?.feeling
    val feelings = Feeling.values()

    var selectedSleepDurationIndex by rememberSaveable { mutableStateOf(SleepDuration.LESS_THAN_FOUR_HOURS.value) }
    val sleepDurations = SleepDuration.values()

    var selectedDrinkAmountIndex by rememberSaveable { mutableStateOf(DrinkAmount.ZERO_LITERS.value) }
    val drinkAmounts = DrinkAmount.values()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp).background(MaterialTheme.colorScheme.background),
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
                            dailyLogViewModel.currentLog.value = currentLog?.copy(feeling = feeling)
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (feeling == currentLog?.feeling) MaterialTheme.colorScheme.primary.copy(
                                    alpha = 0.2f
                                )
                                else Color.Transparent
                            )
                    ) {
                        Text(
                            text = feeling.emoji,
                            color = if (feeling == currentLog?.feeling) MaterialTheme.colorScheme.primary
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
            currentLog?.sleepDuration?.value?.let {
                Slider(
                    value = it.toFloat(),
                    onValueChange = { newValue ->

                        val newSleepDuration = SleepDuration.fromInt(newValue.toInt())
                        if (newSleepDuration != null) {
                            dailyLogViewModel.currentLog.value = currentLog?.copy(sleepDuration = newSleepDuration)
                        }
//                        currentLog!!.sleepDuration = SleepDuration.fromInt(newValue.toInt())!!
                    },
                    valueRange = 0f..(sleepDurations.size - 1).toFloat(),
                    steps = sleepDurations.size - 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }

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
            currentLog?.drinkAmount?.value?.toFloat()?.let {
                Slider(
                    value = it,
                    onValueChange = { newValue ->

                        val newDrinkAmount = DrinkAmount.fromInt(newValue.toInt())
                        if (newDrinkAmount != null) {
                            dailyLogViewModel.currentLog.value = currentLog?.copy(drinkAmount = newDrinkAmount)
                        }
        //                    selectedDrinkAmountIndex = newValue.toInt()
                    },
                    valueRange = 0f..(drinkAmounts.size - 1).toFloat(),
                    steps = drinkAmounts.size - 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }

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

        Text(text = "What did you get done?",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary)
        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            currentLog?.tasks?.indices?.let {
                items(it.toList()) { index ->
                    TaskFinishField(
                        task = currentLog?.tasks!![index],
                        isTaskSelected = currentLog?.tasks!![index].isDone, // Check if the task is selected
                        onTaskSelect = {
                            currentLog?.tasks!![index].isDone = !currentLog?.tasks!![index].isDone
                            currProfile?.targetTasks!![index].isDone = !currProfile?.targetTasks!![index].isDone
                        }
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
                    val updatedLog = currentLog?.let {
                        DailyLog.create(
                            // use allLogs.size + 1 could cause conflicts, if some previous logs deleted
                //                        id = existingLog?.id ?: allLogs.size + 1,
                            id = Random.nextInt(0, Int.MAX_VALUE),
                            date = dailyLogViewModel.convertLocalDateToLong(logDate), // Automatically uses the current date
                            feeling = it.feeling,
                            sleepDuration = sleepDurationEnum,
                            drinkAmount = drinkAmountEnum,
                            tasks = currentLog!!.tasks
                        )

                    }

                    // If there's an existing log, update it, otherwise add a new one
                    if (existingLog != null) {
                        currentLog?.let { dailyLogViewModel.updateLog(it) }
                        Toast
                            .makeText(context, "Log has been updated!", Toast.LENGTH_SHORT)
                            .show()
                    } else {
                        currentLog?.let { dailyLogViewModel.addLog(it) }
                        Toast
                            .makeText(context, "Log has been added!", Toast.LENGTH_SHORT)
                            .show()
                    }

                    // Update the profile object
                    currProfile?.let { prof ->
                        profileViewModel.updateProfile(prof.id, prof)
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
                modifier = Modifier
                    .padding(top = 8.dp)
                    .clickable {
                        Toast
                            .makeText(context, "Check-in postponed", Toast.LENGTH_SHORT)
                            .show()
                        navController.navigate("Home")
                    }
            )
        }
    }
}

// referred the UI of the TaskField in RegisterScreen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFinishField(
    task: Task,
    isTaskSelected: Boolean,
    onTaskSelect: (Boolean) -> Unit
) {

    var isSelected by rememberSaveable  { mutableStateOf(isTaskSelected) }

    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent // Change color based on selection

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .clickable {
                onTaskSelect(!isSelected)
                isSelected = !isSelected
            }
            .padding(8.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = task.description,
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp),
            style = MaterialTheme.typography.bodyLarge.copy(color = Color.Black),
        )

        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}