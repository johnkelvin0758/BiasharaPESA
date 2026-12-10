package tz.biasharapesa.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun SalesScreen(session: AppSession, refreshKey: Int, onOpenPos: () -> Unit) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var actionError by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    var sales by remember { mutableStateOf<List<SaleRow>>(emptyList()) }
    var members by remember { mutableStateOf<List<MemberRow>>(emptyList()) }
    var shifts by remember { mutableStateOf<List<DailySellerRow>>(emptyList()) }
    var showAddSeller by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(refreshKey, reload) {
        loading = true
        error = null
        try {
            sales = Repo.sales(session.businessId, Repo.startOfDayIso())
            members = Repo.members(session.businessId).filter { it.is_active }
            shifts = Repo.todayShifts(session.businessId)
        } catch (e: Exception) {
            error = friendlyError(e)
        } finally {
            loading = false
        }
    }

    if (loading && members.isEmpty() && error == null) { LoadingBox(); return }
    if (error != null) { ErrorBox(error!!) { reload++ }; return }

    fun runAction(block: suspend () -> Unit) {
        scope.launch {
            busy = true
            actionError = null
            try { block(); reload++ } catch (e: Exception) { actionError = friendlyError(e) } finally { busy = false }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        ScreenTitle("Mauzo", "Wauzaji wa leo na mauzo yaliyorekodiwa")
        Spacer(Modifier.height(16.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Mauzo ya Leo", money(sales.sumOf { it.total_amount }), Modifier.weight(1f))
            StatCard("Idadi", sales.size.toString(), Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Imelipwa", money(sales.sumOf { it.paid_amount }), Modifier.weight(1f))
            StatCard("Madeni Mapya", money(sales.sumOf { it.balance_amount }), Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onOpenPos,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text("+ Rekodi Mauzo Mapya", fontSize = 16.sp, fontWeight = FontWeight.Bold) }

        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Wauzaji wa Leo", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark, modifier = Modifier.weight(1f))
            if (session.isOwner) {
                TextButton(onClick = { showAddSeller = true }) { Text("+ Ongeza muuzaji") }
            }
        }
        if (actionError != null) Text(actionError!!, color = RedBad, fontSize = 13.sp)
        Spacer(Modifier.height(6.dp))
        WhiteCard {
            if (members.isEmpty()) {
                EmptyText("Hakuna wauzaji bado.")
            }
            members.forEachIndexed { i, m ->
                if (i > 0) HorizontalDivider()
                val shift = shifts.firstOrNull { it.member_id == m.id }
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(m.full_name, fontWeight = FontWeight.SemiBold, color = TextDark)
                        Text(
                            when (shift?.status) {
                                "active" -> "Yuko kazini leo"
                                "finished" -> "Amemaliza zamu"
                                else -> "Hajaanza zamu leo"
                            } + (if (m.role == "owner") " · Mmiliki" else ""),
                            fontSize = 12.sp,
                            color = if (shift?.status == "active") GreenOk else Muted
                        )
                    }
                    if (session.isOwner) {
                        if (shift?.status == "active") {
                            OutlinedButton(enabled = !busy, onClick = { runAction { Repo.endShift(shift.id) } }) {
                                Text("Maliza")
                            }
                        } else {
                            Button(enabled = !busy, onClick = { runAction { Repo.startShift(session.businessId, m.id) } }) {
                                Text("Anza zamu")
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Mauzo ya Leo", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Spacer(Modifier.height(6.dp))
        WhiteCard {
            if (sales.isEmpty()) EmptyText("Hakuna mauzo leo bado.")
            sales.forEachIndexed { i, s ->
                if (i > 0) HorizontalDivider()
                SaleLine(s)
            }
        }
    }

    if (showAddSeller) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var err by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showAddSeller = false },
            title = { Text("Ongeza muuzaji") },
            text = {
                Column {
                    TextInput("Jina kamili", name, { name = it; err = null })
                    Spacer(Modifier.height(8.dp))
                    TextInput("Namba ya simu", phone, { phone = it }, keyboardType = KeyboardType.Phone)
                    if (err != null) Text(err!!, color = RedBad, fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    if (name.isBlank()) { err = "Weka jina."; return@TextButton }
                    scope.launch {
                        busy = true
                        try {
                            Repo.addSeller(session.businessId, name, phone)
                            showAddSeller = false
                            reload++
                        } catch (e: Exception) { err = friendlyError(e) } finally { busy = false }
                    }
                }) { Text("Hifadhi") }
            },
            dismissButton = { TextButton(onClick = { showAddSeller = false }) { Text("Ghairi") } }
        )
    }
}
