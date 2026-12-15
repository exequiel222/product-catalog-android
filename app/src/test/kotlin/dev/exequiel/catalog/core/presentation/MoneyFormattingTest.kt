package dev.exequiel.catalog.core.presentation

import dev.exequiel.catalog.core.domain.model.Money
import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormattingTest {

    @Test
    fun `an amount with cents always shows two decimals`() {
        assertEquals("$ 109,95", Money(10995).toArsText())
        assertEquals("$ 22,30", Money(2230).toArsText())
    }

    @Test
    fun `a whole amount shows no decimals`() {
        assertEquals("$ 55", Money(5500).toArsText())
    }

    @Test
    fun `thousands are grouped with a dot`() {
        assertEquals("$ 1.234.567,89", Money(123456789).toArsText())
    }
}
