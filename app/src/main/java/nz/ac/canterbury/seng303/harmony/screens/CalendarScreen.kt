package nz.ac.canterbury.seng303.harmony.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.sharp.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavController
import nz.ac.canterbury.seng303.harmony.components.Navigation
import nz.ac.canterbury.seng303.harmony.models.DrinkAmount
import nz.ac.canterbury.seng303.harmony.viewmodel.DailyLogViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import nz.ac.canterbury.seng303.harmony.R
import nz.ac.canterbury.seng303.harmony.models.SleepDuration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(navController: NavController, dailyLogViewModel: DailyLogViewModel) {
    var currentMonth by remember { mutableStateOf(LocalDate.now()) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) } // Track selected date
    val allLogs by dailyLogViewModel.allLogs.collectAsState()

    val today = LocalDate.now()

    val daysInMonth = currentMonth.lengthOfMonth()
    val firstDayOfMonth = currentMonth.withDayOfMonth(1)
    val startDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7 // Adjust for Sunday as 0

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.background),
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
            for (day in listOf(
                R.string.week_abbr_sun,
                R.string.week_abbr_mon,
                R.string.week_abbr_tue,
                R.string.week_abbr_wed,
                R.string.week_abbr_thu,
                R.string.week_abbr_fri,
                R.string.week_abbr_sat
            )) {
                Text(text = stringResource(id = day), textAlign = TextAlign.Center)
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
                        if (dayOfMonth in 1..daysInMonth) {
                            val dateForBox = currentMonth.withDayOfMonth(dayOfMonth)

                            val borderColor = if (dateForBox == today) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .size(50.dp)
                                    .padding(4.dp)
                                    .border(1.dp, borderColor, shape = RoundedCornerShape(8.dp))
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        selectedDate = dateForBox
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


        selectedDate?.let { date ->


            val selectedLog = allLogs.find { it.date == dailyLogViewModel.convertLocalDateToLong(date) }

            selectedLog?.let { log ->
                // Display log information
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(330.dp)
                        .padding(8.dp)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.onSurface,
                            shape = RoundedCornerShape(8.dp)
                        )

                        .padding(16.dp)
                ) {
                    Text(
                        text = "${context.getString(R.string.selected_date)} ${date.format(DateTimeFormatter.ofPattern("dd MMMM yyyy"))}",
                        style = MaterialTheme.typography.bodyLarge)
                    Text(text = "${context.getString(R.string.feeling)} ${log.feeling.emoji} ${log.feeling.name}", style = MaterialTheme.typography.bodyLarge)
                    Text(text = "${context.getString(R.string.sleep_duration)} ${SleepDuration.getDisplayName(context, log.sleepDuration.value)}")
                    Text(text = "${context.getString(R.string.water_intake)} ${DrinkAmount.getDisplayName(context, log.drinkAmount.value)}")

                    if (log.tasks.isNotEmpty()) {
                        Text(text = "Tasks:", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 4.dp))
                        Column (
                            Modifier
                                .height(60.dp)
                                .verticalScroll(rememberScrollState())){
                            log.tasks.forEach { task ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = task.description, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = if (task.isDone) "Done" else "Not Done",
                                        color = if (task.isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    } else {
                        Text(text = stringResource(id = R.string.no_tasks_today_prompt), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
                    }
                    Spacer(modifier = Modifier
                        .height(130.dp)
                        .weight(1f))
                    // Delete button for the log
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            dailyLogViewModel.deleteLog(log.id)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error)
                    ) {
                        Text(text = stringResource(id = R.string.delete_log))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Update button for the existing log
                        Button(
                            onClick = { navController.navigate("LogDay/$date") },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.primary)
                        ) {
                            Text(text = stringResource(id = R.string.update_log))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        // share log button
                        IconButton(
                            onClick = {
                                selectedLog.let { log ->
                                    val formattedDate = log.getFormattedDate()

                                    val tasksInfo = log.tasks.joinToString("\n") { task ->
                                        "• ${task.description}: ${if (task.isDone) R.string.completed else R.string.in_completed}"
                                    }

                                    val shareString = """
                                        |${context.getString(R.string.daily_log)} $formattedDate
                                        |${context.getString(R.string.feeling)} ${log.feeling}
                                        |${context.getString(R.string.sleep_duration)} ${context.getString(log.sleepDuration.displayNameResId)}
                                        |${context.getString(R.string.water_intake)} ${context.getString(log.drinkAmount.displayNameResId)}
                                        |${context.getString(R.string.tasks)}
                                        |$tasksInfo
                                    """.trimMargin()

                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareString)
                                    }
                                    val sharePrompt = context.getString(R.string.share_prompt)
                                    val chooserIntent =
                                        Intent.createChooser(shareIntent, sharePrompt)
                                    context.startActivity(chooserIntent)
                                }

                            }
                        ) {
                            Icon(
                                modifier = Modifier.size(32.dp),
                                imageVector = Icons.Sharp.Share,
                                contentDescription = "Share"
                            )
                        }
                    }


                }
            } ?: run {
                // No log for selected date, show button to create a new log
                Text(
                    text = stringResource(id = R.string.no_log_found),
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = { navController.navigate("LogDay/$date") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.primary)
                ) {
                    Text(stringResource(id = R.string.log_button))
                }
            }
        } ?: run {
            Text(stringResource(id = R.string.no_date_select))
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Bottom Navigation
    Navigation(navController = navController, 1)
}