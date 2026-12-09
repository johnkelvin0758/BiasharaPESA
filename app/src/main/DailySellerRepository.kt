package tz.biasharapesa.app

import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class DailySellerRow(
    val id: String,
    val member_id: String
)

class DailySellerRepository {

    suspend fun getTodaySellers(): List<DailySellerRow> {

        val today = LocalDate.now().toString()

        return supabase
            .from("daily_sellers")
            .select {
                filter {
                    eq("work_date", today)
                    eq("status", "active")
                }
            }
            .decodeList<DailySellerRow>()
    }
}
