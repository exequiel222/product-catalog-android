package dev.exequiel.catalog.feature.catalog.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.exequiel.catalog.database.AppDatabase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: ProductDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = database.productDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun product(id: Int, position: Int) = ProductEntity(
        id = id,
        position = position,
        title = "Product $id",
        description = "Description $id",
        priceCents = 10995,
        currency = "USD",
        category = "electronics",
        imageUrl = "https://example.com/$id.png",
    )

    @Test
    fun theListComesBackInTheOrderOfTheApi() = runBlocking {
        dao.replaceAll(listOf(product(id = 5, position = 0), product(id = 2, position = 1)))

        assertEquals(listOf(5, 2), dao.getAll().map { it.id })
    }

    @Test
    fun aNewListReplacesTheWholePreviousOne() = runBlocking {
        dao.replaceAll(listOf(product(id = 1, position = 0), product(id = 2, position = 1)))

        dao.replaceAll(listOf(product(id = 2, position = 0), product(id = 3, position = 1)))

        assertEquals(listOf(2, 3), dao.getAll().map { it.id })
    }
}
