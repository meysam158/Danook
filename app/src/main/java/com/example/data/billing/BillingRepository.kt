package com.example.data.billing

/**
 * Clean monetization interface for Iranian Android app stores.
 * VIP unlocks Units 2+ across all subjects. Unit 1 of every subject is always Free.
 * Purchase actions are strictly restricted to the Parent Area behind the Parental Gate.
 */
enum class BillingStore(val id: String, val labelPersian: String) {
    CAFE_BAZAAR("cafebazaar", "کافه‌بازار"),
    MYKET("myket", "مایکت")
}

data class VipProduct(
    val sku: String,
    val titlePersian: String,
    val descriptionPersian: String,
    val priceLabelPersian: String
)

sealed class BillingResult {
    data class GatewayNotActive(val messagePersian: String) : BillingResult()
    data class Error(val messagePersian: String) : BillingResult()
    data object AlreadyOwned : BillingResult()
    data object Success : BillingResult()
}

interface BillingRepository {
    val store: BillingStore
    val isConfigured: Boolean
    val products: List<VipProduct>
    suspend fun purchaseVip(sku: String): BillingResult
    suspend fun restorePurchases(): BillingResult
}

private fun gatewayInactiveMessage(store: BillingStore): String =
    "درگاه پرداخت ${store.labelPersian} هنوز فعال نیست."

val defaultDanookVipProducts = listOf(
    VipProduct(
        sku = "danook_vip_all_grades",
        titlePersian = "اشتراک کامل دانوک (همه پایه‌ها)",
        descriptionPersian = "دسترسی کامل به تمام فصل‌های بعدی اول تا ششم، داستان‌های جدید و به‌روزرسانی‌های آفلاین.",
        priceLabelPersian = "قابل تنظیم در پنل کافه‌بازار / مایکت"
    ),
    VipProduct(
        sku = "danook_vip_grade1",
        titlePersian = "بسته کامل پایه اول",
        descriptionPersian = "باز شدن تمام فصل‌های فارسی، ریاضی، علوم و قرآن پایه اول دبستان.",
        priceLabelPersian = "قابل تنظیم در پنل کافه‌بازار / مایکت"
    )
)

/**
 * Cafe Bazaar (Poolakey) billing placeholder — FAIL-SAFE.
 * [rsaPublicKey] is accepted for future wiring but intentionally unused:
 * isConfigured stays false and every purchase returns GatewayNotActive until
 * the Poolakey SDK is integrated per docs/BILLING.md.
 * NEVER fakes a successful purchase.
 */
class CafeBazaarBillingImpl(
    private val rsaPublicKey: String = ""
) : BillingRepository {
    override val store: BillingStore = BillingStore.CAFE_BAZAAR

    // Fail-safe: stays false until the real store SDK is integrated and
    // verified (see docs/BILLING.md). A key alone must never enable sales.
    override val isConfigured: Boolean = false
    override val products: List<VipProduct> = defaultDanookVipProducts

    override suspend fun purchaseVip(sku: String): BillingResult {
        if (products.none { it.sku == sku }) {
            return BillingResult.Error("این بسته در دانوک وجود ندارد.")
        }
        return BillingResult.GatewayNotActive(gatewayInactiveMessage(store))
    }

    override suspend fun restorePurchases(): BillingResult {
        return BillingResult.GatewayNotActive(gatewayInactiveMessage(store))
    }
}

/**
 * Myket (IAB) billing placeholder — FAIL-SAFE.
 * [rsaPublicKey] is accepted for future wiring but intentionally unused:
 * isConfigured stays false and every purchase returns GatewayNotActive until
 * the Myket billing SDK is integrated per docs/BILLING.md.
 * NEVER fakes a successful purchase.
 */
class MyketBillingImpl(
    private val rsaPublicKey: String = ""
) : BillingRepository {
    override val store: BillingStore = BillingStore.MYKET

    // Fail-safe: stays false until the real store SDK is integrated and
    // verified (see docs/BILLING.md). A key alone must never enable sales.
    override val isConfigured: Boolean = false
    override val products: List<VipProduct> = defaultDanookVipProducts

    override suspend fun purchaseVip(sku: String): BillingResult {
        if (products.none { it.sku == sku }) {
            return BillingResult.Error("این بسته در دانوک وجود ندارد.")
        }
        return BillingResult.GatewayNotActive(gatewayInactiveMessage(store))
    }

    override suspend fun restorePurchases(): BillingResult {
        return BillingResult.GatewayNotActive(gatewayInactiveMessage(store))
    }
}
