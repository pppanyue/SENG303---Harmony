package nz.ac.canterbury.seng303.harmony.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavController
import nz.ac.canterbury.seng303.harmony.components.Navigation
import nz.ac.canterbury.seng303.harmony.models.DailyLog
import nz.ac.canterbury.seng303.harmony.models.DrinkAmount
import nz.ac.canterbury.seng303.harmony.models.Feeling
import nz.ac.canterbury.seng303.harmony.models.SleepDuration
import nz.ac.canterbury.seng303.harmony.models.Task
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(navController: NavController) {
    var currentMonth by remember { mutableStateOf(LocalDate.now()) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) } // Track selected date
    var selectedLog by remember { mutableStateOf<DailyLog?>(null) } // Store the selected log

    val daysInMonth = currentMonth.lengthOfMonth()
    val firstDayOfMonth = currentMonth.withDayOfMonth(1)
    val startDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7 // Adjust for Sunday as 0

    // Function to retrieve a log for a specific date (replace with real data retrieval)
    fun getLogForDate(date: LocalDate): DailyLog? {
        // Mock log data for demonstration (replace with real data lookup)
        val mockLogs = mapOf(
            LocalDate.now().minusDays(1) to DailyLog.create(
                id = 1,
                date = LocalDate.now().minusDays(1),
                feeling = Feeling.HAPPY,
                sleepDuration = SleepDuration.SIX_TO_EIGHT_HOURS,
                drinkAmount = DrinkAmount.TWO_LITERS,
                tasks = listOf(
                    Task.create("Finish report", true),
                    Task.create("Go for a walk", false)
                )
            ),
            LocalDate.now() to DailyLog.create(
                id = 2,
                date = LocalDate.now(),
                feeling = Feeling.NEUTRAL,
                sleepDuration = SleepDuration.FOUR_TO_SIX_HOURS,
                drinkAmount = DrinkAmount.ONE_LITERS,
                tasks = listOf(
                    Task.create("Complete homework", false),
                    Task.create("Clean the house", true)
                )
            )
        )
        return mockLogs[date]
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Month Navigation Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                currentMonth = currentMonth.minus(1, ChronoUnit.MONTHS)
            }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Previous Month"
                )
            }

            Text(
                text = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                style = MaterialTheme.typography.titleLarge
            )

            IconButton(onClick = {
                currentMonth = currentMonth.plus(1, ChronoUnit.MONTHS)
            }) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Next Month"
                )
            }
        }

        // Weekday Labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            for (day in listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")) {
                Text(text = day, textAlign = TextAlign.Center)
            }
        }

        // Days of the Month
        Column {
            for (week in 0 until 6) {
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (day in 0 until 7) {
                        val dayOfMonth = week * 7 + day - startDayOfWeek + 1
                        if (dayOfMonth > 0 && dayOfMonth <= daysInMonth) {
                            val dateForBox = currentMonth.withDayOfMonth(dayOfMonth)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .size(50.dp)
                                    .padding(4.dp)
                                    .border(1.dp, MaterialTheme.colorScheme.onSurface, shape = RoundedCornerShape(8.dp))
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        selectedDate = dateForBox // Set selected date
                                        selectedLog = getLogForDate(dateForBox) // Retrieve the log for the selected date
                                    }
                                    .background(
                                        if (selectedDate == dateForBox)
                                            MaterialTheme.colorScheme.secondary
                                        else
                                            MaterialTheme.colorScheme.primaryContainer
                                    )
                                    .wrapContentSize(Alignment.Center)
                            ) {
                                Text(
                                    text = dayOfMonth.toString(),
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Display log corresponding to the selected date
        selectedDate?.let { date ->
            Text(
                text = "Selected Date: ${date.format(DateTimeFormatter.ofPattern("dd MMMM yyyy"))}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            selectedLog?.let { log ->
                // Display log information in a readable format
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .border(1.dp, MaterialTheme.colorScheme.onSurface, shape = RoundedCornerShape(8.dp))
                        .padding(16.dp)
                ) {
                    Text(text = "Feeling: ${log.feeling.emoji} ${log.feeling.name}", style = MaterialTheme.typography.bodyLarge)
                    Text(text = "Sleep Duration: ${log.sleepDuration.displayName}", style = MaterialTheme.typography.bodyLarge)
                    Text(text = "Water Intake: ${log.drinkAmount.displayName}", style = MaterialTheme.typography.bodyLarge)

                    if (log.tasks.isNotEmpty()) {
                        Text(text = "Tasks:", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 8.dp))
                        log.tasks.forEach { task ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = task.description, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = if (task.isDone) "Done" else "Not Done",
                                    color = if (task.isDone) Color.Green else Color.Red,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    } else {
                        Text(text = "No tasks for today.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } ?: run {
                Text(
                    text = "No log found for this date.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }

    // Bottom Navigation
    Navigation(navController = navController, 1)
}
