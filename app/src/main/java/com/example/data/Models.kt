package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class DiscountType(val labelPt: String) {
    FIXED_BRL("Valor em R$"),
    PERCENT("Porcentagem %"),
    ANY("Qualquer desconto");

    companion object {
        fun fromRaw(raw: String?): DiscountType =
            entries.firstOrNull { it.name == raw } ?: ANY
    }
}

enum class StoreBrand(
    val displayName: String,
    val shortBadge: String,
    val storeUrl: String
) {
    MERCADO_LIVRE("Mercado Livre", "ML", "https://www.mercadolivre.com.br"),
    AMAZON("Amazon", "a", "https://www.amazon.com.br"),
    SHOPEE("Shopee", "S", "https://shopee.com.br"),
    ALIEXPRESS("AliExpress", "Ali", "https://pt.aliexpress.com"),
    IFOOD("iFood", "iF", "https://www.ifood.com.br"),
    CASAS_BAHIA("Casas Bahia", "CB", "https://www.casasbahia.com.br"),
    MAGALU("Magalu", "M", "https://www.magazineluiza.com.br");

    companion object {
        fun fromName(name: String): StoreBrand? =
            entries.firstOrNull { it.displayName.equals(name.trim(), ignoreCase = true) }
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val pushEnabled: Boolean = true,
    val urgentOnly: Boolean = false,
    val totalCopiedCount: Long = 0L,
    val estimatedSavingsBrl: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CouponAlertRule(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val store: String = "Todas",
    val category: String = "Geral",
    val keyword: String? = null,
    val minDiscountValue: Double = 0.0,
    val discountType: String = DiscountType.ANY.name,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun ruleSummary(): String {
        val type = DiscountType.fromRaw(discountType)
        return when {
            type == DiscountType.FIXED_BRL && minDiscountValue > 0.0 ->
                "(Descontos > R$${minDiscountValue.toInt()})"
            type == DiscountType.PERCENT && minDiscountValue > 0.0 ->
                "(Descontos >= ${minDiscountValue.toInt()}%)"
            else -> "(Qualquer desconto)"
        }
    }
}

@Keep
@IgnoreExtraProperties
data class SavedCoupon(
    @DocumentId val id: String = "",
    val userId: String = "",
    val couponId: String = "",
    val store: String = "",
    val code: String = "",
    val discountLabel: String = "",
    val title: String = "",
    val subtitle: String = "",
    val category: String = "Geral",
    val storeUrl: String? = null,
    val expiresLabel: String = "Expira hoje",
    val successRate: Long = 95L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AlertNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val couponId: String = "",
    val alertRuleTitle: String = "",
    val store: String = "",
    val code: String = "",
    val headline: String = "",
    val read: Boolean = false,
    val urgent: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class LiveCoupon(
    val id: String,
    val store: StoreBrand,
    val code: String,
    val discountHighlight: String,
    val headlineSuffix: String,
    val heroTitle: String,
    val conditionText: String,
    val category: String,
    val tags: List<String>,
    val expiresLabel: String,
    val notifiedMinutesAgo: Int,
    val successRate: Int,
    val estimatedBrlSavings: Double,
    val discountPercent: Int?,
    val urgent: Boolean = false,
    val favoriteAlertTag: String? = null
) {
    val fullTitle: String
        get() = "${store.displayName} • $discountHighlight $headlineSuffix".trim()
}
