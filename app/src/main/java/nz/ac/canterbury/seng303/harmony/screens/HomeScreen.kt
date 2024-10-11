package nz.ac.canterbury.seng303.harmony.screens


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key.Companion.F
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import nz.ac.canterbury.seng303.harmony.R
import nz.ac.canterbury.seng303.harmony.components.Navigation
import nz.ac.canterbury.seng303.harmony.models.DailyLog
import nz.ac.canterbury.seng303.harmony.models.Profile
import nz.ac.canterbury.seng303.harmony.models.SleepDuration
import nz.ac.canterbury.seng303.harmony.viewmodel.DailyLogViewModel
import nz.ac.canterbury.seng303.harmony.viewmodel.ProfileViewModel
import java.time.LocalDate
import java.time.ZoneId
import kotlin.random.Random
import kotlin.text.Typography.quote



@Composable
fun HomeScreen(navController: NavController, profile: Profile, dailyLogViewModel: DailyLogViewModel) {

    val allLogs by dailyLogViewModel.allLogs.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top row with Welcome message and logo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column() {
                    // Welcome message
                Text(
                    text = stringResource(id = R.string.home_screen_greeting),
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Normal),
                    modifier = Modifier.padding(top = 8.dp, start = 8.dp)
                )
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 40.sp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp, start = 8.dp)
                )
            }

            // App logo
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "App Logo",
                modifier = Modifier
                    .size(64.dp) // Adjust the size based on the logo dimensions
                    .padding(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Log your day button
        Button(
            onClick = { navController.navigate("LogDay") },
            modifier = Modifier
                .align(Alignment.End)
                .padding(bottom = 4.dp)
        ) {
            Text(text = stringResource(id = R.string.log_your_day))
        }

        // Spacer between button and containers
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left container
            Box(
                modifier = Modifier
                    .weight(1.8f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                TasksBoxContent(profile, allLogs, dailyLogViewModel)
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Top right container
            Box(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                WaterBoxContent(allLogs)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bottom containers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Bottom left
            Box(
                modifier = Modifier
                    .weight(1.25f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                SleepBoxContext(profile, allLogs)
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Bottom right
            Box(
                modifier = Modifier
                    .weight(1.75f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                QuoteBoxContent()
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            Text(
                text = stringResource(id = R.string.home_screen_week_summary_prompt),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp),
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = stringResource(id = R.string.red_circle_explain),
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                color = MaterialTheme.colorScheme.onBackground
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally)
            ) {
                WeekFeelingDisplay(allLogs)
            }

        }
    }
    Navigation(navController = navController, 0)
}

fun waterDrunkPerWeek(dailyLogs: List<DailyLog>): Int {
    val today = LocalDate.now()
    val sevenDaysAgo = today.minusDays(7)

    // Filter the logs for the last 7 days
    val sevenDaysAgoMillis = sevenDaysAgo.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    // Filter the daily logs for the last seven days
    val lastSevenDaysLogs = dailyLogs.filter {
        it.date >= sevenDaysAgoMillis // Compare as milliseconds
    }

    // Sum the total amount of water drunk over the last week
    val totalWaterLiters = lastSevenDaysLogs.sumOf { log ->
        log.drinkAmount.value
    }
    return totalWaterLiters
}

@Composable
fun WaterBoxContent(allLogs: List<DailyLog>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
            .background(MaterialTheme.colorScheme.primaryContainer),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Stay hydrated",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )

        Text(
            text = "You drunk",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )

        Text(
            text = waterDrunkPerWeek(allLogs).toString(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )

        Text(
            text = "liters of water last week",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun TasksBoxContent(profile: Profile, allLogs: List<DailyLog>, dailyLogViewModel: DailyLogViewModel) {

    val today = LocalDate.now()
    val todaysLog = allLogs.find { it.date == dailyLogViewModel.convertLocalDateToLong(today) }

    var numCompleted = 0
    var quote = ""
    if (todaysLog != null) {
        numCompleted = todaysLog.tasks.count { it.isDone }
        quote = when {
            numCompleted == 0 -> "The first step is often the hardest"
            numCompleted > 0 && numCompleted < todaysLog.tasks.size -> "Keep going!"
            numCompleted == todaysLog.tasks.size -> "You did it!"
            else -> ""
        }
    }


   Column(
       modifier = Modifier
           .fillMaxSize()
           .padding(8.dp)
           .background(MaterialTheme.colorScheme.primary),
       verticalArrangement = Arrangement.SpaceBetween,
       horizontalAlignment = Alignment.CenterHorizontally
   ) {
       Text(
           text = profile.name + stringResource(id = R.string.have_completed),
           style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
           color = MaterialTheme.colorScheme.onPrimary
       )

       Text(
           text = numCompleted.toString(),
           style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black),
           color = MaterialTheme.colorScheme.onPrimary
       )

       Text(
           text = stringResource(id = R.string.task_num_prompt1) + " " + profile.targetTasks.size + " " + stringResource(id = R.string.task_num_prompt2),
           style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
           color = MaterialTheme.colorScheme.onPrimary
       )

       Spacer(modifier = Modifier.height(8.dp))

       Text(
           text = quote,
           style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic),
           color = MaterialTheme.colorScheme.onPrimary
       )
   }
}

fun isAboveTarget(sleepDuration: SleepDuration, targetSleepDuration: Int): Boolean {
    return when (sleepDuration) {
        SleepDuration.LESS_THAN_FOUR_HOURS -> targetSleepDuration < (4.0 * 60)
        SleepDuration.FOUR_TO_SIX_HOURS -> targetSleepDuration < (6.0 * 60)
        SleepDuration.SIX_TO_EIGHT_HOURS -> targetSleepDuration <= (6.0 * 60)
        SleepDuration.MORE_THAN_EIGHT_HOURS -> true
    }
}

fun sleepDurationAboveTarget(dailyLogs: List<DailyLog>, profile: Profile): Int {
    // Get today's date and calculate the date 7 days ago
    val today = LocalDate.now()
    val sevenDaysAgo = today.minusDays(7)

    // Filter the logs for the last 7 days
    val sevenDaysAgoMillis = sevenDaysAgo.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    // Filter the daily logs for the last seven days
    val lastSevenDaysLogs = dailyLogs.filter {
        it.date >= sevenDaysAgoMillis // Compare as milliseconds
    }
    // Count the number of times the logged sleep duration was greater than the target
    val countAboveTarget = lastSevenDaysLogs.count { log -> isAboveTarget(log.sleepDuration, profile.targetSleepDuration) }

    return countAboveTarget
}

@Composable
fun SleepBoxContext(profile: Profile, allLogs: List<DailyLog>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
            .background(MaterialTheme.colorScheme.primaryContainer),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(id = R.string.home_screen_sleep_prompt),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )

        Text(
            text = stringResource(id = R.string.home_screen_reach_goal),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )

        Text(
            text = sleepDurationAboveTarget(allLogs, profile).toString(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )

        Text(
            text = stringResource(id = R.string.home_screen_sleep_last_week),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun QuoteBoxContent() {

    val context = LocalContext.current
    val quotes = context.resources.getStringArray(R.array.quotes).toList()
    val randomQuote = remember { quotes[Random.nextInt(quotes.size)] }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
            .background(MaterialTheme.colorScheme.primary)
    ) {
        // Top right quote mark
        Text(
            text = "“",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 4.dp, start = 4.dp)
                .size(32.dp)
            ,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary,
        )

        // Main quote text, centered in the Box
        Text(
            text = randomQuote,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center) // Center the text within the Box
                .padding(horizontal = 8.dp) // Optional horizontal padding
        )

        // Bottom left quote mark
        Text(
            text = "”",
            modifier = Modifier
                .align(Alignment.BottomEnd) // Positions at the bottom start
                .padding(top = 4.dp) // Adjust padding as needed
                .size(24.dp) // Ensures a fixed size for better positioning
            ,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary,
        )
    }
}

@Composable
fun WeekFeelingDisplay(dailyLogs: List<DailyLog>) {
    val today = LocalDate.now()
    val lastSevenDays = (0..6).map { today.minusDays(it.toLong()) }.reversed()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (day in lastSevenDays) {
            val logForDay = dailyLogs.find {
                it.date == day.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                if(day.isEqual(today)) {
                    if (logForDay != null) {
                        Text(text = logForDay.feeling.emoji, style = MaterialTheme.typography.bodyLarge)
                    } else {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }

                    Text(
                        text = day.dayOfWeek.name.take(3),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = day.dayOfMonth.toString(),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Black
                    )
                } else {
                    if (logForDay != null) {
                        Text(text = logForDay.feeling.emoji, style = MaterialTheme.typography.bodyLarge)
                    } else {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }

                    Text(
                        text = day.dayOfWeek.name.take(3),
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = day.dayOfMonth.toString(),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

