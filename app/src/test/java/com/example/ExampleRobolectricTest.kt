package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.InitialCatalog
import com.example.data.model.OrderLineItem
import com.example.data.repository.MvsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches MVS Healthcare`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("MVS Healthcare", appName)
    }

    @Test
    fun `initial catalog has 12 healthcare products with valid discounts`() {
        val catalog = InitialCatalog.seedProducts()
        assertEquals(12, catalog.size)
        assertTrue(catalog.all { it.sellingPrice in 1..it.mrp })
        assertTrue(catalog.all { it.discountPercent in 1..99 })
    }

    @Test
    fun `order line items serialize and deserialize cleanly`() {
        val items = listOf(
            OrderLineItem(
                productId = "mvs-prod-01",
                title = "Automatic Digital Blood Pressure Monitor",
                variant = "Standard Unit",
                quantity = 2,
                unitPrice = 1299,
                unitMrp = 2499,
                imageUri = "drawable:prod_bp_monitor"
            )
        )
        val json = MvsRepository.serializeOrderItems(items)
        val parsed = MvsRepository.parseOrderItems(json)
        assertEquals(items, parsed)
    }
}
