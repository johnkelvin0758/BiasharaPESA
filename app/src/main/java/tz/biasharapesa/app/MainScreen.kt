package tz.biasharapesa.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.launch

@Composable
fun MainScreen() {
    val status by supabase.auth.sessionStatus.collectAsState()
    when (status) {
        is SessionStatus.Initializing -> LoadingBox()
        is SessionStatus.Authenticated -> BusinessGate()
        else -> AuthScreen()
    }
}

@Composable
private fun BusinessGate() {
    var session by remember { mutableStateOf<AppSession?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableIntStateOf(0) }

    LaunchedEffect(reload) {
        loading = true
        error = null
        try {
            session = Repo.loadSession(AppPrefs.selectedBusinessId)
            session?.let { AppPrefs.selectedBusinessId = it.businessId }
        } catch (e: Exception) {
            error = friendlyError(e)
        } finally {
            loading = false
        }
    }

    val current = session
    when {
        loading -> LoadingBox("Inapakia biashara yako...")
        error != null -> ErrorBox(error!!) { reload++ }
        current == null -> BusinessSetupScreen(onCreated = { reload++ })
        else -> AppShell(
            session = current,
            onSwitchBusiness = { id ->
                AppPrefs.selectedBusinessId = id
                reload++
            }
        )
    }
}

@Composable
private fun AppShell(session: AppSession, onSwitchBusiness: (String) -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showPos by remember { mutableStateOf(false) }
    var openAddProduct by remember { mutableStateOf(false) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var confirmLogout by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (showPos) {
        BackHandler { showPos = false }
        PosScreen(
            session = session,
            onClose = { showPos = false },
            onCompleted = {
                refreshKey++
            }
        )
        return
    }

    BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    val tabs = listOf("Mwanzo", "Mauzo", "Stock", "Madeni", "Ripoti")

    Scaffold(
        containerColor = Bg,
        topBar = {
            if (selectedTab != 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Bg)
                        .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(session.businessName, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
                        Text(
                            session.member.full_name + if (session.isOwner) " · Mmiliki" else " · Muuzaji",
                            fontSize = 12.sp,
                            color = Muted
                        )
                    }
                    IconButton(onClick = { confirmLogout = true }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Toka", tint = Muted)
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = when (index) {
                                    0 -> Icons.Default.Dashboard
                                    1 -> Icons.AutoMirrored.Filled.ReceiptLong
                                    2 -> Icons.Default.Inventory2
                                    3 -> Icons.Default.AccountBalanceWallet
                                    else -> Icons.Default.Insights
                                },
                                contentDescription = title
                            )
                        },
                        label = {
                            Text(
                                title,
                                fontSize = 11.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BrandGreen,
                            selectedTextColor = BrandGreen,
                            indicatorColor = GreenSoft,
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Bg)
                .padding(padding)
        ) {
            when (selectedTab) {
                0 -> DashboardScreen(
                    session = session,
                    refreshKey = refreshKey,
                    onNewSale = { showPos = true },
                    onAddProduct = {
                        openAddProduct = true
                        selectedTab = 2
                    },
                    onOpenStock = { selectedTab = 2 },
                    onOpenSales = { selectedTab = 1 },
                    onOpenDebts = { selectedTab = 3 },
                    onSwitchBusiness = onSwitchBusiness,
                    onLogout = { confirmLogout = true }
                )
                1 -> SalesScreen(session, refreshKey, onOpenPos = { showPos = true })
                2 -> StockScreen(
                    session = session,
                    refreshKey = refreshKey,
                    openAdd = openAddProduct,
                    onAddOpened = { openAddProduct = false }
                )
                3 -> DebtsScreen(session, refreshKey)
                else -> ReportsScreen(session, refreshKey)
            }
        }
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Toka kwenye akaunti?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmLogout = false
                    scope.launch { runCatching { supabase.auth.signOut() } }
                }) { Text("Toka") }
            },
            dismissButton = {
                TextButton(onClick = { confirmLogout = false }) { Text("Hapana") }
            }
        )
    }
}
