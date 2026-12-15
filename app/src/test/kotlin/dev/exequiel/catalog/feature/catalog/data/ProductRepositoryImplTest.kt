package dev.exequiel.catalog.feature.catalog.data

import dev.exequiel.catalog.core.data.network.createRetrofit
import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.catalog.data.remote.ProductApi
import dev.exequiel.catalog.feature.catalog.domain.model.CategoryModel
import dev.exequiel.catalog.feature.catalog.domain.model.ProductModel
import dev.exequiel.catalog.feature.catalog.testing.FakeProductDao
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ProductRepositoryImplTest {

    private val server = MockWebServer()
    private val dao = FakeProductDao()
    private lateinit var repository: ProductRepositoryImpl

    @Before
    fun setUp() {
        server.start()
        val api = createRetrofit(baseUrl = server.url("/").toString()).create(ProductApi::class.java)
        repository = ProductRepositoryImpl(api, dao)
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
    fun `every call downloads the list again`() = runTest {
        server.enqueue(MockResponse.Builder().body(PRODUCTS_JSON).build())
        server.enqueue(MockResponse.Builder().body(OTHER_PRODUCTS_JSON).build())

        val first = repository.getProducts()
        val second = repository.getProducts()

        assertEquals(2, server.requestCount)
        assertEquals(MoneyModel(9995, CurrencyModel.USD), second.single().price)
        assertEquals(MoneyModel(10995, CurrencyModel.USD), first.single().price)
    }

    @Test
    fun `the downloaded list is saved in the order of the api`() = runTest {
        server.enqueue(MockResponse.Builder().body(TWO_PRODUCTS_JSON).build())

        repository.getProducts()

        assertEquals(listOf(2, 1), dao.getAll().map { it.id })
    }

    @Test
    fun `without connection it shows the last downloaded list, in the same order`() = runTest {
        server.enqueue(MockResponse.Builder().body(TWO_PRODUCTS_JSON).build())
        val downloaded = repository.getProducts()

        server.close()

        assertEquals(downloaded, repository.getProducts())
    }

    @Test
    fun `a new list replaces the saved one, so a product the api dropped disappears`() = runTest {
        server.enqueue(MockResponse.Builder().body(TWO_PRODUCTS_JSON).build())
        server.enqueue(MockResponse.Builder().body(PRODUCTS_JSON).build())
        repository.getProducts()

        repository.getProducts()

        assertEquals(listOf(1), dao.getAll().map { it.id })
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

        val OTHER_PRODUCTS_JSON = PRODUCTS_JSON.replace("109.95", "99.95")

        val TWO_PRODUCTS_JSON = """
            [
              {
                "id": 2,
                "title": "Ring",
                "price": 10.99,
                "description": "Silver",
                "category": "jewelery",
                "image": "https://example.com/2.png"
              },
              {
                "id": 1,
                "title": "Backpack",
                "price": 109.95,
                "description": "Fits a 15 inch laptop",
                "category": "men's clothing",
                "image": "https://example.com/1.png"
              }
            ]
        """.trimIndent()
    }
}
