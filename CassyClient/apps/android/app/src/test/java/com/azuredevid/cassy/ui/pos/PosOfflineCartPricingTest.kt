package com.azuredevid.cassy.ui.pos

import com.azuredevid.cassy.data.local.OfflinePricingSnapshot
import com.azuredevid.cassy.data.model.CatalogProduct
import com.azuredevid.cassy.data.model.CatalogVariant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PosOfflineCartPricingTest {
    private val regular = CatalogVariant("regular", "Regular", price = 25_000, isDefault = true)
    private val large = CatalogVariant("large", "Large", price = 35_000)
    private val product = CatalogProduct(
        id = "coffee", name = "Coffee", categoryId = "drinks", categoryName = "Drinks",
        description = "", basePriceIdr = 25_000, imageUrl = "", prepStation = "BAR",
        variants = listOf(regular, large)
    )
    private val snapshot = OfflinePricingSnapshot(
        storeSlug = "outlet", catalogVersion = "catalog-one", devicePrefix = "POS",
        prices = mapOf(product.id to regular.price)
    )

    @Test
    fun rejectsVariantThatWouldSyncAsTheDefaultProduct() {
        val selected = CartItem(product, quantity = 2, variantId = large.id, unitPriceIdr = large.price)
        assertNull(estimateOfflineCart(snapshot, listOf(selected)))
        // Equal price still represents a different item and must not bypass the guard.
        assertNull(estimateOfflineCart(snapshot, listOf(selected.copy(unitPriceIdr = regular.price))))
        assertNull(estimateOfflineCart(snapshot, listOf(CartItem(product), selected)))
    }

    @Test
    fun keepsDefaultAndLegacyProductOnlyOrdersAvailable() {
        val selected = CartItem(product, quantity = 2, variantId = regular.id)
        assertEquals(50_000L, estimateOfflineCart(snapshot, listOf(selected))!!.cashDue)
        val legacy = CartItem(product.copy(variants = emptyList()))
        assertEquals(25_000L, estimateOfflineCart(snapshot, listOf(legacy))!!.cashDue)
    }
}
