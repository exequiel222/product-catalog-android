package dev.exequiel.catalog.feature.catalog.data

import dev.exequiel.catalog.core.data.network.createRetrofit
import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.catalog.data.remote.ProductApi
import dev.exequiel.catalog.feature.catalog.domain.model.CategoryModel
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ProductRepositoryImplTest {

    private val server = MockWebServer()
    private lateinit var repository: ProductRepositoryImpl

    @Before
    fun setUp() {
        server.start()
        val api = createRetrofit(baseUrl = server.url("/").toString()).create(ProductApi::class.java)
        repository = ProductRepositoryImpl(api)
    }

    @After
    fun tearDown() {
        server.close()
    }

    private suspend fun errorOf(block: suspend () -> Unit): AppError =
        (runCatching { block() }.exceptionOrNull() as AppException).error

    @Test
    fun `maps the api products to the domain, ignoring unknown fields`() = runTest {
        server.enqueue(MockResponse.Builder().body(PRODUCTS_JSON).build())

        val products = repository.getProducts()

        assertEquals(
            listOf(
                ProductModel(
                    id = 1,
                    title = "Backpack",
                    description = "Fits a 15 inch laptop",
                    price = MoneyModel(10995, CurrencyModel.USD),
                    category = CategoryModel("men's clothing"),
                    imageUrl = "https://example.com/1.png",
                ),
            ),
            products,
        )
    }

    @Test
    fun `the list is requested once and a failure is not kept`() = runTest {
        server.enqueue(MockResponse.Builder().code(503).build())
        server.enqueue(MockResponse.Builder().body(PRODUCTS_JSON).build())

        assertEquals(AppError.Server(503), errorOf { repository.getProducts() })
        val first = repository.getProducts()
        val second = repository.getProducts()

        assertEquals(first, second)
        assertEquals(2, server.requestCount)
    }

    @Test
    fun `a server error becomes AppError Server`() = runTest {
        server.enqueue(MockResponse.Builder().code(500).build())

        assertEquals(AppError.Server(500), errorOf { repository.getProducts() })
    }

    @Test
    fun `no connection becomes AppError Network`() = runTest {
        server.close()

        assertEquals(AppError.Network, errorOf { repository.getProducts() })
    }

    private companion object {
        val PRODUCTS_JSON = """
            [
              {
                "id": 1,
                "title": "Backpack",
                "price": 109.95,
                "description": "Fits a 15 inch laptop",
                "category": "men's clothing",
                "image": "https://example.com/1.png",
                "rating": { "rate": 3.9, "count": 120 }
              }
            ]
        """.trimIndent()
    }

    @Test
    fun `the catalog and the cart asking at once make a single request`() = runTest {
        server.enqueue(MockResponse.Builder().body(PRODUCTS_JSON).build())
        server.enqueue(MockResponse.Builder().body(PRODUCTS_JSON).build())

        val fromCatalog = async { repository.getProducts() }
        val fromCart = async { repository.getProducts() }

        assertEquals(fromCatalog.await(), fromCart.await())
        assertEquals(1, server.requestCount)
    }
}
