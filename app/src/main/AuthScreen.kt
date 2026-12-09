package tz.biasharapesa.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AuthScreen(
    onLoggedIn: () -> Unit
) {

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var loading by remember {
        mutableStateOf(false)
    }

    var message by remember {
        mutableStateOf("")
    }

    val authRepository = remember {
        AuthRepository()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFD))
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "BiasharaPESA",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0058B1)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Ingia kwenye akaunti yako",
            fontSize = 16.sp,
            color = Color(0xFF586474)
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Barua pepe")
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Nenosiri")
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = {

                loading = true
                message = ""

            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            enabled = !loading
        ) {
            Text(
                text = if (loading) {
                    "Inasubiri..."
                } else {
                    "Ingia"
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {

                loading = true
                message = ""

            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            enabled = !loading
        ) {
            Text(
                text = "Fungua Akaunti",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (message.isNotEmpty()) {

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = message,
                color = Color(0xFF586474),
                fontSize = 14.sp
            )
        }
    }
}
