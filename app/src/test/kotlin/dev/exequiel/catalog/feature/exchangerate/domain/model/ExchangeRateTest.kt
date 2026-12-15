package dev.exequiel.catalog.feature.exchangerate.domain.model

import dev.exequiel.catalog.core.domain.model.Currency
import dev.exequiel.catalog.core.domain.model.Money
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.math.BigDecimal

class ExchangeRateTest {

    private fun usdToArs(rate: String) = ExchangeRate(Currency.USD, Currency.ARS, BigDecimal(rate))

    @Test
    fun `converts dollars to pesos`() {
        assertEquals(Money(18196725, Currency.ARS), usdToArs("1655").convert(Money(10995, Currency.USD)))
    }

    @Test
    fun `rounds half up to the cent`() {
        assertEquals(Money(1656, Currency.ARS), usdToArs("1655.5").convert(Money(1, Currency.USD)))
        assertEquals(Money(1655, Currency.ARS), usdToArs("1655.4").convert(Money(1, Currency.USD)))
    }

    @Test
    fun `only converts its source currency`() {
        assertThrows(IllegalArgumentException::class.java) {
            usdToArs("1655").convert(Money(100, Currency.ARS))
        }
    }

    @Test
    fun `the rate has to be positive`() {
        assertThrows(IllegalArgumentException::class.java) { usdToArs("0") }
    }
}
