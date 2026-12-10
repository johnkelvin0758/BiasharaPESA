package tz.biasharapesa.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
fun PosScreen(session: AppSession, onClose: () -> Unit, onCompleted: () -> Unit) {
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    var sellers by remember { mutableStateOf<List<TodaySeller>>(emptyList()) }
    var products by remember { mutableStateOf<List<ProductRow>>(emptyList()) }
    var customers by remember { mutableStateOf<List<CustomerRow>>(emptyList()) }

    var seller by remember { mutableStateOf<TodaySeller?>(null) }
    var customer by remember { mutableStateOf<CustomerRow?>(null) }
    val cart = remember { mutableStateListOf<CartLine>() }
    var method by remember { mutableStateOf("cash") }
    var paidAll by remember { mutableStateOf(true) }
    var paidText by remember { mutableStateOf("") }

    var showSellerPicker by remember { mutableStateOf(false) }
    var showProductPicker by remember { mutableStateOf(false) }
    var showCustomerPicker by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<SaleResult?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(reload) {
        loading = true
        loadError = null
        try {
            sellers = Repo.todaySellers(session.businessId)
            products = Repo.products(session.businessId)
            customers = Repo.customers(session.businessId)
            if (seller == null) {
                seller = sellers.firstOrNull { it.member.id == session.member.id } ?: sellers.singleOrNull()
            }
        } catch (e: Exception) {
            loadError = friendlyError(e)
        } finally {
            loading = false
        }
    }

    val total = cart.sumOf { it.quantity * it.product.selling_price }

    fun resetSale() {
        cart.clear()
        customer = null
        method = "cash"
        paidAll = true
        paidText = ""
        error = null
    }

    Column(Modifier.fillMaxSize().background(Bg)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Rudi")
            }
            Text("Mauzo Mapya", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Blue)
        }

        when {
            loading -> { LoadingBox(); return@Column }
            loadError != null -> { ErrorBox(loadError!!) { reload++ }; return@Column }
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // Muuzaji
            WhiteCard {
                Text("Muuzaji wa Leo", fontSize = 13.sp, color = Muted)
                Spacer(Modifier.height(4.dp))
                if (sellers.isEmpty()) {
                    Text("Hakuna muuzaji aliyeanza zamu leo.", color = RedBad, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (session.isOwner) "Nenda Mauzo → Wauzaji wa Leo, bofya \"Anza zamu\"."
                        else "Mwombe mmiliki akuanzishie zamu ya leo.",
                        fontSize = 13.sp,
                        color = Muted
                    )
                    if (session.isOwner) {
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = {
                            scope.launch {
                                try {
                                    Repo.startShift(session.businessId, session.member.id)
                                    reload++
                                } catch (e: Exception) { error = friendlyError(e) }
                            }
                        }) { Text("Anza zamu yangu leo") }
                    }
                } else {
                    Text(seller?.member?.full_name ?: "Chagua muuzaji", fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = TextDark)
                    if (sellers.size > 1) {
                        TextButton(onClick = { showSellerPicker = true }) { Text("Badilisha muuzaji") }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Bidhaa
            WhiteCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Bidhaa", fontSize = 13.sp, color = Muted, modifier = Modifier.weight(1f))
                    TextButton(onClick = { showProductPicker = true }) { Text("+ Ongeza bidhaa") }
                }
                if (cart.isEmpty()) {
                    EmptyText("Hakuna bidhaa imeongezwa.")
                }
                cart.forEachIndexed { index, line ->
                    if (index > 0) HorizontalDivider()
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(line.product.name, fontWeight = FontWeight.SemiBold, color = TextDark)
                            Text(
                                "${money(line.product.selling_price)} × ${qty(line.quantity)} = ${money(line.product.selling_price * line.quantity)}",
                                fontSize = 12.sp,
                                color = Muted
                            )
                        }
                        IconButton(onClick = {
                            if (line.quantity <= 1) cart.removeAt(index)
                            else cart[index] = line.copy(quantity = line.quantity - 1)
                        }) { Icon(if (line.quantity <= 1) Icons.Default.Delete else Icons.Default.Remove, contentDescription = "Punguza") }
                        Text(qty(line.quantity), fontWeight = FontWeight.Bold)
                        IconButton(onClick = {
                            if (line.quantity + 1 > line.product.quantity) {
                                error = "Stock ya ${line.product.name} ni ${qty(line.product.quantity)} tu."
                            } else {
                                cart[index] = line.copy(quantity = line.quantity + 1)
                            }
                        }) { Icon(Icons.Default.Add, contentDescription = "Ongeza") }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Mteja
            WhiteCard {
                Text("Mteja (hiari, lazima kwa mkopo)", fontSize = 13.sp, color = Muted)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(customer?.full_name ?: "Mteja wa kawaida", fontWeight = FontWeight.SemiBold, color = TextDark, modifier = Modifier.weight(1f))
                    if (customer != null) TextButton(onClick = { customer = null }) { Text("Ondoa") }
                    TextButton(onClick = { showCustomerPicker = true }) { Text("Chagua") }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Malipo
            WhiteCard {
                Text("Malipo", fontSize = 13.sp, color = Muted)
                Spacer(Modifier.height(6.dp))
                MethodChips(method) { method = it }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = paidAll, onCheckedChange = { paidAll = it })
                    Text("Amelipa kiasi chote")
                }
                if (!paidAll) {
                    NumberField("Kiasi alicholipa sasa", paidText, { paidText = it; error = null })
                    val paidNow = paidText.toAmount() ?: 0.0
                    if (total > paidNow) {
                        Spacer(Modifier.height(4.dp))
                        Text("Deni litakalobaki: ${money(total - paidNow)}", color = RedBad, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // Jumla + Kamilisha
        Column(Modifier.fillMaxWidth().background(androidx.compose.ui.graphics.Color.White).padding(16.dp)) {
            if (error != null) {
                Text(error!!, color = RedBad, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Jumla", color = Muted, fontSize = 13.sp)
                    Text(money(total), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextDark)
                }
                Button(
                    enabled = !saving && cart.isNotEmpty() && seller != null,
                    onClick = {
                        val paid = if (paidAll) total else (paidText.toAmount() ?: -1.0)
                        when {
                            paid < 0 -> error = "Weka kiasi sahihi alicholipa."
                            paid > total -> error = "Kiasi kilicholipwa kinazidi jumla."
                            paid < total && customer == null -> error = "Chagua mteja kwa mauzo ya mkopo."
                            else -> scope.launch {
                                saving = true
                                error = null
                                try {
                                    result = Repo.completeSale(
                                        businessId = session.businessId,
                                        dailySellerId = seller!!.dailySeller.id,
                                        customerId = customer?.id,
                                        cart = cart.toList(),
                                        paymentMethod = method,
                                        paid = paid
                                    )
                                    onCompleted()
                                    products = Repo.products(session.businessId)
                                } catch (e: Exception) {
                                    error = friendlyError(e)
                                } finally {
                                    saving = false
                                }
                            }
                        }
                    },
                    modifier = Modifier.height(54.dp).width(160.dp)
                ) { Text(if (saving) "Inahifadhi..." else "Kamilisha", fontWeight = FontWeight.Bold) }
            }
        }
    }

    if (showSellerPicker) {
        PickerDialog(
            title = "Chagua muuzaji",
            items = sellers,
            label = { it.member.full_name },
            subLabel = { it.member.phone ?: "" },
            onPick = { seller = it; showSellerPicker = false },
            onDismiss = { showSellerPicker = false }
        )
    }

    if (showProductPicker) {
        var search by remember { mutableStateOf("") }
        val filtered = products.filter { search.isBlank() || it.name.contains(search, ignoreCase = true) }
        AlertDialog(
            onDismissRequest = { showProductPicker = false },
            title = { Text("Chagua bidhaa") },
            text = {
                Column {
                    TextInput("Tafuta bidhaa", search, { search = it })
                    Spacer(Modifier.height(8.dp))
                    if (products.isEmpty()) EmptyText("Hakuna bidhaa. Ongeza kwenye kichupo cha Stock.")
                    LazyColumn(Modifier.heightIn(max = 360.dp)) {
                        items(filtered, key = { it.id }) { p ->
                            val inCart = cart.firstOrNull { it.product.id == p.id }?.quantity ?: 0.0
                            val available = p.quantity - inCart
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = available >= 1) {
                                        val idx = cart.indexOfFirst { it.product.id == p.id }
                                        if (idx >= 0) cart[idx] = cart[idx].copy(quantity = cart[idx].quantity + 1)
                                        else cart.add(CartLine(p, 1.0))
                                        error = null
                                        showProductPicker = false
                                    }
                                    .padding(vertical = 10.dp)
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(p.name, fontWeight = FontWeight.SemiBold, color = if (available >= 1) TextDark else Muted)
                                    Text("Stock: ${qty(p.quantity)} ${p.unit}", fontSize = 12.sp, color = if (available >= 1) Muted else RedBad)
                                }
                                Text(money(p.selling_price), fontWeight = FontWeight.Bold)
                            }
                            HorizontalDivider()
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showProductPicker = false }) { Text("Funga") } }
        )
    }

    if (showCustomerPicker) {
        var search by remember { mutableStateOf("") }
        var newName by remember { mutableStateOf("") }
        var newPhone by remember { mutableStateOf("") }
        var addMode by remember { mutableStateOf(false) }
        var err by remember { mutableStateOf<String?>(null) }
        val filtered = customers.filter {
            search.isBlank() || it.full_name.contains(search, true) || (it.phone ?: "").contains(search)
        }
        AlertDialog(
            onDismissRequest = { showCustomerPicker = false },
            title = { Text(if (addMode) "Mteja mpya" else "Chagua mteja") },
            text = {
                Column {
                    if (addMode) {
                        TextInput("Jina la mteja", newName, { newName = it; err = null })
                        Spacer(Modifier.height(8.dp))
                        TextInput("Namba ya simu", newPhone, { newPhone = it }, keyboardType = KeyboardType.Phone)
                        if (err != null) Text(err!!, color = RedBad, fontSize = 13.sp)
                    } else {
                        TextInput("Tafuta jina au simu", search, { search = it })
                        Spacer(Modifier.height(8.dp))
                        if (customers.isEmpty()) EmptyText("Hakuna wateja bado.")
                        LazyColumn(Modifier.heightIn(max = 300.dp)) {
                            items(filtered, key = { it.id }) { c ->
                                Column(
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable { customer = c; showCustomerPicker = false }
                                        .padding(vertical = 10.dp)
                                ) {
                                    Text(c.full_name, fontWeight = FontWeight.SemiBold)
                                    if (!c.phone.isNullOrBlank()) Text(c.phone, fontSize = 12.sp, color = Muted)
                                }
                                HorizontalDivider()
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { addMode = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("+ Mteja mpya")
                        }
                    }
                }
            },
            confirmButton = {
                if (addMode) {
                    TextButton(onClick = {
                        if (newName.isBlank()) { err = "Weka jina la mteja."; return@TextButton }
                        scope.launch {
                            try {
                                val c = Repo.addCustomer(session.businessId, newName, newPhone)
                                customers = customers + c
                                customer = c
                                showCustomerPicker = false
                            } catch (e: Exception) { err = friendlyError(e) }
                        }
                    }) { Text("Hifadhi") }
                } else {
                    TextButton(onClick = { showCustomerPicker = false }) { Text("Funga") }
                }
            },
            dismissButton = {
                if (addMode) TextButton(onClick = { addMode = false }) { Text("Rudi") }
            }
        )
    }

    result?.let { r ->
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Mauzo yamekamilika ✓") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Namba ya mauzo: ${r.sale_number}")
                    Text("Jumla: ${money(r.total)}")
                    Text("Imelipwa: ${money(r.paid)}")
                    if (r.balance > 0) Text("Deni: ${money(r.balance)}", color = RedBad)
                    if (r.receipt_number != null) Text("Risiti: ${r.receipt_number}", fontWeight = FontWeight.SemiBold)
                }
            },
            confirmButton = {
                TextButton(onClick = { result = null; resetSale() }) { Text("Mauzo mengine") }
            },
            dismissButton = {
                TextButton(onClick = { result = null; resetSale(); onClose() }) { Text("Maliza") }
            }
        )
    }
}

@Composable
fun <T> PickerDialog(
    title: String,
    items: List<T>,
    label: (T) -> String,
    subLabel: (T) -> String,
    onPick: (T) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(Modifier.heightIn(max = 360.dp)) {
                items(items) { item ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onPick(item) }
                            .padding(vertical = 10.dp)
                    ) {
                        Text(label(item), fontWeight = FontWeight.SemiBold)
                        val sub = subLabel(item)
                        if (sub.isNotBlank()) Text(sub, fontSize = 12.sp, color = Muted)
                    }
                    HorizontalDivider()
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Funga") } }
    )
}
