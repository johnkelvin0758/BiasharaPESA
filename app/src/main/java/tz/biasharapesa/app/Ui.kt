package tz.biasharapesa.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

val BrandGreen = Color(0xFF1B8A5A)
val GreenSoft = Color(0xFFE6F4EC)
val Navy = Color(0xFF13294B)
val Blue = BrandGreen
val Bg = Color(0xFFF6F8F7)
val CardBorder = Color(0xFFE8ECEA)
val TextDark = Navy
val Muted = Color(0xFF6B7280)
val GreenOk = Color(0xFF1B8A5A)
val RedBad = Color(0xFFC62828)
val Amber = Color(0xFFE08A1E)
val AmberSoft = Color(0xFFFDF0DF)
val PurpleSoft = Color(0xFFEEEBFB)
val Purple = Color(0xFF6D5BD0)
val SlateSoft = Color(0xFFE9EDF2)

private val BrandColors = lightColorScheme(
    primary = BrandGreen,
    onPrimary = Color.White,
    primaryContainer = GreenSoft,
    onPrimaryContainer = Navy,
    secondary = Navy,
    onSecondary = Color.White,
    secondaryContainer = GreenSoft,
    onSecondaryContainer = Navy,
    background = Bg,
    onBackground = Navy,
    surface = Color.White,
    onSurface = Navy,
    surfaceVariant = Color(0xFFF1F4F2),
    onSurfaceVariant = Muted,
    outline = Color(0xFFD5DBD8),
    error = RedBad
)

@Composable
fun BiasharaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = BrandColors, content = content)
}

val PaymentMethods = listOf(
    "cash" to "Taslimu",
    "mpesa" to "M-Pesa",
    "tigopesa" to "Tigo Pesa",
    "airtelmoney" to "Airtel Money",
    "halopesa" to "HaloPesa",
    "bank" to "Benki",
    "card" to "Kadi"
)

fun methodLabel(code: String?): String =
    PaymentMethods.firstOrNull { it.first == code }?.second ?: (code ?: "-")

fun money(v: Double): String =
    "TSh " + String.format(Locale.US, "%,.0f", v)

fun qty(v: Double): String =
    if (v % 1.0 == 0.0) {
        String.format(Locale.US, "%,.0f", v)
    } else {
        String.format(Locale.US, "%,.2f", v)
    }

fun String.toAmount(): Double? =
    replace(",", "")
        .replace(" ", "")
        .trim()
        .toDoubleOrNull()

fun shortDate(iso: String): String =
    iso.take(16).replace("T", " ")

fun friendlyError(e: Throwable): String {
    val msg = e.message ?: return "Kuna hitilafu. Jaribu tena."
    val lower = msg.lowercase()
    val firstLine = msg.lineSequence().firstOrNull { it.isNotBlank() }?.trim()?.take(180) ?: msg.take(180)
    return when {
        "unable to resolve host" in lower || "failed to connect" in lower ||
            "timeout" in lower || "timed out" in lower || "network" in lower ->
            "Hakuna mtandao. Angalia intaneti kisha jaribu tena."
        "invalid login credentials" in lower -> "Barua pepe au nenosiri si sahihi."
        "email not confirmed" in lower -> "Thibitisha barua pepe yako kwanza (angalia email uliyotumiwa)."
        "user already registered" in lower -> "Akaunti yenye barua pepe hii tayari ipo. Ingia."
        "jwt expired" in lower || "refresh token" in lower -> "Muda wa kuingia umeisha. Toka kisha uingie tena."
        "row-level security" in lower || "permission denied" in lower ->
            "Huna ruhusa ya kufanya hili kwenye biashara hii."
        "duplicate key" in lower -> "Kumbukumbu hii tayari ipo."
        // Ujumbe wa Kiswahili kutoka kwenye database (mf. stock haitoshi) uonyeshwe kama ulivyo
        else -> "Hitilafu: $firstLine"
    }
}

@Composable
fun ScreenTitle(
    title: String,
    subtitle: String? = null
) {
    Column {
        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        if (subtitle != null) {
            Spacer(Modifier.height(2.dp))

            Text(
                text = subtitle,
                fontSize = 14.sp,
                color = Muted
            )
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) BrandGreen else Color.White
        ),
        border = if (highlight) null else BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            Modifier.padding(16.dp)
        ) {
            Text(
                title,
                fontSize = 13.sp,
                color = if (highlight) {
                    Color.White.copy(alpha = 0.85f)
                } else {
                    Muted
                }
            )

            Spacer(Modifier.height(6.dp))

            Text(
                value,
                fontSize = if (highlight) 26.sp else 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (highlight) Color.White else TextDark
            )
        }
    }
}

@Composable
fun WhiteCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            Modifier.padding(14.dp)
        ) {
            content()
        }
    }
}

@Composable
fun NumberField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun TextInput(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun MethodChips(
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier.horizontalScroll(
            rememberScrollState()
        ),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PaymentMethods.forEach { (code, label) ->
            FilterChip(
                selected = selected == code,
                onClick = {
                    onSelect(code)
                },
                label = {
                    Text(label)
                }
            )
        }
    }
}

@Composable
fun LoadingBox(
    text: String = "Inapakia..."
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = BrandGreen
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text,
                color = Muted
            )
        }
    }
}

@Composable
fun ErrorBox(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                message,
                color = RedBad,
                fontSize = 15.sp
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onRetry
            ) {
                Text("Jaribu tena")
            }
        }
    }
}

@Composable
fun EmptyText(
    text: String
) {
    Text(
        text = text,
        color = Muted,
        fontSize = 14.sp,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}
