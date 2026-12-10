package tz.biasharapesa.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun DebtsScreen(session: AppSession, refreshKey: Int) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    var debts by remember { mutableStateOf<List<DebtRow>>(emptyList()) }
    var customers by remember { mutableStateOf<Map<String, CustomerRow>>(emptyMap()) }
    var showAll by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var payFor by remember { mutableStateOf<DebtRow?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(refreshKey, reload) {
        loading = true
        error = null
        try {
            debts = Repo.debts(session.businessId)
            customers = Repo.customers(session.businessId).associateBy { it.id }
        } catch (e: Exception) {
            error = friendlyError(e)
        } finally {
            loading = false
        }
    }

    if (loading && debts.isEmpty() && error == null) { LoadingBox(); return }
    if (error != null) { ErrorBox(error!!) { reload++ }; return }

    val open = debts.filter { it.balance_amount > 0 && it.status != "cancelled" }
    val shown = (if (showAll) debts else open).filter {
        val c = customers[it.customer_id]
        search.isBlank() || (c?.full_name ?: "").contains(search, true) || (c?.phone ?: "").contains(search)
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        ScreenTitle("Madeni", "Wateja ${open.map { it.customer_id }.distinct().size} wanadaiwa")
        Spacer(Modifier.height(12.dp))
        StatCard("Jumla inayodaiwa", money(open.sumOf { it.balance_amount }), Modifier.fillMaxWidth(), highlight = true)
        Spacer(Modifier.height(12.dp))
        Row {
            FilterChip(selected = !showAll, onClick = { showAll = false }, label = { Text("Yanayodaiwa") })
            Spacer(Modifier.padding(4.dp))
            FilterChip(selected = showAll, onClick = { showAll = true }, label = { Text("Yote") })
        }
        TextInput("Tafuta mteja", search, { search = it })
        Spacer(Modifier.height(12.dp))
        if (shown.isEmpty()) WhiteCard { EmptyText(if (showAll) "Hakuna madeni bado." else "Hakuna deni linalodaiwa. 👍") }

        LazyColumn {
            items(shown, key = { it.id }) { d ->
                val c = customers[d.customer_id]
                WhiteCard(Modifier.padding(bottom = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(c?.full_name ?: "Mteja", fontWeight = FontWeight.SemiBold, color = TextDark, fontSize = 16.sp)
                            if (!c?.phone.isNullOrBlank()) Text(c?.phone ?: "", fontSize = 12.sp, color = Muted)
                            Text(
                                "Deni la ${money(d.original_amount)} · ${d.debt_date}" +
                                    (d.seller_name_snapshot?.let { " · $it" } ?: ""),
                                fontSize = 12.sp,
                                color = Muted
                            )
                            Text(
                                if (d.balance_amount > 0) "Salio: ${money(d.balance_amount)}" else "Limelipwa lote",
                                color = if (d.balance_amount > 0) RedBad else GreenOk,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (d.balance_amount > 0) {
                            Button(onClick = { payFor = d }) { Text("Lipa") }
                        }
                    }
                }
            }
        }
    }

    payFor?.let { d ->
        var amount by remember(d.id) { mutableStateOf(qty(d.balance_amount).replace(",", "")) }
        var method by remember(d.id) { mutableStateOf("cash") }
        var err by remember(d.id) { mutableStateOf<String?>(null) }
        var saving by remember(d.id) { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { payFor = null },
            title = { Text("Pokea malipo ya deni") },
            text = {
                Column {
                    Text(customers[d.customer_id]?.full_name ?: "Mteja", fontWeight = FontWeight.SemiBold)
                    Text("Salio: ${money(d.balance_amount)}", color = RedBad)
                    Spacer(Modifier.height(8.dp))
                    NumberField("Kiasi", amount, { amount = it; err = null })
                    Spacer(Modifier.height(8.dp))
                    MethodChips(method) { method = it }
                    if (err != null) Text(err!!, color = RedBad, fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(enabled = !saving, onClick = {
                    val a = amount.toAmount()
                    when {
                        a == null || a <= 0 -> err = "Weka kiasi sahihi."
                        a > d.balance_amount -> err = "Kiasi kinazidi salio la deni."
                        else -> scope.launch {
                            saving = true
                            try {
                                Repo.payDebt(session, d, a, method)
                                payFor = null
                                reload++
                            } catch (e: Exception) { err = friendlyError(e) } finally { saving = false }
                        }
                    }
                }) { Text(if (saving) "Inahifadhi..." else "Hifadhi") }
            },
            dismissButton = { TextButton(onClick = { payFor = null }) { Text("Ghairi") } }
        )
    }
}
