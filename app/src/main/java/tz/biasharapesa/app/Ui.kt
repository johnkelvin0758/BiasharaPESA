package tz.biasharapesa.app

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

val Blue = Color(0xFF0058B1)
val Bg = Color(0xFFF8FAFD)
val TextDark = Color(0xFF111B28)
val Muted = Color(0xFF586474)
val GreenOk = Color(0xFF1B8A4B)
val RedBad = Color(0xFFC62828)
val Amber = Color(0xFFB26A00)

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
    return e.message ?: e.toString()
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
            color = Blue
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
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) Blue else Color.White
        )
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
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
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
                color = Blue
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
