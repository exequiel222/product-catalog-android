package dev.exequiel.catalog.feature.exchangerate.domain.model

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.math.BigDecimal

class ExchangeRateModelTest {

    private fun usdToArs(rate: String) = ExchangeRateModel(CurrencyModel.USD, CurrencyModel.ARS, BigDecimal(rate))

    @Test
    fun `converts dollars to pesos`() {
        assertEquals(MoneyModel(18196725, CurrencyModel.ARS), usdToArs("1655").convert(MoneyModel(10995, CurrencyModel.USD)))
    }

    @Test
    fun `rounds half up to the cent`() {
        assertEquals(MoneyModel(1656, CurrencyModel.ARS), usdToArs("1655.5").convert(MoneyModel(1, CurrencyModel.USD)))
        assertEquals(MoneyModel(1655, CurrencyModel.ARS), usdToArs("1655.4").convert(MoneyModel(1, CurrencyModel.USD)))
    }

    @Test
    fun `only converts its source currency`() {
        assertThrows(IllegalArgumentException::class.java) {
            usdToArs("1655").convert(MoneyModel(100, CurrencyModel.ARS))
        }
    }

    @Test
    fun `the rate has to be positive`() {
        assertThrows(IllegalArgumentException::class.java) { usdToArs("0") }
    }
}
