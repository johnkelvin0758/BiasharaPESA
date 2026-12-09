package tz.biasharapesa.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class SellerOption(
    val id: String,
    val name: String,
    val phone: String
)

@Composable
fun SellerSelectionDialog(
    sellers: List<SellerOption>,
    onSellerSelected: (SellerOption) -> Unit,
    onDismiss: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(
                text = "Chagua Muuzaji wa Leo",
                fontWeight = FontWeight.Bold
            )
        },

        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                if (sellers.isEmpty()) {

                    Text(
                        text = "Hakuna muuzaji aliyepangwa kwa leo."
                    )

                } else {

                    sellers.forEach { seller ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = seller.name,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Text(
                                    text = seller.phone
                                )
                            }

                            Button(
                                onClick = {
                                    onSellerSelected(seller)
                                }
                            ) {
                                Text("Chagua")
                            }
                        }
                    }
                }
            }
        },

        confirmButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Funga")
            }
        }
    )
}
