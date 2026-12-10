package tz.biasharapesa.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun BusinessSetupScreen(onCreated: () -> Unit) {
    var businessName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(supabase.auth.currentUserOrNull()?.email ?: "") }
    var address by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Text("Karibu BiasharaPESA", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Blue)
        Spacer(Modifier.height(8.dp))
        Text("Weka taarifa za biashara yako kuanza.", fontSize = 14.sp, color = Muted)
        Spacer(Modifier.height(24.dp))

        TextInput("Jina la biashara", businessName, { businessName = it; error = null })
        Spacer(Modifier.height(12.dp))
        TextInput("Namba ya simu", phone, { phone = it }, keyboardType = KeyboardType.Phone)
        Spacer(Modifier.height(12.dp))
        TextInput("Barua pepe", email, { email = it }, keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(12.dp))
        TextInput("Anwani ya biashara", address, { address = it })
        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                if (businessName.isBlank()) {
                    error = "Weka jina la biashara."
                    return@Button
                }
                scope.launch {
                    saving = true
                    error = null
                    try {
                        Repo.createBusiness(businessName, phone, email, address)
                        onCreated()
                    } catch (e: Exception) {
                        error = friendlyError(e)
                    } finally {
                        saving = false
                    }
                }
            },
            enabled = !saving,
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            Text(if (saving) "Inahifadhi..." else "Endelea", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        if (error != null) {
            Spacer(Modifier.height(12.dp))
            Text(error!!, color = RedBad)
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Kama wewe ni muuzaji, mwombe mmiliki wa biashara akuongeze kwenye biashara yake.",
            fontSize = 13.sp,
            color = Muted
        )
        TextButton(onClick = { scope.launch { runCatching { supabase.auth.signOut() } } }) {
            Text("Toka")
        }
    }
}
