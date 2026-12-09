package tz.biasharapesa.app

import androidx.compose.foundation.background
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
fun BusinessSetupScreen() {

    var businessName by remember {
        mutableStateOf("")
    }

    var phone by remember {
        mutableStateOf("")
    }

    var email by remember {
        mutableStateOf("")
    }

    var address by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFD))
            .padding(20.dp)
    ) {

        Text(
            text = "Karibu BiasharaPESA",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0058B1)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Weka taarifa za biashara yako kuanza.",
            fontSize = 14.sp,
            color = Color(0xFF586474)
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = businessName,
            onValueChange = {
                businessName = it
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Jina la biashara")
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = {
                phone = it
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Namba ya simu")
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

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
            value = address,
            onValueChange = {
                address = it
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Anwani ya biashara")
            },
            singleLine = false
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                // Tutahifadhi biashara kwenye Supabase hapa.
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = "Endelea",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
