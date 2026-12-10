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
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
            session = Repo.loadSession()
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
        else -> AppShell(current)
    }
}

@Composable
private fun AppShell(session: AppSession) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showPos by remember { mutableStateOf(false) }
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

    val tabs = listOf("Mwanzo", "Mauzo", "Stock", "Madeni", "Ripoti")

    Scaffold(
        topBar = {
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
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = when (index) {
                                    0 -> Icons.Default.Home
                                    1 -> Icons.Default.ShoppingCart
                                    2 -> Icons.Default.Inventory
                                    3 -> Icons.AutoMirrored.Filled.ReceiptLong
                                    else -> Icons.Default.Assessment
                                },
                                contentDescription = title
                            )
                        },
                        label = { Text(title) }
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
                0 -> DashboardScreen(session, refreshKey, onNewSale = { showPos = true })
                1 -> SalesScreen(session, refreshKey, onOpenPos = { showPos = true })
                2 -> StockScreen(session, refreshKey)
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
