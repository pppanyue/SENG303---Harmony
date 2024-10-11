package nz.ac.canterbury.seng303.harmony.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import nz.ac.canterbury.seng303.harmony.R
import nz.ac.canterbury.seng303.harmony.models.Task
import nz.ac.canterbury.seng303.harmony.viewmodel.CreateProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavController, createProfileFn: (String, Int, MutableList<Task>) -> Unit) {

    val createProfileViewModel: CreateProfileViewModel = viewModel()

    var sleepHours by rememberSaveable { mutableStateOf("") }
    var sleepMinutes by rememberSaveable { mutableStateOf("") }

    var name by rememberSaveable { mutableStateOf(createProfileViewModel.name.value) }
    var tasks by rememberSaveable { mutableStateOf(createProfileViewModel.targetTasks.value) }
    var nameError by rememberSaveable { mutableStateOf(createProfileViewModel.nameError.value) }
    var sleepError by rememberSaveable { mutableStateOf(createProfileViewModel.sleepError.value) }
    var tasksError by rememberSaveable { mutableStateOf(createProfileViewModel.tasksError.value) }

    fun handleSave() {
        val newNameError = name.isBlank()
        val newSleepInputError = ((sleepHours.isEmpty() || sleepMinutes.isEmpty()) ||
                sleepHours.toInt() !in 0..24 || sleepMinutes.toInt() !in 0..59)
        if(!newSleepInputError) {
            // unit: minutes
            val newSleepDuration = sleepHours.toInt() * 60 + sleepMinutes.toInt()
            val newSleepError =  sleepMinutes.toInt() >= 60 || newSleepDuration == 0

            val newTasksError = tasks.filter { it.description.isNotBlank() }.size < 2
            nameError = newNameError
            sleepError = newSleepError
            tasksError = newTasksError

            if (!newNameError && !newSleepError && !newTasksError) {
                createProfileFn(name, newSleepDuration, tasks.toMutableList())
                navController.navigate("Home")
            }
        } else {
            sleepError = true
        }

    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalAlignment = Alignment.Start // Align everything to the left
        ) {
            // Text logo
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.text_logo),
                    contentDescription = "Text Logo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 40.dp)
                        .aspectRatio(4.5f)
                        .align(Alignment.Top)
                )
            }
            Text(
                text = stringResource(id = R.string.reg_screen_commence_word),
                style = MaterialTheme.typography.displayMedium,
                color = Color.Black,
                modifier = Modifier
                    .padding(bottom = 16.dp)
            )

            // First name
            Text(
                text = stringResource(id = R.string.reg_screen_name_prompt),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Black,
                modifier = Modifier
                    .padding(bottom = 8.dp)
            )
            InputBox(
                input = name,
                onInputChange = { newName -> name = newName}
            )
            Text(
                text = if (nameError) stringResource(id = R.string.supply_name) else "",
                style = MaterialTheme.typography.labelMedium.copy(color = Color.Red),
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Sleep target
            Text(
                text = stringResource(id = R.string.reg_screen_sleep_hour_prompt),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Black,
                modifier = Modifier
                    .padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Hours input
                OutlinedTextField(
                    value = sleepHours,
                    onValueChange = { newValue: String -> sleepHours = newValue.filter { it.isDigit() } },
                    label = { Text(stringResource(id = R.string.hours)) },
                    modifier = Modifier
                        .weight(1f) // Weight to make both input fields equal in width
                        .padding(end = 8.dp), // Space between hours and minutes fields
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true, // Ensure single line input
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number) // Set number keyboard
                )

                // Minutes input
                OutlinedTextField(
                    value = sleepMinutes,
                    onValueChange = { newValue: String -> sleepMinutes = newValue.filter { it.isDigit() } },
                    label = { Text(stringResource(id = R.string.minutes)) },
                    modifier = Modifier
                        .weight(1f) // Weight to balance with hours input field
                        .padding(start = 8.dp), // Space between minutes and hours
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true, // Ensure single line input
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number) // Set number keyboard
                )
            }
            Text(
                text = if (sleepError) stringResource(id = R.string.valid_time) else "",
                style = MaterialTheme.typography.labelMedium.copy(color = Color.Red),
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Add tasks
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween // Space between text and button
            ) {
                Column {
                    Text(
                        text = stringResource(id = R.string.reg_screen_task_prompt),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Black,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.update_later),
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                Box(modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(40.dp))
                    .background(MaterialTheme.colorScheme.primary)) {
                    IconButton(
                        onClick = { tasks = tasks + Task.create("", false) },
                        modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Task",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(tasks.indices.toList()) { index ->
                    TaskField(
                        task = tasks[index],
                        onTaskChange = { newDescription: String ->
                            tasks = tasks.mapIndexed {taskIndex, task ->
                                if (index == taskIndex) {
                                    task.copy(description = newDescription)
                                } else {
                                    task
                                }
                            }
                        },
                        onRemoveTask = {
                            if (tasks.size > 2) {
                                tasks = tasks.toMutableList().apply { removeAt(index) }
                            }
                        },
                        canRemove = tasks.size > 2
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Text(
                text = if (tasksError) stringResource(id = R.string.two_valid_task) else "",
                style = MaterialTheme.typography.labelMedium.copy(color = Color.Red),
            )

            Button(
                onClick = {
                    handleSave()
                },
                shape = MaterialTheme.shapes.small.copy(CornerSize(8.dp)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 60.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    text = stringResource(id = R.string.lets_go),
                    color = Color.White
                )
            }

        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputBox(input: String, onInputChange: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Input Field
        OutlinedTextField(
            value = input,
            onValueChange = onInputChange,
            label = { Text(stringResource(id = R.string.enter_name)) },
            modifier = Modifier
                .weight(1f),
            shape = RoundedCornerShape(12.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskField(
    task: Task,
    onTaskChange: (String) -> Unit,
    onRemoveTask: () -> Unit,
    canRemove: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Minus Icon (always visible but disabled and gray if cannot remove)
        IconButton(
            onClick = {
                if (canRemove) onRemoveTask()
            },
            enabled = canRemove,  // Disabled when not allowed to remove
            modifier = Modifier.size(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Remove Answer",
                tint = if (canRemove) MaterialTheme.colorScheme.primary else Color.Gray // Gray when disabled
            )
        }

        OutlinedTextField(
            value = task.description,
            onValueChange = onTaskChange,
            label = { Text(stringResource(id = R.string.task)) },
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp),
            shape = RoundedCornerShape(12.dp),
        )
    }
}
