package dev.exequiel.catalog.feature.productdetail.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.exequiel.catalog.database.AppDatabase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductDetailDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: ProductDetailDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = database.productDetailDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun productDetail(priceCents: Long) = ProductDetailEntity(
        id = 1,
        title = "Backpack",
        description = "Fits a 15 inch laptop",
        priceCents = priceCents,
        currency = "USD",
        category = "men's clothing",
        imageUrl = "https://example.com/1.png",
    )

    @Test
    fun aProductNeverSavedHasNoDetail() = runBlocking {
        assertNull(dao.get(productId = 1))
    }

    @Test
    fun aNewDetailReplacesThePreviousOneOfTheSameProduct() = runBlocking {
        dao.upsert(productDetail(priceCents = 10995))
        dao.upsert(productDetail(priceCents = 9995))

        assertEquals(9995L, dao.get(productId = 1)?.priceCents)
    }
}
