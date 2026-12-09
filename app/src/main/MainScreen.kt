package tz.biasharapesa.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun MainScreen() {

    var loggedIn by remember {
        mutableStateOf(
            AuthRepository().isLoggedIn()
        )
    }

    if (!loggedIn) {

        AuthScreen(
            onLoggedIn = {
                loggedIn = true
            }
        )

        return
    }

    var selectedTab by remember {
        mutableIntStateOf(0)
    }

    var showPos by remember {
        mutableStateOf(false)
    }

    val tabs = listOf(
        "Mwanzo",
        "Mauzo",
        "Stock",
        "Madeni",
        "Ripoti"
    )

    if (showPos) {

        PosScreen()

    } else {

        Scaffold(
            bottomBar = {
                NavigationBar {

                    tabs.forEachIndexed { index, title ->

                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = {
                                selectedTab = index
                            },
                            icon = {
                                Icon(
                                    imageVector = when (index) {
                                        0 -> Icons.Default.Home
                                        1 -> Icons.Default.ShoppingCart
                                        2 -> Icons.Default.Inventory
                                        3 -> Icons.Default.ReceiptLong
                                        else -> Icons.Default.Assessment
                                    },
                                    contentDescription = title
                                )
                            },
                            label = {
                                Text(title)
                            }
                        )
                    }
                }
            }
        ) { paddingValues ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {

                when (selectedTab) {

                    0 -> DashboardScreen()

                    1 -> SalesScreen(
                        onOpenPos = {
                            showPos = true
                        }
                    )

                    2 -> Text("Stock")

                    3 -> Text("Madeni")

                    4 -> Text("Ripoti")
                }
            }
        }
    }
}
