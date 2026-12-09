package tz.biasharapesa.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PosScreen() {

    var showSellerDialog by remember {
        mutableStateOf(false)
    }

    var selectedSeller by remember {
        mutableStateOf<SellerOption?>(null)
    }

    val sellers = listOf(
        SellerOption(
            id = "1",
            name = "Muuzaji wa Mfano 1",
            phone = "0712 000 001"
        ),
        SellerOption(
            id = "2",
            name = "Muuzaji wa Mfano 2",
            phone = "0712 000 002"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFD))
            .padding(16.dp)
    ) {

        Text(
            text = "Mauzo Mapya",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0058B1)
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "Muuzaji wa Leo",
                    fontSize = 14.sp,
                    color = Color(0xFF586474)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = selectedSeller?.name
                        ?: "Hakuna muuzaji amechaguliwa",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF111B28)
                )

                if (selectedSeller != null) {

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = selectedSeller!!.phone,
                        fontSize = 13.sp,
                        color = Color(0xFF586474)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        showSellerDialog = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (selectedSeller == null) {
                            "Chagua Muuzaji"
                        } else {
                            "Badilisha Muuzaji"
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "Bidhaa",
                    fontSize = 14.sp,
                    color = Color(0xFF586474)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Hakuna bidhaa imeongezwa",
                    fontSize = 16.sp,
                    color = Color(0xFF111B28)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        // Uchaguzi wa bidhaa utaongezwa hapa
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Ongeza Bidhaa")
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "Jumla ya Mauzo",
                    fontSize = 14.sp,
                    color = Color(0xFF586474)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "TSh 0",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111B28)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            OutlinedButton(
                onClick = {
                    // Njia ya malipo itaongezwa hapa
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Malipo")
            }

            Button(
                onClick = {
                    // Mauzo yatakamilishwa hapa
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Kamilisha")
            }
        }
    }

    if (showSellerDialog) {

        SellerSelectionDialog(
            sellers = sellers,

            onSellerSelected = { seller ->
                selectedSeller = seller
                showSellerDialog = false
            },

            onDismiss = {
                showSellerDialog = false
            }
        )
    }
}
