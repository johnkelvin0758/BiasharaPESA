package tz.biasharapesa.app

import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class DailySellerRow(
    val id: String,
    val member_id: String
)

@Serializable
data class BusinessMemberRow(
    val id: String,
    val full_name: String,
    val phone: String?
)

class DailySellerRepository {

    suspend fun getTodaySellers(): List<DailySeller> {

        val today = LocalDate.now().toString()

        val dailySellers = supabase
            .from("daily_sellers")
            .select {
                filter {
                    eq("work_date", today)
                    eq("status", "active")
                }
            }
            .decodeList<DailySellerRow>()

        return dailySellers.mapNotNull { dailySeller ->

            val member = supabase
                .from("business_members")
                .select {
                    filter {
                        eq("id", dailySeller.member_id)
                    }
                }
                .decodeList<BusinessMemberRow>()
                .firstOrNull()

            member?.let {
                DailySeller(
                    id = dailySeller.id,
                    memberId = it.id,
                    name = it.full_name,
                    phone = it.phone ?: ""
                )
            }
        }
    }
}
