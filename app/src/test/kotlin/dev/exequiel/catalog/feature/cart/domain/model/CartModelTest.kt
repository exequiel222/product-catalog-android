package dev.exequiel.catalog.feature.cart.domain.model

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.catalog.testing.ProductSamples
import dev.exequiel.catalog.feature.catalog.testing.inArs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CartModelTest {

    // En pesos, con la cotización de los tests (1000): el anillo sale $ 10.990 y el disco $ 64.000.
    private val ring = ProductSamples.ring.inArs()
    private val hardDrive = ProductSamples.hardDrive.inArs()

    @Test
    fun `an item subtotal is the price times the quantity`() {
        assertEquals(MoneyModel(3_297_000, CurrencyModel.ARS), CartItemModel(ring, quantity = 3).subtotal)
    }

    @Test
    fun `an item cannot have zero units`() {
        assertThrows(IllegalArgumentException::class.java) { CartItemModel(ring, quantity = 0) }
    }

    @Test
    fun `totals add every unit and every subtotal`() {
        val cart = CartModel(listOf(CartItemModel(ring, 3), CartItemModel(hardDrive, 1)))

        assertEquals(4, cart.totalQuantity)
        assertEquals(MoneyModel(9_697_000, CurrencyModel.ARS), cart.total)
    }

    @Test
    fun `an empty cart totals zero pesos`() {
        val cart = CartModel(emptyList())

        assertTrue(cart.isEmpty)
        assertEquals(0, cart.totalQuantity)
        assertEquals(MoneyModel.zero(CurrencyModel.ARS), cart.total)
    }

    @Test
    fun `building a cart follows the catalog order and ignores unknown products`() {
        val products = listOf(ring, hardDrive)
        val quantities = mapOf(hardDrive.id to 1, ring.id to 2, 99 to 5)

        val cart = CartModel.of(products, quantities)

        assertEquals(listOf(CartItemModel(ring, 2), CartItemModel(hardDrive, 1)), cart.items)
    }
}
