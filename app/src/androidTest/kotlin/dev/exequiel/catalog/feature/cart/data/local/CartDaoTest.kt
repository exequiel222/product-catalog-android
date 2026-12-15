package dev.exequiel.catalog.feature.cart.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.exequiel.catalog.database.AppDatabase
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CartDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: CartDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = database.cartDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private suspend fun quantities() = dao.observeAll().first().associate { it.productId to it.quantity }

    @Test
    fun addingAndRemovingUpdateTheQuantity() = runBlocking {
        dao.updateQuantity(productId = 1, delta = 1)
        dao.updateQuantity(productId = 1, delta = 1)
        dao.updateQuantity(productId = 2, delta = 1)
        dao.updateQuantity(productId = 1, delta = -1)

        assertEquals(mapOf(1 to 1, 2 to 1), quantities())
    }

    @Test
    fun removingTheLastUnitDeletesTheRow() = runBlocking {
        dao.updateQuantity(productId = 1, delta = 1)
        dao.updateQuantity(productId = 1, delta = -1)
        // Restar algo que no está no deja una fila en negativo.
        dao.updateQuantity(productId = 2, delta = -1)

        assertEquals(emptyMap<Int, Int>(), quantities())
    }

    @Test
    fun concurrentAddsAreNotLost() = runBlocking {
        (1..20).map { async { dao.updateQuantity(productId = 1, delta = 1) } }.awaitAll()

        assertEquals(mapOf(1 to 20), quantities())
    }

    @Test
    fun deleteRemovesOneProductAndDeleteAllEmptiesTheCart() = runBlocking {
        dao.updateQuantity(productId = 1, delta = 3)
        dao.updateQuantity(productId = 2, delta = 1)

        dao.delete(productId = 1)
        assertEquals(mapOf(2 to 1), quantities())

        dao.deleteAll()
        assertEquals(emptyMap<Int, Int>(), quantities())
    }
}
