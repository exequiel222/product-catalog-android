package dev.exequiel.catalog.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MoneyTest {

    @Test
    fun `an amount with decimals is converted to cents without rounding errors`() {
        assertEquals(Money(10995, Currency.USD), Money.of(109.95, Currency.USD))
        assertEquals(Money(30, Currency.USD), Money.of(0.1 + 0.2, Currency.USD))
    }

    @Test
    fun `amounts are added and multiplied in cents`() {
        assertEquals(Money(1500, Currency.ARS), Money(1000, Currency.ARS) + Money(500, Currency.ARS))
        assertEquals(Money(3297, Currency.ARS), Money(1099, Currency.ARS) * 3)
    }

    @Test
    fun `amounts in different currencies cannot be added`() {
        assertThrows(IllegalArgumentException::class.java) {
            Money(100, Currency.USD) + Money(100, Currency.ARS)
        }
    }
}
