package dev.exequiel.catalog.feature.exchangerate.data.mapper

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.feature.exchangerate.domain.model.ExchangeRateModel
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

class ExchangeRateMappersTest {

    @Test
    fun `a saved rate is read back with every decimal`() {
        val rate = ExchangeRateModel(CurrencyModel.USD, CurrencyModel.ARS, BigDecimal("1455.123456789012345678"))

        assertEquals(rate, rate.toEntity().toDomain())
    }
}
