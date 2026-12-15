package dev.exequiel.catalog.feature.cart.domain.model

import dev.exequiel.catalog.core.domain.model.Currency
import dev.exequiel.catalog.core.domain.model.Money
import dev.exequiel.catalog.feature.catalog.testing.ProductSamples
import dev.exequiel.catalog.feature.catalog.testing.inArs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CartTest {

    // En pesos, con la cotización de los tests (1000): el anillo sale $ 10.990 y el disco $ 64.000.
    private val ring = ProductSamples.ring.inArs()
    private val hardDrive = ProductSamples.hardDrive.inArs()

    @Test
    fun `an item subtotal is the price times the quantity`() {
        assertEquals(Money(3_297_000, Currency.ARS), CartItem(ring, quantity = 3).subtotal)
    }

    @Test
    fun `an item cannot have zero units`() {
        assertThrows(IllegalArgumentException::class.java) { CartItem(ring, quantity = 0) }
    }

    @Test
    fun `totals add every unit and every subtotal`() {
        val cart = Cart(listOf(CartItem(ring, 3), CartItem(hardDrive, 1)))

        assertEquals(4, cart.totalQuantity)
        assertEquals(Money(9_697_000, Currency.ARS), cart.total)
    }

    @Test
    fun `an empty cart totals zero pesos`() {
        val cart = Cart(emptyList())

        assertTrue(cart.isEmpty)
        assertEquals(0, cart.totalQuantity)
        assertEquals(Money.zero(Currency.ARS), cart.total)
    }

    @Test
    fun `building a cart follows the catalog order and ignores unknown products`() {
        val products = listOf(ring, hardDrive)
        val quantities = mapOf(hardDrive.id to 1, ring.id to 2, 99 to 5)

        val cart = Cart.of(products, quantities)

        assertEquals(listOf(CartItem(ring, 2), CartItem(hardDrive, 1)), cart.items)
    }
}
