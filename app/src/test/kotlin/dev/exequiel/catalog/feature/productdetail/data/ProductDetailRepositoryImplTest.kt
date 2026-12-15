package dev.exequiel.catalog.feature.productdetail.data

import dev.exequiel.catalog.core.data.network.createRetrofit
import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.AppException
import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.catalog.domain.model.CategoryModel
import dev.exequiel.catalog.feature.productdetail.data.remote.ProductDetailApi
import dev.exequiel.catalog.feature.productdetail.domain.model.ProductDetailModel
import dev.exequiel.catalog.feature.productdetail.testing.FakeProductDetailDao
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ProductDetailRepositoryImplTest {

    private val server = MockWebServer()
    private val dao = FakeProductDetailDao()
    private lateinit var repository: ProductDetailRepositoryImpl

    @Before
    fun setUp() {
        server.start()
        val api = createRetrofit(baseUrl = server.url("/").toString()).create(ProductDetailApi::class.java)
        repository = ProductDetailRepositoryImpl(api, dao)
    }

    @After
    fun tearDown() {
        server.close()
    }

    private suspend fun errorOf(block: suspend () -> Unit): AppError =
        (runCatching { block() }.exceptionOrNull() as AppException).error

    @Test
    fun `maps the api product to the domain, ignoring unknown fields`() = runTest {
        server.enqueue(MockResponse.Builder().body(PRODUCT_JSON).build())

        val product = repository.getProductDetail(1)

        assertEquals(
            ProductDetailModel(
                id = 1,
                title = "Backpack",
                description = "Fits a 15 inch laptop",
                price = MoneyModel(10995, CurrencyModel.USD),
                category = CategoryModel("men's clothing"),
                imageUrl = "https://example.com/1.png",
            ),
            product,
        )
        assertEquals("/products/1", server.takeRequest().url.encodedPath)
    }

    @Test
    fun `without connection it shows the last downloaded detail of that product`() = runTest {
        server.enqueue(MockResponse.Builder().body(PRODUCT_JSON).build())
        val downloaded = repository.getProductDetail(1)

        server.close()

        assertEquals(downloaded, repository.getProductDetail(1))
    }

    @Test
    fun `without connection, a product never opened before fails as no connection`() = runTest {
        server.enqueue(MockResponse.Builder().body(PRODUCT_JSON).build())
        repository.getProductDetail(1)

        server.close()

        assertEquals(AppError.Network, errorOf { repository.getProductDetail(2) })
    }

    @Test
    fun `a missing product becomes AppError NotFound`() = runTest {
        server.enqueue(MockResponse.Builder().code(404).build())

        assertEquals(AppError.NotFound, errorOf { repository.getProductDetail(99) })
    }

    @Test
    fun `no connection becomes AppError Network`() = runTest {
        server.close()

        assertEquals(AppError.Network, errorOf { repository.getProductDetail(1) })
    }

    private companion object {
        val PRODUCT_JSON = """
            {
              "id": 1,
              "title": "Backpack",
              "price": 109.95,
              "description": "Fits a 15 inch laptop",
              "category": "men's clothing",
              "image": "https://example.com/1.png",
              "rating": { "rate": 3.9, "count": 120 }
            }
        """.trimIndent()
    }
}
