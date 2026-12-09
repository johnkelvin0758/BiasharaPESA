package tz.biasharapesa.app

import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable

@Serializable
data class BusinessRow(
    val id: String,
    val business_name: String,
    val phone: String?,
    val city: String?
)

class BusinessRepository {

    suspend fun createBusiness(
        businessName: String,
        phone: String,
        city: String
    ): BusinessRow {

        return supabase
            .from("business")
            .insert(
                mapOf(
                    "business_name" to businessName,
                    "phone" to phone,
                    "city" to city
                )
            ) {
                select()
            }
            .decodeSingle()
    }
}
