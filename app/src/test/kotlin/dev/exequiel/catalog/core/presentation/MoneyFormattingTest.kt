package dev.exequiel.catalog.core.presentation

import dev.exequiel.catalog.core.domain.model.Currency
import dev.exequiel.catalog.core.domain.model.Money
import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormattingTest {

    @Test
    fun `an amount with cents always shows two decimals`() {
        assertEquals("$ 109,95", Money(10995, Currency.ARS).toDisplayText())
        assertEquals("$ 22,30", Money(2230, Currency.ARS).toDisplayText())
    }

    @Test
    fun `a whole amount shows no decimals`() {
        assertEquals("$ 55", Money(5500, Currency.ARS).toDisplayText())
    }

    @Test
    fun `thousands are grouped with a dot`() {
        assertEquals("$ 1.234.567,89", Money(123456789, Currency.ARS).toDisplayText())
    }

    @Test
    fun `dollars are shown with their own symbol`() {
        assertEquals("US$ 109,95", Money(10995, Currency.USD).toDisplayText())
    }
}
