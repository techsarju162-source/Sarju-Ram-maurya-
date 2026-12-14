package com.example

import com.example.data.local.InitialCatalog
import com.example.data.model.OrderStatus
import com.example.ui.util.formatInr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `initial catalog has 12 healthcare products with valid discounts`() {
        val catalog = InitialCatalog.seedProducts()
        assertEquals(12, catalog.size)
        assertTrue(catalog.all { it.sellingPrice in 1..it.mrp })
        assertTrue(catalog.all { it.discountPercent in 1..99 })
    }

    @Test
    fun `formatInr formats Indian Rupees accurately`() {
        assertEquals("₹1,299", formatInr(1299))
        assertEquals("₹549", formatInr(549))
    }

    @Test
    fun `order status transitions progress sequentially`() {
        assertEquals(OrderStatus.PACKED, OrderStatus.ORDERED.next())
        assertEquals(OrderStatus.SHIPPED, OrderStatus.PACKED.next())
        assertEquals(OrderStatus.DELIVERED, OrderStatus.SHIPPED.next())
        assertEquals(OrderStatus.DELIVERED, OrderStatus.DELIVERED.next())
    }
}
