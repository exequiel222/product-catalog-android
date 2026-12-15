package dev.exequiel.catalog.feature.catalog.domain.model

import dev.exequiel.catalog.feature.catalog.testing.ProductSamples
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductFilterModelTest {

    private val products = ProductSamples.all

    @Test
    fun `an empty filter lets everything through`() {
        assertEquals(products, ProductFilterModel().apply(products))
        assertFalse(ProductFilterModel().isActive)
    }

    @Test
    fun `the query matches the title ignoring case and surrounding spaces`() {
        val filter = ProductFilterModel(query = "  monitor ")

        assertEquals(listOf(ProductSamples.monitor), filter.apply(products))
        assertTrue(filter.isActive)
    }

    @Test
    fun `the category keeps only its products`() {
        val filter = ProductFilterModel(category = ProductSamples.electronics)

        assertEquals(listOf(ProductSamples.monitor, ProductSamples.hardDrive), filter.apply(products))
    }

    @Test
    fun `query and category are combined`() {
        val filter = ProductFilterModel(query = "drive", category = ProductSamples.electronics)

        assertEquals(listOf(ProductSamples.hardDrive), filter.apply(products))
    }

    @Test
    fun `categories are distinct and sorted by name`() {
        assertEquals(listOf(ProductSamples.electronics, ProductSamples.jewelery), products.categories())
    }
}
