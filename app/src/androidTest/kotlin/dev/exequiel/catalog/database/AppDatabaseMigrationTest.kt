package dev.exequiel.catalog.database

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Quien actualiza la app no pierde lo guardado: cada migración se prueba contra su esquema exportado. */
@RunWith(AndroidJUnit4::class)
class AppDatabaseMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    @Test
    fun from1To2TheCartIsKeptAndTheRatesTableIsAdded() {
        helper.createDatabase(DB_NAME, 1).use { db ->
            db.execSQL("INSERT INTO cart_items (product_id, quantity) VALUES (7, 3)")
        }

        val db = helper.runMigrationsAndValidate(DB_NAME, 2, true)

        db.query("SELECT quantity FROM cart_items WHERE product_id = 7").use { cursor ->
            cursor.moveToFirst()
            assertEquals(3, cursor.getInt(0))
        }
        db.query("SELECT COUNT(*) FROM exchange_rates").use { cursor ->
            cursor.moveToFirst()
            assertEquals(0, cursor.getInt(0))
        }
    }

    @Test
    fun from2To3TheCartAndTheRateAreKeptAndTheProductTablesAreAdded() {
        helper.createDatabase(DB_NAME, 2).use { db ->
            db.execSQL("INSERT INTO cart_items (product_id, quantity) VALUES (7, 3)")
            db.execSQL("INSERT INTO exchange_rates (from_currency, to_currency, rate) VALUES ('USD', 'ARS', '1655.5')")
        }

        val db = helper.runMigrationsAndValidate(DB_NAME, 3, true)

        db.query("SELECT quantity FROM cart_items WHERE product_id = 7").use { cursor ->
            cursor.moveToFirst()
            assertEquals(3, cursor.getInt(0))
        }
        db.query("SELECT rate FROM exchange_rates WHERE from_currency = 'USD'").use { cursor ->
            cursor.moveToFirst()
            assertEquals("1655.5", cursor.getString(0))
        }
        db.query("SELECT COUNT(*) FROM products").use { cursor ->
            cursor.moveToFirst()
            assertEquals(0, cursor.getInt(0))
        }
        db.query("SELECT COUNT(*) FROM product_details").use { cursor ->
            cursor.moveToFirst()
            assertEquals(0, cursor.getInt(0))
        }
    }

    private companion object {
        const val DB_NAME = "migration-test.db"
    }
}
