package dev.exequiel.catalog.feature.exchangerate.data

import dev.exequiel.catalog.core.data.network.createRetrofit
import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.feature.exchangerate.data.remote.ExchangeRateApi
import dev.exequiel.catalog.feature.exchangerate.domain.model.ExchangeRateModel
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

class ExchangeRateRepositoryImplTest {

    private val server = MockWebServer()
    private lateinit var repository: ExchangeRateRepositoryImpl

    @Before
    fun setUp() {
        server.start()
        val api = createRetrofit(baseUrl = server.url("/").toString()).create(ExchangeRateApi::class.java)
        repository = ExchangeRateRepositoryImpl(api)
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun okResponse() = MockResponse.Builder().body(OFFICIAL_DOLLAR_JSON).build()

    @Test
    fun `uses the selling price as pesos per dollar`() = runTest {
        server.enqueue(okResponse())

        assertEquals(
            ExchangeRateModel(from = CurrencyModel.USD, to = CurrencyModel.ARS, rate = BigDecimal.valueOf(1655.5)),
            repository.getUsdToArsRate(),
        )
    }

    @Test
    fun `the rate is requested only once`() = runTest {
        server.enqueue(okResponse())

        repository.getUsdToArsRate()
        repository.getUsdToArsRate()

        assertEquals(1, server.requestCount)
    }

    @Test
    fun `a failure is not cached, so the next request tries again`() = runTest {
        server.enqueue(MockResponse.Builder().code(503).build())
        server.enqueue(okResponse())

        val error = (runCatching { repository.getUsdToArsRate() }.exceptionOrNull() as AppException).error
        val rate = repository.getUsdToArsRate()

        assertEquals(AppError.Server(503), error)
        assertEquals(BigDecimal.valueOf(1655.5), rate.rate)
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
