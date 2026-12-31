package com.example

import com.example.data.billing.BillingResult
import com.example.data.billing.CafeBazaarBillingImpl
import com.example.data.billing.MyketBillingImpl
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Billing placeholders must never fake a purchase (see docs/BILLING.md). */
class BillingFailSafeTest {

    @Test
    fun `placeholders are never configured even with a key`() {
        assertFalse(CafeBazaarBillingImpl().isConfigured)
        assertFalse(CafeBazaarBillingImpl(rsaPublicKey = "dummy-key").isConfigured)
        assertFalse(MyketBillingImpl().isConfigured)
        assertFalse(MyketBillingImpl(rsaPublicKey = "dummy-key").isConfigured)
    }

    @Test
    fun `purchase and restore return gateway inactive, never success`() = runTest {
        listOf(CafeBazaarBillingImpl(), MyketBillingImpl()).forEach { billing ->
            val sku = billing.products.first().sku
            assertTrue(billing.purchaseVip(sku) is BillingResult.GatewayNotActive)
            assertTrue(billing.restorePurchases() is BillingResult.GatewayNotActive)
        }
    }

    @Test
    fun `unknown sku is an error`() = runTest {
        assertTrue(CafeBazaarBillingImpl().purchaseVip("no_such_sku") is BillingResult.Error)
        assertTrue(MyketBillingImpl().purchaseVip("no_such_sku") is BillingResult.Error)
    }
}
