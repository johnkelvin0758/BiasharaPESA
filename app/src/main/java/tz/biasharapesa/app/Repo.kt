package tz.biasharapesa.app

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.LocalDate
import java.time.ZoneId

object Repo {

    private fun uid(): String? = supabase.auth.currentUserOrNull()?.id

    fun startOfDayIso(daysBack: Long = 0): String =
        LocalDate.now()
            .minusDays(daysBack)
            .atStartOfDay(ZoneId.systemDefault())
            .toOffsetDateTime()
            .toString()

    fun today(): String = LocalDate.now().toString()

    // ---------- Biashara ----------

    /**
     * Inapakia biashara zote ambazo mtumiaji ni mwanachama hai, kwa mpangilio thabiti
     * (ya zamani kwanza). Ikiwa mtumiaji alichagua biashara awali, hiyo ndiyo hufunguliwa.
     */
    suspend fun loadSession(preferredBusinessId: String? = null): AppSession? {
        val userId = uid() ?: return null
        val memberships = supabase.from("business_members").select {
            filter {
                eq("user_id", userId)
                eq("is_active", true)
            }
            order("created_at", Order.ASCENDING)
        }.decodeList<MemberRow>()
        if (memberships.isEmpty()) return null

        val names = supabase.from("business_settings").select {
            filter { isIn("business_id", memberships.map { it.business_id }.distinct()) }
        }.decodeList<BusinessSettingsRow>().associate { it.business_id to it.business_name }

        val options = memberships
            .distinctBy { it.business_id }
            .map { m ->
                BusinessOption(
                    id = m.business_id,
                    name = names[m.business_id]?.takeIf { it.isNotBlank() } ?: "Biashara yangu"
                )
            }

        val member = memberships.firstOrNull { it.business_id == preferredBusinessId }
            ?: memberships.first()

        return AppSession(
            businessId = member.business_id,
            businessName = options.first { it.id == member.business_id }.name,
            member = member,
            businesses = options
        )
    }

    suspend fun createBusiness(name: String, phone: String, email: String, address: String) {
        val userId = uid() ?: throw IllegalStateException("Ingia kwanza")
        supabase.from("businesses").insert(
            BusinessInsert(
                owner_id = userId,
                business_name = name.trim(),
                phone = phone.trim().ifBlank { null },
                email = email.trim().ifBlank { null },
                address = address.trim().ifBlank { null }
            )
        )
    }

    // ---------- Wauzaji ----------

    suspend fun members(businessId: String): List<MemberRow> =
        supabase.from("business_members").select {
            filter { eq("business_id", businessId) }
            order("created_at", Order.ASCENDING)
        }.decodeList()

    suspend fun addSeller(businessId: String, name: String, phone: String) {
        supabase.from("business_members").insert(
            MemberInsert(
                business_id = businessId,
                full_name = name.trim(),
                phone = phone.trim().ifBlank { null },
                role = "seller"
            )
        )
    }

    suspend fun todayShifts(businessId: String): List<DailySellerRow> =
        supabase.from("daily_sellers").select {
            filter {
                eq("business_id", businessId)
                eq("work_date", today())
            }
        }.decodeList()

    suspend fun todaySellers(businessId: String): List<TodaySeller> {
        val shifts = todayShifts(businessId).filter { it.status == "active" }
        if (shifts.isEmpty()) return emptyList()
        val members = members(businessId).associateBy { it.id }
        return shifts.mapNotNull { s -> members[s.member_id]?.let { TodaySeller(s, it) } }
    }

    suspend fun startShift(businessId: String, memberId: String) {
        supabase.postgrest.rpc(
            "start_daily_seller",
            buildJsonObject {
                put("p_business_id", businessId)
                put("p_member_id", memberId)
            }
        )
    }

    suspend fun endShift(dailySellerId: String) {
        supabase.postgrest.rpc(
            "end_daily_seller",
            buildJsonObject { put("p_daily_seller_id", dailySellerId) }
        )
    }

    // ---------- Bidhaa / Stock ----------

    suspend fun products(businessId: String): List<ProductRow> =
        supabase.from("products").select {
            filter {
                eq("business_id", businessId)
                eq("is_active", true)
            }
            order("name", Order.ASCENDING)
        }.decodeList()

    suspend fun addProduct(
        businessId: String,
        name: String,
        costPrice: Double,
        sellingPrice: Double,
        openingQty: Double,
        minimumStock: Double,
        unit: String
    ) {
        val product = supabase.from("products").insert(
            ProductInsert(
                business_id = businessId,
                name = name.trim(),
                cost_price = costPrice,
                buying_price = costPrice,
                selling_price = sellingPrice,
                minimum_stock = minimumStock,
                unit = unit.trim().ifBlank { "piece" }
            )
        ) { select() }.decodeSingle<IdRow>()

        if (openingQty > 0) {
            try {
                addStock(businessId, product.id, "opening", openingQty, costPrice, "Stock ya mwanzo")
            } catch (e: Exception) {
                throw IllegalStateException(
                    "Bidhaa \"${name.trim()}\" imehifadhiwa, lakini idadi ya mwanzo haikuingia " +
                        "(${friendlyError(e)}). Bofya \"Stock\" kwenye bidhaa hiyo kuongeza idadi.",
                    e
                )
            }
        }
    }

    suspend fun addStock(
        businessId: String,
        productId: String,
        type: String,
        quantity: Double,
        unitCost: Double?,
        notes: String?
    ) {
        supabase.from("stock_movements").insert(
            StockMovementInsert(
                business_id = businessId,
                product_id = productId,
                movement_type = type,
                quantity = quantity,
                unit_cost = unitCost,
                notes = notes,
                created_by = uid()
            )
        )
    }

    // ---------- Wateja ----------

    suspend fun customers(businessId: String): List<CustomerRow> =
        supabase.from("customers").select {
            filter {
                eq("business_id", businessId)
                eq("is_active", true)
            }
            order("full_name", Order.ASCENDING)
        }.decodeList()

    suspend fun addCustomer(businessId: String, name: String, phone: String): CustomerRow =
        supabase.from("customers").insert(
            CustomerInsert(
                business_id = businessId,
                full_name = name.trim(),
                phone = phone.trim().ifBlank { null }
            )
        ) { select() }.decodeSingle()

    // ---------- Mauzo ----------

    suspend fun completeSale(
        businessId: String,
        dailySellerId: String,
        customerId: String?,
        cart: List<CartLine>,
        paymentMethod: String,
        paid: Double
    ): SaleResult {
        val params = buildJsonObject {
            put("p_business_id", businessId)
            put("p_daily_seller_id", dailySellerId)
            put("p_customer_id", customerId)
            put("p_items", buildJsonArray {
                cart.forEach { line ->
                    add(buildJsonObject {
                        put("product_id", line.product.id)
                        put("quantity", line.quantity)
                        put("unit_price", line.product.selling_price)
                    })
                }
            })
            put("p_payment_method", paymentMethod)
            put("p_paid", paid)
        }
        return supabase.postgrest.rpc("complete_sale", params).decodeAs<SaleResult>()
    }

    suspend fun sales(businessId: String, fromIso: String): List<SaleRow> =
        supabase.from("sales").select {
            filter {
                eq("business_id", businessId)
                gte("sale_date", fromIso)
            }
            order("sale_date", Order.DESCENDING)
            limit(500)
        }.decodeList()

    suspend fun saleItems(saleIds: List<String>): List<SaleItemRow> {
        if (saleIds.isEmpty()) return emptyList()
        return saleIds.chunked(80).flatMap { chunk ->
            supabase.from("sale_items").select {
                filter { isIn("sale_id", chunk) }
            }.decodeList<SaleItemRow>()
        }
    }

    // ---------- Madeni ----------

    suspend fun debts(businessId: String): List<DebtRow> =
        supabase.from("debts").select {
            filter { eq("business_id", businessId) }
            order("created_at", Order.DESCENDING)
            limit(500)
        }.decodeList()

    suspend fun payDebt(session: AppSession, debt: DebtRow, amount: Double, method: String) {
        supabase.from("debt_payments").insert(
            DebtPaymentInsert(
                debt_id = debt.id,
                business_id = session.businessId,
                customer_id = debt.customer_id,
                payment_method = method,
                amount = amount,
                recorded_by = session.member.id,
                received_by = session.member.id
            )
        )
    }

    // ---------- Matumizi ----------

    suspend fun expenses(businessId: String, fromIso: String): List<ExpenseRow> =
        supabase.from("expenses").select {
            filter {
                eq("business_id", businessId)
                gte("expense_date", fromIso)
            }
            order("expense_date", Order.DESCENDING)
        }.decodeList()

    suspend fun addExpense(businessId: String, amount: Double, description: String, method: String) {
        supabase.from("expenses").insert(
            ExpenseInsert(
                business_id = businessId,
                amount = amount,
                description = description.trim().ifBlank { null },
                payment_method = method
            )
        )
    }
}
