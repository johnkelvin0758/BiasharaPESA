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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
fun ReportsScreen(session: AppSession, refreshKey: Int) {
    var days by remember { mutableLongStateOf(0L) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    var sales by remember { mutableStateOf<List<SaleRow>>(emptyList()) }
    var items by remember { mutableStateOf<List<SaleItemRow>>(emptyList()) }
    var expenses by remember { mutableStateOf<List<ExpenseRow>>(emptyList()) }
    var products by remember { mutableStateOf<List<ProductRow>>(emptyList()) }
    var showExpense by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(refreshKey, reload, days) {
        loading = true
        error = null
        try {
            val from = Repo.startOfDayIso(days)
            sales = Repo.sales(session.businessId, from)
            items = Repo.saleItems(sales.map { it.id })
            expenses = Repo.expenses(session.businessId, from)
            products = Repo.products(session.businessId)
        } catch (e: Exception) {
            error = friendlyError(e)
        } finally {
            loading = false
        }
    }

    if (error != null) { ErrorBox(error!!) { reload++ }; return }

    val totalSales = sales.sumOf { it.total_amount }
    val totalPaid = sales.sumOf { it.paid_amount }
    val totalDebt = sales.sumOf { it.balance_amount }
    val totalExpenses = expenses.sumOf { it.amount }
    val grossProfit = items.sumOf { it.total_amount - it.quantity * it.buying_price }
    val netProfit = grossProfit - totalExpenses

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        ScreenTitle("Ripoti", if (loading) "Inapakia..." else null)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0L to "Leo", 6L to "Siku 7", 29L to "Siku 30").forEach { (d, label) ->
                FilterChip(selected = days == d, onClick = { days = d }, label = { Text(label) })
            }
        }
        Spacer(Modifier.height(12.dp))
        StatCard("Mauzo (${sales.size})", money(totalSales), Modifier.fillMaxWidth(), highlight = true)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Imelipwa", money(totalPaid), Modifier.weight(1f))
            StatCard("Mkopo", money(totalDebt), Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Faida ghafi", money(grossProfit), Modifier.weight(1f))
            StatCard("Matumizi", money(totalExpenses), Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        StatCard("Faida halisi", money(netProfit), Modifier.fillMaxWidth())

        Spacer(Modifier.height(20.dp))
        SectionHeader("Mauzo kwa muuzaji")
        WhiteCard {
            val bySeller = sales.groupBy { it.seller_name_snapshot ?: "Muuzaji" }
                .map { (name, list) -> Triple(name, list.size, list.sumOf { it.total_amount }) }
                .sortedByDescending { it.third }
            if (bySeller.isEmpty()) EmptyText("Hakuna mauzo kwa kipindi hiki.")
            bySeller.forEachIndexed { i, (name, count, sum) ->
                if (i > 0) HorizontalDivider()
                ReportLine(name, "$count mauzo", money(sum))
            }
        }

        Spacer(Modifier.height(20.dp))
        SectionHeader("Bidhaa zinazouzwa zaidi")
        WhiteCard {
            val byProduct = items.groupBy { it.product_name_snapshot }
                .map { (name, list) -> Triple(name, list.sumOf { it.quantity }, list.sumOf { it.total_amount }) }
                .sortedByDescending { it.third }
                .take(10)
            if (byProduct.isEmpty()) EmptyText("Hakuna bidhaa zilizouzwa.")
            byProduct.forEachIndexed { i, (name, q, sum) ->
                if (i > 0) HorizontalDivider()
                ReportLine(name, "Idadi ${qty(q)}", money(sum))
            }
        }

        Spacer(Modifier.height(20.dp))
        SectionHeader("Bidhaa zinazokaribia kuisha")
        WhiteCard {
            val low = products.filter { it.quantity <= it.minimum_stock }
            if (low.isEmpty()) EmptyText("Stock iko sawa.")
            low.forEachIndexed { i, p ->
                if (i > 0) HorizontalDivider()
                ReportLine(p.name, "Kiwango cha chini ${qty(p.minimum_stock)}", "${qty(p.quantity)} ${p.unit}")
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Matumizi", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark, modifier = Modifier.weight(1f))
            TextButton(onClick = { showExpense = true }) { Text("+ Ongeza matumizi") }
        }
        WhiteCard {
            if (expenses.isEmpty()) EmptyText("Hakuna matumizi kwa kipindi hiki.")
            expenses.forEachIndexed { i, e ->
                if (i > 0) HorizontalDivider()
                ReportLine(e.description ?: "Matumizi", shortDate(e.expense_date) + " · " + methodLabel(e.payment_method), money(e.amount))
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    if (showExpense) {
        var amount by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var method by remember { mutableStateOf("cash") }
        var err by remember { mutableStateOf<String?>(null) }
        var saving by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showExpense = false },
            title = { Text("Ongeza matumizi") },
            text = {
                Column {
                    TextInput("Maelezo (mf. kodi, umeme, usafiri)", desc, { desc = it })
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
                    if (a == null || a <= 0) { err = "Weka kiasi sahihi."; return@TextButton }
                    scope.launch {
                        saving = true
                        try {
                            Repo.addExpense(session.businessId, a, desc, method)
                            showExpense = false
                            reload++
                        } catch (e: Exception) { err = friendlyError(e) } finally { saving = false }
                    }
                }) { Text(if (saving) "Inahifadhi..." else "Hifadhi") }
            },
            dismissButton = { TextButton(onClick = { showExpense = false }) { Text("Ghairi") } }
        )
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun ReportLine(title: String, sub: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = TextDark, fontSize = 14.sp)
            Text(sub, fontSize = 12.sp, color = Muted)
        }
        Text(value, fontWeight = FontWeight.Bold, color = TextDark)
    }
}
