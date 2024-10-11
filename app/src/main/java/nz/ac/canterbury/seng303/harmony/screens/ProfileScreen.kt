package nz.ac.canterbury.seng303.harmony.screens

import android.app.AlertDialog
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import nz.ac.canterbury.seng303.harmony.R
import nz.ac.canterbury.seng303.harmony.components.Navigation
import nz.ac.canterbury.seng303.harmony.models.Profile
import nz.ac.canterbury.seng303.harmony.models.Task
import nz.ac.canterbury.seng303.harmony.ui.theme.*
import nz.ac.canterbury.seng303.harmony.viewmodel.ProfileViewModel


@Composable
fun ProfileScreen(navController: NavController, profile: Profile, profileViewModel: ProfileViewModel) {
    var expandedTask by remember { mutableStateOf<Task?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var taskDescription by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // Welcome message
                    Text(
                        text = profile.name + ",",
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 40.sp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(id = R.string.profile_screen_adjust_prompt),
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Normal),
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }

                Column {
                    Image(painter = painterResource(id = R.drawable.inapplogo),
                        contentDescription = "Start Screen Image",
                        modifier = Modifier
                            .size(60.dp)
                    )
                }
            }
            Text(
                modifier = Modifier
                    .padding(top = 50.dp, bottom = 8.dp),
                text = stringResource(id = R.string.profile_screen_todo_title),
                style = MaterialTheme.typography.titleLarge,
                color = Rose,
            )
            Box(
                modifier = Modifier
                    .background(color = MaterialTheme.colorScheme.primaryContainer)
                    .fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    if (profile.targetTasks.isEmpty()) {
                        Text(
                            modifier = Modifier
                                .padding(top = 8.dp, bottom = 8.dp),
                            text = stringResource(id = R.string.profile_screen_no_todos),
                            style = MaterialTheme.typography.bodyLarge,
                            color = Black,
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                        ) {
                        items(profile.targetTasks) { task ->
                            TaskItem(
                                navController = navController,
                                task = task,
                                profileViewModel = profileViewModel,
                                profile = profile,
                                isExpanded = task == expandedTask,
                                onExpandedChange = { currentTask ->
                                    expandedTask =
                                        if (expandedTask == currentTask) null else currentTask
                                }
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp)
                                    .height(2.dp)
                                    .border(BorderStroke(3.dp, MaterialTheme.colorScheme.secondary))
                                )
                            }
                        }

                    }
                    Box(
                        contentAlignment = Alignment.BottomEnd,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                taskDescription = ""
                                showDialog = true
                            },
                            modifier = Modifier.padding(8.dp),
                            shape = MaterialTheme.shapes.small.copy(CornerSize(15.dp)),
                            colors = ButtonDefaults.buttonColors(containerColor = Rose)
                        ) {
                            Text(
                                text = stringResource(id = R.string.profile_screen_todo_add_button),
                                color = White
                            )
                        }
                        if (showDialog) {
                            DescriptionDialog(
                                initialDesc = taskDescription,
                                onDismiss = { showDialog = false },
                                onSubmit = { description ->
                                    if (description.isNotEmpty()) {
                                        profile.targetTasks.add(Task.create(description, false))
                                        profileViewModel.updateProfile(profile.getIdentifier(), profile)
                                        taskDescription = ""
                                        showDialog = false
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // TODO: is the preference button still necessary here? since we didn't handle that now

            Text(
                text = stringResource(id = R.string.profile_screen_preference_link),
                color = Rose,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .padding(top = 25.dp, bottom = 8.dp)
                    .clickable(
                        onClick = {}
                    )
            )

            Text(
                text = stringResource(id = R.string.profile_screen_notification_link),
                color = Rose,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 8.dp)
                    .clickable(
                        onClick = { navController.navigate("NotificationSettings") }
                    )
            )
        }
    }
    Navigation(navController = navController, 2)
}

@Composable
fun TaskItem(
    navController: NavController,
    task: Task,
    profileViewModel: ProfileViewModel,
    profile: Profile,
    isExpanded: Boolean,
    onExpandedChange: (Task) -> Unit
) {
    val context = LocalContext.current
    var isEnabled by remember { mutableStateOf(!task.isDone) }
    var showDialog by remember { mutableStateOf(false) }
    val taskDescription by remember { mutableStateOf(task.description) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable {
                onExpandedChange(task)
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text(
                text = task.description,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            )

            if (isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {

                    // TODO: is the tick button still necessary here? since we didn't handle that now

//                    // Tick Button to tick the task as being done for the day
//                    Box(
//                        modifier = Modifier
//                            .background(
//                                if (isEnabled) Rose else Gray,
//                                shape = RoundedCornerShape(25.dp)
//                            )
//                            .padding(horizontal = 16.dp, vertical = 4.dp)
//                    ) {
//                        IconButton(onClick = {
//                            task.isDone = !task.isDone
//                            isEnabled = false
//                        },
//                        enabled = isEnabled
//                        ) {
//                            Icon(
//                                imageVector = Icons.Outlined.Check,
//                                contentDescription = "Tick",
//                                tint = White
//                            )
//                        }
//                    }

                    // Edit button to edit the task description
                    Box(
                        modifier = Modifier
                            .background(Rose, shape = RoundedCornerShape(25.dp))
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        IconButton(onClick = {
                            showDialog = true
                        }) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Tick",
                                tint = White
                            )
                        }
                    }

                    // Delete button to delete a task
                    Box(
                        modifier = Modifier
                            .background(Rose, shape = RoundedCornerShape(25.dp))
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        IconButton(onClick = {
                            val builder = AlertDialog.Builder(context)
                            builder.setMessage("${R.string.delete_task} \"${task.description}\"?")
                                .setCancelable(false)
                                .setPositiveButton(R.string.delete_positive) { dialog, _ ->
                                    profileViewModel.deleteTask(task)
                                    Toast.makeText(context, "Deleted task: \"${task.description}\"", Toast.LENGTH_SHORT).show()
                                    dialog.dismiss()
                                    navController.navigate("Profile")
                                }
                                .setNegativeButton(R.string.delete_negative) { dialog, _ ->
                                    dialog.dismiss()
                                }
                            val alert = builder.create()
                            alert.show()
                        }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Tick",
                                tint = White
                            )
                        }
                    }

                    if (showDialog) {
                        DescriptionDialog(
                            initialDesc = taskDescription,
                            onDismiss = { showDialog = false },
                            onSubmit = { description ->
                                if (description.isNotEmpty()) {
                                    task.description = description
                                    profileViewModel.updateProfile(profile.getIdentifier(), profile)
                                    showDialog = false
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DescriptionDialog(initialDesc: String, onDismiss: () -> Unit, onSubmit: (String) -> Unit) {
    var taskDescription by remember { mutableStateOf(initialDesc) }
    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = {
            Text(
                text =
                if (initialDesc.isEmpty()) {
                    stringResource(id = R.string.profile_screen_new_task_dialog_title)
                } else
                    stringResource(id = R.string.profile_screen_edit_task_dialog_title)
            )},
        text = {
            Column(
                modifier = Modifier.height(100.dp)
            ) {
                DescriptionBox(
                    input = taskDescription,
                    onInputChange = { description ->
                        taskDescription = description
                        errorMessage = ""
                    }
                )
                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = Color.Red,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        },

        confirmButton = {
            val errorMsg = stringResource(id = R.string.description_empty)
            Button(
                
                onClick = {
                    if (taskDescription.trim().isEmpty()) {
                        errorMessage = errorMsg
                    } else {
                        errorMessage = ""
                        onSubmit(taskDescription.trim())
                    }
                }
            ) {
                Text(stringResource(id = R.string.submit))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DescriptionBox(input: String, onInputChange: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Input Field
        OutlinedTextField(
            value = input,
            onValueChange = onInputChange,
            label = { Text(stringResource(id = R.string.enter_description)) },
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 56.dp, max = 72.dp),
            maxLines = 2,
            shape = RoundedCornerShape(12.dp),
        )
    }
}