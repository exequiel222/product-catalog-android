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
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExchangeRateRepositoryImplTest {

    private val api = FakeExchangeRateApi(sellingPrice = 1000.0)
    private val dao = FakeExchangeRateDao()
    private val clock = TestTimeSource()

    // El pedido en segundo plano corre en backgroundScope, con el scheduler del test.
    // runCurrent lo ejecuta; advanceUntilIdle no, porque ignora las tareas de fondo.
    private fun TestScope.createRepository(api: ExchangeRateApi = this@ExchangeRateRepositoryImplTest.api) =
        ExchangeRateRepositoryImpl(api = api, dao = dao, appScope = backgroundScope, timeSource = clock)

    private fun usdToArs(rate: String) = ExchangeRateModel(CurrencyModel.USD, CurrencyModel.ARS, BigDecimal(rate))

    private fun saveRate(rate: String) {
        dao.rates[CurrencyModel.USD.name to CurrencyModel.ARS.name] =
            ExchangeRateEntity(fromCurrency = "USD", toCurrency = "ARS", rate = rate)
    }

    private fun savedRate(): String? = dao.rates[CurrencyModel.USD.name to CurrencyModel.ARS.name]?.rate

    private suspend fun errorOf(block: suspend () -> Unit): AppError =
        (runCatching { block() }.exceptionOrNull() as AppException).error

    @Test
    fun `the first time it waits for the api and saves the rate`() = runTest {
        val repository = createRepository()

        assertEquals(usdToArs("1000.0"), repository.getUsdToArsRate())
        assertEquals("1000.0", savedRate())
    }

    @Test
    fun `the first time without connection it fails`() = runTest {
        api.isOffline = true
        val repository = createRepository()

        assertEquals(AppError.Network, errorOf { repository.getUsdToArsRate() })
    }

    @Test
    fun `with a saved rate it answers right away and updates it in the background`() = runTest {
        saveRate("900")
        val repository = createRepository()

        assertEquals(usdToArs("900"), repository.getUsdToArsRate())
        runCurrent()

        assertEquals("1000.0", savedRate())
        assertEquals(usdToArs("1000.0"), repository.getUsdToArsRate())
    }

    @Test
    fun `if the update fails the last known rate is still used`() = runTest {
        saveRate("900")
        api.isOffline = true
        val repository = createRepository()

        assertEquals(usdToArs("900"), repository.getUsdToArsRate())
        runCurrent()

        assertEquals("900", savedRate())
        assertEquals(usdToArs("900"), repository.getUsdToArsRate())
    }

    @Test
    fun `a recent rate is not requested again`() = runTest {
        val repository = createRepository()

        repository.refreshUsdToArsRate()
        repository.getUsdToArsRate()
        repository.refreshUsdToArsRate()
        runCurrent()

        assertEquals(1, api.requestCount)
    }

    @Test
    fun `after a while it is requested again`() = runTest {
        val repository = createRepository()
        repository.refreshUsdToArsRate()

        clock += ExchangeRateRepositoryImpl.MAX_AGE + 1.minutes
        api.sellingPrice = 1100.0
        repository.getUsdToArsRate()
        runCurrent()

        assertEquals(2, api.requestCount)
        assertEquals("1100.0", savedRate())
    }

    @Test
    fun `uses the selling price of the api as pesos per dollar`() = runTest {
        MockWebServer().use { server ->
            server.start()
            server.enqueue(MockResponse.Builder().body(OFFICIAL_DOLLAR_JSON).build())
            val realApi = createRetrofit(baseUrl = server.url("/").toString()).create(ExchangeRateApi::class.java)

            assertEquals(usdToArs("1655.5"), createRepository(realApi).refreshUsdToArsRate())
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

    @Test
    fun `the first time, the startup and the catalog asking at once download the rate once`() = runTest {
        api.responseDelay = 1.seconds
        val repository = createRepository()

        val atStartup = async { repository.refreshUsdToArsRate() }
        val fromCatalog = async { repository.getUsdToArsRate() }

        assertEquals(usdToArs("1000.0"), atStartup.await())
        assertEquals(usdToArs("1000.0"), fromCatalog.await())
        assertEquals(1, api.requestCount)
    }

    @Test
    fun `with a saved rate, the catalog does not download it again while the startup does`() = runTest {
        saveRate("900")
        api.responseDelay = 1.seconds
        val repository = createRepository()

        val atStartup = async { repository.refreshUsdToArsRate() }
        runCurrent()
        // El catálogo no espera la descarga: usa la guardada.
        assertEquals(usdToArs("900"), repository.getUsdToArsRate())
        atStartup.await()
        runCurrent()

        assertEquals(1, api.requestCount)
        assertEquals("1000.0", savedRate())
    }
}
