package tz.biasharapesa.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Composable
fun AuthScreen() {
    var registerMode by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var messageIsError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(Modifier.height(60.dp))

        Text(
            "BiasharaPESA",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Blue
        )

        Spacer(Modifier.height(8.dp))

        Text(
            if (registerMode) "Fungua akaunti mpya"
            else "Ingia kwenye akaunti yako",
            fontSize = 16.sp,
            color = Muted
        )

        Spacer(Modifier.height(24.dp))

        if (registerMode) {
            TextInput(
                "Jina kamili",
                fullName,
                {
                    fullName = it
                    message = ""
                }
            )

            Spacer(Modifier.height(12.dp))
        }

        TextInput(
            "Barua pepe",
            email,
            {
                email = it
                message = ""
            },
            keyboardType = KeyboardType.Email
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                message = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nenosiri") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            )
        )

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = {
                if (
                    email.isBlank() ||
                    password.isBlank() ||
                    (registerMode && fullName.isBlank())
                ) {
                    message =
                        if (registerMode) {
                            "Jaza jina, barua pepe na nenosiri."
                        } else {
                            "Weka barua pepe na nenosiri."
                        }

                    messageIsError = true
                    return@Button
                }

                if (registerMode && password.length < 6) {
                    message = "Nenosiri liwe na angalau herufi 6."
                    messageIsError = true
                    return@Button
                }

                scope.launch {
                    loading = true
                    message = ""

                    try {
                        if (registerMode) {

                            supabase.auth.signUpWith(
                                Email,
                                redirectUrl = "biasharapesa://login-callback"
                            ) {
                                this.email = email.trim()
                                this.password = password

                                data = buildJsonObject {
                                    put(
                                        "full_name",
                                        fullName.trim()
                                    )
                                }
                            }

                            if (supabase.auth.currentUserOrNull() == null) {
                                message =
                                    "Akaunti imefunguliwa. Fungua email yako, bofya kiungo cha kuthibitisha, kisha uingie."

                                messageIsError = false
                                registerMode = false
                            }

                        } else {

                            supabase.auth.signInWith(Email) {
                                this.email = email.trim()
                                this.password = password
                            }
                        }

                    } catch (e: Exception) {
                        message = friendlyError(e)
                        messageIsError = true

                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            enabled = !loading
        ) {
            Text(
                when {
                    loading -> "Inasubiri..."
                    registerMode -> "Fungua Akaunti"
                    else -> "Ingia"
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(8.dp))

        TextButton(
            onClick = {
                registerMode = !registerMode
                message = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (registerMode)
                    "Tayari una akaunti? Ingia"
                else
                    "Huna akaunti? Fungua mpya"
            )
        }

        if (message.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))

            Text(
                message,
                color = if (messageIsError) RedBad else GreenOk,
                fontSize = 14.sp
            )
        }
    }
}
