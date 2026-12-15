package dev.exequiel.catalog.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyTest {

    @Test
    fun `an amount with decimals is converted to cents without rounding errors`() {
        assertEquals(Money(10995), Money.of(109.95))
        assertEquals(Money(30), Money.of(0.1 + 0.2))
    }

    @Test
    fun `amounts are added and multiplied in cents`() {
        assertEquals(Money(1500), Money(1000) + Money(500))
        assertEquals(Money(3297), Money(1099) * 3)
    }
}
