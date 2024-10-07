package nz.ac.canterbury.seng303.harmony.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import nz.ac.canterbury.seng303.harmony.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartScreen(navController: NavController) {
    Box(
        modifier = Modifier
//            .fillMaxSize()
            .fillMaxHeight()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(16.dp, top = 0.dp, bottom = 0.dp)
        ) {
            Image(painter = painterResource(id = R.drawable.text_logo),
                contentDescription = "Text Logo",
                modifier = Modifier
                    .padding(bottom = 25.dp)
                    .size(250.dp)
            )
            Text(
                text = R.string.start_screen_welcome.toString(),
                style = MaterialTheme.typography.headlineSmall,
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = R.string.start_screen_greeting.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 100.dp)
            )
            Button(
                onClick = {
                    // TODO: right now it leads straight to home page, but eventually if no profile
                    //  exists, then leads to the register screen
                    navController.navigate("Home")
                },
                shape = MaterialTheme.shapes.small.copy(CornerSize(15.dp)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    text = R.string.start_screen_start_button.toString(),
                    color = Color.White
                )
            }
            Image(painter = painterResource(id = R.drawable.start_screen_image),
                contentDescription = "Start Screen Image",
                modifier = Modifier
                    .fillMaxWidth()
                    .size(500.dp)
                    .fillMaxSize()
            )
        }
    }
}
