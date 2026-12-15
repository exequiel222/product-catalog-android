package dev.exequiel.catalog.core.presentation

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormattingTest {

    @Test
    fun `an amount with cents always shows two decimals`() {
        assertEquals("$ 109,95", MoneyModel(10995, CurrencyModel.ARS).toDisplayText())
        assertEquals("$ 22,30", MoneyModel(2230, CurrencyModel.ARS).toDisplayText())
    }

    @Test
    fun `a whole amount shows no decimals`() {
        assertEquals("$ 55", MoneyModel(5500, CurrencyModel.ARS).toDisplayText())
    }

    @Test
    fun `thousands are grouped with a dot`() {
        assertEquals("$ 1.234.567,89", MoneyModel(123456789, CurrencyModel.ARS).toDisplayText())
    }

    @Test
    fun `dollars are shown with their own symbol`() {
        assertEquals("US$ 109,95", MoneyModel(10995, CurrencyModel.USD).toDisplayText())
    }
}
