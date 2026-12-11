package tz.biasharapesa.app

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun StockScreen(
    session: AppSession,
    refreshKey: Int,
    openAdd: Boolean = false,
    onAddOpened: () -> Unit = {}
) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    var products by remember { mutableStateOf<List<ProductRow>>(emptyList()) }
    var search by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }
    var stockFor by remember { mutableStateOf<ProductRow?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(openAdd) {
        if (openAdd) {
            if (session.isOwner) showAdd = true
            onAddOpened()
        }
    }

    LaunchedEffect(refreshKey, reload) {
        loading = true
        error = null
        try {
            products = Repo.products(session.businessId)
        } catch (e: Exception) {
            error = friendlyError(e)
        } finally {
            loading = false
        }
    }

    if (loading && products.isEmpty() && error == null) { LoadingBox(); return }
    if (error != null) { ErrorBox(error!!) { reload++ }; return }

    val filtered = products.filter { search.isBlank() || it.name.contains(search, ignoreCase = true) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                ScreenTitle("Stock", "Bidhaa ${products.size} · ${money(products.sumOf { it.quantity * it.cost_price })}")
            }
            if (session.isOwner) {
                Button(onClick = { showAdd = true }) { Text("+ Bidhaa") }
            }
        }
        Spacer(Modifier.height(12.dp))
        TextInput("Tafuta bidhaa", search, { search = it })
        Spacer(Modifier.height(12.dp))

        if (products.isEmpty()) {
            WhiteCard {
                EmptyText(
                    if (session.isOwner) "Hakuna bidhaa bado. Bofya \"+ Bidhaa\" kuongeza ya kwanza."
                    else "Hakuna bidhaa bado. Mmiliki ataongeza bidhaa."
                )
            }
        }

        LazyColumn {
            items(filtered, key = { it.id }) { p ->
                val low = p.quantity <= p.minimum_stock
                WhiteCard(Modifier.padding(bottom = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(p.name, fontWeight = FontWeight.SemiBold, color = TextDark, fontSize = 16.sp)
                            Text(
                                "Bei: ${money(p.selling_price)} · Gharama: ${money(p.cost_price)}",
                                fontSize = 12.sp,
                                color = Muted
                            )
                            Text(
                                "Iliyopo: ${qty(p.quantity)} ${p.unit}" + if (low) " · Inakaribia kuisha" else "",
                                fontSize = 13.sp,
                                color = if (low) Amber else GreenOk,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (session.isOwner) {
                            OutlinedButton(onClick = { stockFor = p }) { Text("Stock") }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var cost by remember { mutableStateOf("") }
        var price by remember { mutableStateOf("") }
        var opening by remember { mutableStateOf("") }
        var minimum by remember { mutableStateOf("") }
        var unit by remember { mutableStateOf("") }
        var err by remember { mutableStateOf<String?>(null) }
        var saving by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Bidhaa mpya") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    TextInput("Jina la bidhaa", name, { name = it; err = null })
                    NumberField("Bei ya kununua (gharama)", cost, { cost = it; err = null })
                    NumberField("Bei ya kuuza", price, { price = it; err = null })
                    NumberField("Idadi iliyopo sasa", opening, { opening = it; err = null })
                    NumberField("Kiwango cha chini (onyo)", minimum, { minimum = it })
                    TextInput("Kipimo (mf. pc, kg, lita)", unit, { unit = it })
                    if (err != null) Text(err!!, color = RedBad, fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(enabled = !saving, onClick = {
                    val c = cost.toAmount() ?: 0.0
                    val s = price.toAmount()
                    val o = opening.toAmount() ?: 0.0
                    val m = minimum.toAmount() ?: 0.0
                    when {
                        name.isBlank() -> err = "Weka jina la bidhaa."
                        products.any { it.name.trim().equals(name.trim(), ignoreCase = true) } ->
                            err = "Bidhaa \"${name.trim()}\" tayari ipo. Funga hapa, kisha bofya \"Stock\" kwenye bidhaa hiyo kuongeza idadi."
                        s == null || s <= 0 -> err = "Weka bei ya kuuza."
                        s < c -> err = "Bei ya kuuza isiwe chini ya bei ya kununua."
                        o < 0 || m < 0 -> err = "Idadi haiwezi kuwa hasi."
                        else -> scope.launch {
                            saving = true
                            try {
                                Repo.addProduct(session.businessId, name, c, s, o, m, unit.ifBlank { "pc" })
                                showAdd = false
                                reload++
                            } catch (e: Exception) { err = friendlyError(e) } finally { saving = false }
                        }
                    }
                }) { Text(if (saving) "Inahifadhi..." else "Hifadhi") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Ghairi") } }
        )
    }

    stockFor?.let { p ->
        var type by remember(p.id) { mutableStateOf("purchase") }
        var amount by remember(p.id) { mutableStateOf("") }
        var unitCost by remember(p.id) { mutableStateOf(if (p.cost_price > 0) qty(p.cost_price).replace(",", "") else "") }
        var note by remember(p.id) { mutableStateOf("") }
        var err by remember(p.id) { mutableStateOf<String?>(null) }
        var saving by remember(p.id) { mutableStateOf(false) }
        val types = listOf(
            "purchase" to "Nimenunua",
            "adjustment_in" to "Ongeza",
            "adjustment_out" to "Punguza",
            "return_in" to "Imerudishwa"
        )
        AlertDialog(
            onDismissRequest = { stockFor = null },
            title = { Text(p.name) },
            text = {
                Column {
                    Text("Iliyopo sasa: ${qty(p.quantity)} ${p.unit}", color = Muted)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.horizontalScroll(rememberScrollState())) {
                        types.forEach { (code, label) ->
                            FilterChip(
                                selected = type == code,
                                onClick = { type = code },
                                label = { Text(label) },
                                modifier = Modifier.padding(end = 6.dp)
                            )
                        }
                    }
                    NumberField("Idadi", amount, { amount = it; err = null })
                    if (type == "purchase") NumberField("Bei ya kununua kwa kimoja", unitCost, { unitCost = it })
                    TextInput("Maelezo (hiari)", note, { note = it })
                    if (err != null) Text(err!!, color = RedBad, fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(enabled = !saving, onClick = {
                    val q = amount.toAmount()
                    when {
                        q == null || q <= 0 -> err = "Weka idadi sahihi."
                        type == "adjustment_out" && q > p.quantity -> err = "Huwezi kupunguza zaidi ya iliyopo."
                        else -> scope.launch {
                            saving = true
                            try {
                                Repo.addStock(
                                    session.businessId, p.id, type, q,
                                    if (type == "purchase") unitCost.toAmount() else null,
                                    note.ifBlank { null }
                                )
                                stockFor = null
                                reload++
                            } catch (e: Exception) { err = friendlyError(e) } finally { saving = false }
                        }
                    }
                }) { Text(if (saving) "Inahifadhi..." else "Hifadhi") }
            },
            dismissButton = { TextButton(onClick = { stockFor = null }) { Text("Ghairi") } }
        )
    }
}

