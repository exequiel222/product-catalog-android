package dev.exequiel.catalog.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MoneyModelTest {

    @Test
    fun `an amount with decimals is converted to cents without rounding errors`() {
        assertEquals(MoneyModel(10995, CurrencyModel.USD), MoneyModel.of(109.95, CurrencyModel.USD))
        assertEquals(MoneyModel(30, CurrencyModel.USD), MoneyModel.of(0.1 + 0.2, CurrencyModel.USD))
    }

    @Test
    fun `amounts are added and multiplied in cents`() {
        assertEquals(MoneyModel(1500, CurrencyModel.ARS), MoneyModel(1000, CurrencyModel.ARS) + MoneyModel(500, CurrencyModel.ARS))
        assertEquals(MoneyModel(3297, CurrencyModel.ARS), MoneyModel(1099, CurrencyModel.ARS) * 3)
    }

    @Test
    fun `amounts in different currencies cannot be added`() {
        assertThrows(IllegalArgumentException::class.java) {
            MoneyModel(100, CurrencyModel.USD) + MoneyModel(100, CurrencyModel.ARS)
        }
    }

    @Test
    fun `every amount with up to two decimals becomes exactly its cents`() {
        // Así llegan los precios de la API: un Double con hasta dos decimales.
        for (cents in 0L..1_000_000L) {
            assertEquals(cents, MoneyModel.of(cents / 100.0, CurrencyModel.USD).cents)
        }
    }
}
