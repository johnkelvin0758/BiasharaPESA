package tz.biasharapesa.app

import kotlinx.serialization.Serializable

data class BusinessOption(
    val id: String,
    val name: String
)

data class AppSession(
    val businessId: String,
    val businessName: String,
    val member: MemberRow,
    val businesses: List<BusinessOption> = emptyList()
) {
    val isOwner: Boolean get() = member.role == "owner"
}

@Serializable
data class IdRow(val id: String)

@Serializable
data class MemberRow(
    val id: String,
    val business_id: String,
    val user_id: String? = null,
    val full_name: String = "",
    val phone: String? = null,
    val role: String = "seller",
    val is_active: Boolean = true,
    val created_at: String? = null
)

@Serializable
data class MemberInsert(
    val business_id: String,
    val full_name: String,
    val phone: String? = null,
    val role: String = "seller"
)

@Serializable
data class BusinessSettingsRow(
    val business_id: String,
    val business_name: String? = null
)

@Serializable
data class BusinessInsert(
    val owner_id: String,
    val business_name: String,
    val phone: String? = null,
    val email: String? = null,
    val address: String? = null
)

@Serializable
data class ProductRow(
    val id: String,
    val business_id: String,
    val name: String,
    val cost_price: Double = 0.0,
    val selling_price: Double = 0.0,
    val quantity: Double = 0.0,
    val minimum_stock: Double = 0.0,
    val unit: String = "piece",
    val is_active: Boolean = true
)

@Serializable
data class ProductInsert(
    val business_id: String,
    val name: String,
    val cost_price: Double,
    val buying_price: Double,
    val selling_price: Double,
    val minimum_stock: Double,
    val unit: String
)

@Serializable
data class StockMovementInsert(
    val business_id: String,
    val product_id: String,
    val movement_type: String,
    val quantity: Double,
    val unit_cost: Double? = null,
    val notes: String? = null,
    val created_by: String? = null
)

@Serializable
data class CustomerRow(
    val id: String,
    val full_name: String,
    val phone: String? = null
)

@Serializable
data class CustomerInsert(
    val business_id: String,
    val full_name: String,
    val phone: String? = null
)

@Serializable
data class DailySellerRow(
    val id: String,
    val business_id: String,
    val member_id: String,
    val work_date: String,
    val status: String,
    val start_time: String? = null
)

data class TodaySeller(
    val dailySeller: DailySellerRow,
    val member: MemberRow
)

@Serializable
data class SaleRow(
    val id: String,
    val sale_number: String,
    val sale_date: String,
    val total_amount: Double = 0.0,
    val paid_amount: Double = 0.0,
    val balance_amount: Double = 0.0,
    val status: String = "completed",
    val customer_id: String? = null,
    val seller_id: String? = null,
    val seller_name_snapshot: String? = null
)

@Serializable
data class SaleItemRow(
    val sale_id: String,
    val product_id: String,
    val product_name_snapshot: String = "",
    val quantity: Double = 0.0,
    val total_amount: Double = 0.0,
    val buying_price: Double = 0.0
)

@Serializable
data class SaleResult(
    val sale_id: String,
    val sale_number: String,
    val total: Double,
    val paid: Double,
    val balance: Double,
    val receipt_number: String? = null
)

@Serializable
data class DebtRow(
    val id: String,
    val sale_id: String,
    val customer_id: String,
    val original_amount: Double = 0.0,
    val paid_amount: Double = 0.0,
    val balance_amount: Double = 0.0,
    val status: String = "unpaid",
    val debt_date: String = "",
    val due_date: String? = null,
    val seller_name_snapshot: String? = null
)

@Serializable
data class DebtPaymentInsert(
    val debt_id: String,
    val business_id: String,
    val customer_id: String,
    val payment_method: String,
    val amount: Double,
    val recorded_by: String,
    val received_by: String? = null
)

@Serializable
data class ExpenseRow(
    val id: String,
    val amount: Double = 0.0,
    val description: String? = null,
    val payment_method: String? = null,
    val expense_date: String = ""
)

@Serializable
data class ExpenseInsert(
    val business_id: String,
    val amount: Double,
    val description: String? = null,
    val payment_method: String? = null
)

data class CartLine(
    val product: ProductRow,
    val quantity: Double
)
