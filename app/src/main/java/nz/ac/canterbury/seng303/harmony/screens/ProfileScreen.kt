package nz.ac.canterbury.seng303.harmony.screens

import android.hardware.lights.Light
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import nz.ac.canterbury.seng303.harmony.components.Navigation
import nz.ac.canterbury.seng303.harmony.models.Profile
import nz.ac.canterbury.seng303.harmony.ui.theme.*


@Composable
fun ProfileScreen(navController: NavController, profile: Profile) {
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
            Text(
                text = profile.name + ",",
                style = MaterialTheme.typography.titleLarge,
                color = Rose,
            )
            Text(
                text = "adjust settings and\n" +
                        "preferences here",
                style = MaterialTheme.typography.titleMedium,
                color = Black,
            )
            Text(
                modifier = Modifier
                    .padding(top = 50.dp, bottom = 8.dp),
                text = "Your todo list",
                style = MaterialTheme.typography.titleLarge,
                color = Rose,
            )
            Box(
                modifier = Modifier
                    .background(color = LightGray)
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
                            text = "You have no todos",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Black,
                        )
                    } else {
                        // TODO: if user has todos, display them...
                        profile.targetTasks.forEach { task ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            ) {
                                val checkedState = remember { mutableStateOf(task.isDone) }

                                Checkbox(
                                    checked = checkedState.value,
                                    onCheckedChange = {
                                        checkedState.value = it
                                        // TODO: change the value of the task's isDone
                                    }
                                )
                                Text(
                                    text = task.description,
                                    modifier = Modifier
                                        .padding(start = 8.dp),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Black
                                )

                            }
                        }

                    }
                    Box(
                        contentAlignment = Alignment.BottomEnd,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {},
                            modifier = Modifier.padding(8.dp),
                            shape = MaterialTheme.shapes.small.copy(CornerSize(15.dp)),
                            colors = ButtonDefaults.buttonColors(containerColor = Rose)
                        ) {
                            Text(
                                text = "Add Task",
                                color = White
                            )
                        }
                    }
                }
            }
            Text(
                text = "Preferences",
                color = Rose,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .padding(top = 75.dp, bottom = 8.dp)
                    .clickable(
                        onClick = {}
                    )
            )

            Text(
                text = "Notifications",
                color = Rose,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 8.dp)
                    .clickable(
                        onClick = {}
                    )
            )

            Text(
                text = "Sleep Settings",
                color = Rose,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 8.dp)
                    .clickable(
                        onClick = {}
                    )
            )
        }
    }
    Navigation(navController = navController, 2)
}