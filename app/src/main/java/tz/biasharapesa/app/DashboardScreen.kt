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
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DashboardScreen(session: AppSession, refreshKey: Int, onNewSale: () -> Unit) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    var sales by remember { mutableStateOf<List<SaleRow>>(emptyList()) }
    var debtTotal by remember { mutableStateOf(0.0) }
    var stockValue by remember { mutableStateOf(0.0) }
    var lowStock by remember { mutableStateOf(0) }
    var expensesToday by remember { mutableStateOf(0.0) }
    var profitToday by remember { mutableStateOf(0.0) }

    LaunchedEffect(refreshKey, reload) {
        loading = true
        error = null
        try {
            val from = Repo.startOfDayIso()
            sales = Repo.sales(session.businessId, from)
            debtTotal = Repo.debts(session.businessId).sumOf { it.balance_amount }
            val products = Repo.products(session.businessId)
            stockValue = products.sumOf { it.quantity * it.cost_price }
            lowStock = products.count { it.quantity <= it.minimum_stock }
            expensesToday = Repo.expenses(session.businessId, from).sumOf { it.amount }
            val items = Repo.saleItems(sales.map { it.id })
            profitToday = items.sumOf { it.total_amount - it.quantity * it.buying_price } - expensesToday
        } catch (e: Exception) {
            error = friendlyError(e)
        } finally {
            loading = false
        }
    }

    if (loading && sales.isEmpty() && error == null) {
        LoadingBox()
        return
    }
    if (error != null) {
        ErrorBox(error!!) { reload++ }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        StatCard(
            title = "Mauzo ya Leo (${sales.size})",
            value = money(sales.sumOf { it.total_amount }),
            modifier = Modifier.fillMaxWidth(),
            highlight = true
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Madeni yanayodaiwa", money(debtTotal), Modifier.weight(1f))
            StatCard("Thamani ya Stock", money(stockValue), Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Faida ya Leo", money(profitToday), Modifier.weight(1f))
            StatCard("Matumizi ya Leo", money(expensesToday), Modifier.weight(1f))
        }
        if (lowStock > 0) {
            Spacer(Modifier.height(12.dp))
            WhiteCard {
                Text("Bidhaa $lowStock zinakaribia kuisha", color = Amber, fontWeight = FontWeight.SemiBold)
                Text("Angalia kichupo cha Stock kuongeza.", color = Muted, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onNewSale,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("+ Rekodi Mauzo", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(20.dp))
        Text("Mauzo ya hivi karibuni", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Spacer(Modifier.height(8.dp))
        WhiteCard {
            if (sales.isEmpty()) {
                EmptyText("Hakuna mauzo leo bado.")
            } else {
                sales.take(8).forEachIndexed { i, s ->
                    if (i > 0) HorizontalDivider()
                    SaleLine(s)
                }
            }
        }
    }
}

@Composable
fun SaleLine(s: SaleRow) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(Modifier.weight(1f)) {
            Text(s.sale_number, fontWeight = FontWeight.SemiBold, color = TextDark, fontSize = 14.sp)
            Text(
                shortDate(s.sale_date) + (s.seller_name_snapshot?.let { " · $it" } ?: ""),
                color = Muted,
                fontSize = 12.sp
            )
        }
        Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
            Text(money(s.total_amount), fontWeight = FontWeight.Bold, color = TextDark, fontSize = 14.sp)
            if (s.balance_amount > 0) {
                Text("Deni ${money(s.balance_amount)}", color = RedBad, fontSize = 12.sp)
            } else {
                Text("Imelipwa", color = GreenOk, fontSize = 12.sp)
            }
        }
    }
}
