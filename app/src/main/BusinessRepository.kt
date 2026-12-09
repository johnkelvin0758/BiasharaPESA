package tz.biasharapesa.app

import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable

@Serializable
data class BusinessRow(
    val id: String,
    val owner_id: String,
    val business_name: String,
    val phone: String?,
    val email: String?,
    val address: String?
)

class BusinessRepository {

    suspend fun createBusiness(
        ownerId: String,
        businessName: String,
        phone: String,
        email: String,
        address: String
    ): BusinessRow {

        return supabase
            .from("businesses")
            .insert(
                mapOf(
                    "owner_id" to ownerId,
                    "business_name" to businessName,
                    "phone" to phone,
                    "email" to email,
                    "address" to address
                )
            ) {
                select()
            }
            .decodeSingle()
    }
}
