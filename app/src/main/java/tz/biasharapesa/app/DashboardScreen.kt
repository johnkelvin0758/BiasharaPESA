package tz.biasharapesa.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

private val MonthsSw = listOf(
    "Januari", "Februari", "Machi", "Aprili", "Mei", "Juni",
    "Julai", "Agosti", "Septemba", "Oktoba", "Novemba", "Desemba"
)

/** TSh 102K, TSh 1.5M — kama kwenye muundo */
fun moneyShort(v: Double): String {
    val a = kotlin.math.abs(v)
    val sign = if (v < 0) "-" else ""
    return when {
        a >= 1_000_000 -> "TSh $sign" + trimZero(a / 1_000_000) + "M"
        a >= 1_000 -> "TSh $sign" + trimZero(a / 1_000) + "K"
        else -> money(v)
    }
}

private fun trimZero(v: Double): String {
    val s = String.format(Locale.US, if (v >= 100) "%.0f" else "%.1f", v)
    return s.removeSuffix(".0")
}

@Composable
fun DashboardScreen(
    session: AppSession,
    refreshKey: Int,
    onNewSale: () -> Unit,
    onAddProduct: () -> Unit = {},
    onOpenStock: () -> Unit = {},
    onOpenSales: () -> Unit = {},
    onOpenDebts: () -> Unit = {},
    onSwitchBusiness: (String) -> Unit = {},
    onLogout: () -> Unit = {}
) {
    var loading by remember { mutableStateOf(true) }
    var loaded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableIntStateOf(0) }

    var todaySales by remember { mutableStateOf(0.0) }
    var todayCount by remember { mutableIntStateOf(0) }
    var stockValue by remember { mutableStateOf(0.0) }
    var productCount by remember { mutableIntStateOf(0) }
    var debtTotal by remember { mutableStateOf(0.0) }
    var debtCustomers by remember { mutableIntStateOf(0) }
    var monthProfit by remember { mutableStateOf(0.0) }
    var lowStock by remember { mutableStateOf<List<ProductRow>>(emptyList()) }
    var recent by remember { mutableStateOf<List<SaleRow>>(emptyList()) }
    var itemsBySale by remember { mutableStateOf<Map<String, List<SaleItemRow>>>(emptyMap()) }

    LaunchedEffect(refreshKey, reload) {
        loading = true
        error = null
        try {
            val monthStart = LocalDate.now().withDayOfMonth(1)
                .atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime().toString()

            val monthSales = Repo.sales(session.businessId, monthStart)
            val today = monthSales.filter { isToday(it.sale_date) }
            todaySales = today.sumOf { it.total_amount }
            todayCount = today.size

            val items = Repo.saleItems(monthSales.map { it.id })
            itemsBySale = items.groupBy { it.sale_id }
            monthProfit = items.sumOf { it.total_amount - it.quantity * it.buying_price }
            recent = monthSales.take(5)

            val products = Repo.products(session.businessId)
            productCount = products.size
            stockValue = products.sumOf { it.quantity * it.cost_price }
            lowStock = products.filter { it.quantity <= it.minimum_stock }
                .sortedBy { it.quantity }
                .take(5)

            val open = Repo.debts(session.businessId).filter { it.balance_amount > 0 }
            debtTotal = open.sumOf { it.balance_amount }
            debtCustomers = open.map { it.customer_id }.distinct().size
            loaded = true
        } catch (e: Exception) {
            error = friendlyError(e)
        } finally {
            loading = false
        }
    }

    if (loading && !loaded && error == null) { LoadingBox(); return }
    if (error != null && !loaded) { ErrorBox(error!!) { reload++ }; return }

    val firstName = session.member.full_name.trim().split(" ").firstOrNull().orEmpty()
    val now = LocalDate.now()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        // ---------- Kichwa ----------
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "BIASHARAPESA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandGreen,
                    letterSpacing = 2.sp
                )
                Text(
                    if (firstName.isBlank()) "Habari!" else "Habari, $firstName",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Navy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "Hii ndiyo hali ya ${session.businessName} leo.",
                    fontSize = 13.sp,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            AccountBadge(session, onSwitchBusiness, onLogout)
        }

        Spacer(Modifier.height(18.dp))

        // ---------- Bango la kijani ----------
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(BrandGreen)
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "LEO • ${now.dayOfMonth} ${MonthsSw[now.monthValue - 1]}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.85f),
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("Kila mauzo yahesabike.", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Endelea kufuatilia pesa yako kwa ujasiri.",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                Icon(
                    Icons.AutoMirrored.Filled.TrendingUp,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // ---------- Takwimu ----------
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                Icons.Default.Payments, GreenSoft, BrandGreen,
                "Mauzo ya leo", moneyShort(todaySales),
                if (todayCount == 1) "Mauzo 1" else "Mauzo $todayCount",
                BrandGreen, Modifier.weight(1f), onOpenSales
            )
            MetricCard(
                Icons.Default.Inventory2, SlateSoft, Navy,
                "Thamani ya stock", moneyShort(stockValue),
                "$productCount bidhaa",
                BrandGreen, Modifier.weight(1f), onOpenStock
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                Icons.Default.AccountBalanceWallet, AmberSoft, Amber,
                "Madeni", moneyShort(debtTotal),
                "$debtCustomers wateja",
                BrandGreen, Modifier.weight(1f), onOpenDebts
            )
            MetricCard(
                Icons.AutoMirrored.Filled.ShowChart, PurpleSoft, Purple,
                "Faida ya mwezi", moneyShort(monthProfit),
                "Kabla ya gharama nyingine",
                BrandGreen, Modifier.weight(1f), null
            )
        }

        // ---------- Vitendo vya haraka ----------
        Spacer(Modifier.height(22.dp))
        Text("Vitendo vya haraka", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Navy)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth()) {
            QuickAction(Icons.Default.AddShoppingCart, "Ongeza mauzo", Modifier.weight(1f), onNewSale)
            if (session.isOwner) {
                QuickAction(Icons.Default.AddBox, "Ongeza bidhaa", Modifier.weight(1f), onAddProduct)
            }
            QuickAction(Icons.Default.PersonAdd, "Rekodi deni", Modifier.weight(1f), onOpenDebts)
        }

        // ---------- Bidhaa zinazokaribia kuisha ----------
        Spacer(Modifier.height(22.dp))
        SectionHeader("Bidhaa zinazokaribia kuisha", "Angalia stock", onOpenStock)
        Spacer(Modifier.height(10.dp))
        WhiteCard {
            if (lowStock.isEmpty()) {
                EmptyText("Bidhaa zote zina stock ya kutosha.")
            } else {
                lowStock.forEachIndexed { i, p ->
                    if (i > 0) HorizontalDivider(color = CardBorder)
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconTile(Icons.Default.Inventory2, AmberSoft, Amber, 40)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.name, fontWeight = FontWeight.SemiBold, color = Navy, fontSize = 15.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${money(p.selling_price)} • ${p.unit}", color = Muted, fontSize = 12.sp)
                        }
                        Pill(
                            if (p.quantity <= 0) "Imeisha" else "${qty(p.quantity)} zimebaki",
                            if (p.quantity <= 0) RedBad else Amber,
                            if (p.quantity <= 0) Color(0xFFFDE8E8) else AmberSoft
                        )
                    }
                }
            }
        }

        // ---------- Mauzo ya hivi karibuni ----------
        Spacer(Modifier.height(22.dp))
        SectionHeader("Mauzo ya hivi karibuni", "Yote", onOpenSales)
        Spacer(Modifier.height(10.dp))
        WhiteCard {
            if (recent.isEmpty()) {
                EmptyText("Hakuna mauzo mwezi huu bado. Bofya \"Ongeza mauzo\".")
            } else {
                recent.forEachIndexed { i, s ->
                    if (i > 0) HorizontalDivider(color = CardBorder)
                    RecentSaleLine(s, itemsBySale[s.id].orEmpty())
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

private fun isToday(iso: String): Boolean =
    runCatching {
        java.time.OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.systemDefault()).toLocalDate() == LocalDate.now()
    }.getOrElse { iso.take(10) == LocalDate.now().toString() }

@Composable
private fun AccountBadge(
    session: AppSession,
    onSwitchBusiness: (String) -> Unit,
    onLogout: () -> Unit
) {
    var open by remember { mutableStateOf(false) }
    val initial = session.businessName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "B"
    Box {
        Box(
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Navy)
                .clickable { open = true },
            contentAlignment = Alignment.Center
        ) {
            Text(initial, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            Text(
                session.member.full_name + if (session.isOwner) " · Mmiliki" else " · Muuzaji",
                fontSize = 12.sp,
                color = Muted,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
            if (session.businesses.size > 1) {
                HorizontalDivider()
                Text(
                    "Badili biashara",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
                session.businesses.forEach { b ->
                    DropdownMenuItem(
                        text = { Text(b.name) },
                        trailingIcon = {
                            if (b.id == session.businessId) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = BrandGreen)
                            }
                        },
                        onClick = {
                            open = false
                            if (b.id != session.businessId) onSwitchBusiness(b.id)
                        }
                    )
                }
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text("Toka") },
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                onClick = {
                    open = false
                    onLogout()
                }
            )
        }
    }
}

@Composable
private fun IconTile(icon: ImageVector, bg: Color, tint: Color, sizeDp: Int = 44) {
    Box(
        Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size((sizeDp * 0.5).dp))
    }
}

@Composable
private fun MetricCard(
    icon: ImageVector,
    tileBg: Color,
    tileTint: Color,
    title: String,
    value: String,
    sub: String,
    subColor: Color,
    modifier: Modifier,
    onClick: (() -> Unit)?
) {
    Card(
        modifier = modifier.let { if (onClick != null) it.clickable { onClick() } else it },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.padding(16.dp)) {
            IconTile(icon, tileBg, tileTint)
            Spacer(Modifier.height(14.dp))
            Text(title, fontSize = 13.sp, color = Muted)
            Spacer(Modifier.height(2.dp))
            Text(value, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Navy, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Text(sub, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = subColor, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuickAction(icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(GreenSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Navy)
    }
}

@Composable
private fun SectionHeader(title: String, action: String, onAction: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Navy, modifier = Modifier.weight(1f))
        Text(
            action,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = BrandGreen,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onAction() }
                .padding(horizontal = 6.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun Pill(text: String, fg: Color, bg: Color) {
    Text(
        text,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = fg,
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
private fun RecentSaleLine(s: SaleRow, items: List<SaleItemRow>) {
    val title = when {
        items.isEmpty() -> s.sale_number
        items.size == 1 -> items[0].product_name_snapshot.ifBlank { s.sale_number }
        else -> items[0].product_name_snapshot.ifBlank { s.sale_number } + " +${items.size - 1}"
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(GreenSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = BrandGreen,
                modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = Navy, fontSize = 15.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                shortDate(s.sale_date) + (s.seller_name_snapshot?.let { " • $it" } ?: ""),
                color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(money(s.total_amount), fontWeight = FontWeight.Bold, color = BrandGreen, fontSize = 14.sp)
            if (s.balance_amount > 0) {
                Text("Deni ${money(s.balance_amount)}", color = Amber, fontSize = 11.sp)
            } else {
                Text("Imelipwa", color = Muted, fontSize = 11.sp)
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
        Column(horizontalAlignment = Alignment.End) {
            Text(money(s.total_amount), fontWeight = FontWeight.Bold, color = TextDark, fontSize = 14.sp)
            if (s.balance_amount > 0) {
                Text("Deni ${money(s.balance_amount)}", color = RedBad, fontSize = 12.sp)
            } else {
                Text("Imelipwa", color = GreenOk, fontSize = 12.sp)
            }
        }
    }
}
