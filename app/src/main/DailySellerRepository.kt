package tz.biasharapesa.app

import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable

@Serializable
data class DailySellerRow(
    val id: String,
    val member_id: String
)

class DailySellerRepository {

    suspend fun getTodaySellers(): List<DailySellerRow> {
        return supabase
            .from("daily_sellers")
            .select()
            .decodeList<DailySellerRow>()
    }
}
