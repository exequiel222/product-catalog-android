package dev.exequiel.catalog.feature.exchangerate.data

import dev.exequiel.catalog.core.data.network.createRetrofit
import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.feature.exchangerate.data.local.ExchangeRateEntity
import dev.exequiel.catalog.feature.exchangerate.data.remote.ExchangeRateApi
import dev.exequiel.catalog.feature.exchangerate.domain.model.ExchangeRateModel
import dev.exequiel.catalog.feature.exchangerate.testing.FakeExchangeRateApi
import dev.exequiel.catalog.feature.exchangerate.testing.FakeExchangeRateDao
import java.math.BigDecimal
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Test

class ExchangeRateRepositoryImplTest {

    private val api = FakeExchangeRateApi(sellingPrice = 1000.0)
    private val dao = FakeExchangeRateDao()
    private val repository = ExchangeRateRepositoryImpl(api = api, dao = dao)

    private fun usdToArs(rate: String) = ExchangeRateModel(CurrencyModel.USD, CurrencyModel.ARS, BigDecimal(rate))

    private fun saveRate(rate: String) {
        dao.rates[CurrencyModel.USD.name to CurrencyModel.ARS.name] =
            ExchangeRateEntity(fromCurrency = "USD", toCurrency = "ARS", rate = rate)
    }

    private fun savedRate(): String? = dao.rates[CurrencyModel.USD.name to CurrencyModel.ARS.name]?.rate

    private suspend fun errorOf(block: suspend () -> Unit): AppError =
        (runCatching { block() }.exceptionOrNull() as AppException).error

    @Test
    fun `with connection it uses the new rate and saves it`() = runTest {
        saveRate("900")

        assertEquals(usdToArs("1000.0"), repository.getUsdToArsRate())
        assertEquals("1000.0", savedRate())
    }

    @Test
    fun `without connection the last known rate is used`() = runTest {
        saveRate("900")
        api.isOffline = true

        assertEquals(usdToArs("900"), repository.getUsdToArsRate())
    }

    @Test
    fun `without connection and without a saved rate it fails`() = runTest {
        api.isOffline = true

        assertEquals(AppError.Network, errorOf { repository.getUsdToArsRate() })
    }

    @Test
    fun `uses the selling price of the api as pesos per dollar`() = runTest {
        MockWebServer().use { server ->
            server.start()
            server.enqueue(MockResponse.Builder().body(OFFICIAL_DOLLAR_JSON).build())
            val realApi = createRetrofit(baseUrl = server.url("/").toString()).create(ExchangeRateApi::class.java)

            assertEquals(usdToArs("1655.5"), ExchangeRateRepositoryImpl(realApi, dao).getUsdToArsRate())
        }
    }

    private companion object {
        val OFFICIAL_DOLLAR_JSON = """
            {
              "moneda": "USD",
              "casa": "oficial",
              "nombre": "Oficial",
              "compra": 1605,
              "venta": 1655.5,
              "fechaActualizacion": "2026-12-14T18:55:00.000Z"
            }
        """.trimIndent()
    }
}
