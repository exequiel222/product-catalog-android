package dev.exequiel.catalog.feature.exchangerate.data.local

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
class ExchangeRateDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: ExchangeRateDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = database.exchangeRateDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun withoutASavedRateThereIsNothing() = runBlocking {
        assertNull(dao.get(from = "USD", to = "ARS"))
    }

    @Test
    fun aNewRateReplacesThePreviousOneAndKeepsEveryDecimal() = runBlocking {
        dao.upsert(ExchangeRateEntity(fromCurrency = "USD", toCurrency = "ARS", rate = "1655.5"))
        dao.upsert(ExchangeRateEntity(fromCurrency = "USD", toCurrency = "ARS", rate = "1700.123456789"))

        assertEquals("1700.123456789", dao.get(from = "USD", to = "ARS")?.rate)
    }
}
