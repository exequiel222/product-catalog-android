package dev.exequiel.catalog.feature.catalog.domain.model

import dev.exequiel.catalog.core.domain.model.CurrencyModel
import dev.exequiel.catalog.core.domain.model.MoneyModel
import dev.exequiel.catalog.feature.catalog.testing.ProductSamples
import org.junit.Assert.assertEquals
import org.junit.Test

class ProductSortModelTest {

    // Precios: ring 10,99 < hardDrive 64,00 < monitor 999,00.
    // Nombres: «Samsung Monitor» < «Silver Ring» < «WD External Hard Drive».
    private val monitor = ProductSamples.monitor
    private val ring = ProductSamples.ring
    private val hardDrive = ProductSamples.hardDrive
    private val products = listOf(monitor, ring, hardDrive)

    @Test
    fun `the default order is the one from the api`() {
        assertEquals(products, ProductSortModel.DEFAULT.apply(products))
    }

    @Test
    fun `by price, from the lowest and from the highest`() {
        assertEquals(listOf(ring, hardDrive, monitor), ProductSortModel.PRICE_LOW_TO_HIGH.apply(products))
        assertEquals(listOf(monitor, hardDrive, ring), ProductSortModel.PRICE_HIGH_TO_LOW.apply(products))
    }

    @Test
    fun `by name, ignoring upper and lower case`() {
        val lowercaseRing = ring.copy(title = "silver ring")
        val products = listOf(hardDrive, lowercaseRing, monitor)

        assertEquals(listOf(monitor, lowercaseRing, hardDrive), ProductSortModel.NAME_A_TO_Z.apply(products))
        assertEquals(listOf(hardDrive, lowercaseRing, monitor), ProductSortModel.NAME_Z_TO_A.apply(products))
    }

    @Test
    fun `products with the same price keep the order they came in`() {
        val samePrice = MoneyModel(5000, CurrencyModel.USD)
        val first = ring.copy(id = 10, price = samePrice)
        val second = monitor.copy(id = 11, price = samePrice)

        assertEquals(listOf(first, second), ProductSortModel.PRICE_LOW_TO_HIGH.apply(listOf(first, second)))
    }
}
