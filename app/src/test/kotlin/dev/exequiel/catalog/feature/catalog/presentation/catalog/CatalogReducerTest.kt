package dev.exequiel.catalog.feature.catalog.presentation.catalog

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.presentation.ContentState
import dev.exequiel.catalog.feature.catalog.domain.model.ProductFilterModel
import dev.exequiel.catalog.feature.catalog.testing.ProductSamples
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogReducerTest {

    private val loaded = CatalogState().productsLoaded(ProductSamples.all)

    @Test
    fun `loaded products become Content`() {
        assertEquals(ContentState.Content(ProductSamples.all), loaded.products)
    }

    @Test
    fun `an empty list becomes Empty`() {
        assertEquals(ContentState.Empty, CatalogState().productsLoaded(emptyList()).products)
    }

    @Test
    fun `a failure keeps its error`() {
        assertEquals(ContentState.Error(AppError.Network), loaded.loadFailed(AppError.Network).products)
    }

    @Test
    fun `query and category change the filter without touching each other`() {
        val state = loaded.categorySelected(ProductSamples.electronics).queryChanged("drive")

        assertEquals(ProductFilterModel(query = "drive", category = ProductSamples.electronics), state.filter)
        assertEquals(listOf(ProductSamples.hardDrive), state.visibleProducts)
    }

    @Test
    fun `clearing the filters shows everything again`() {
        val state = loaded.queryChanged("drive").filtersCleared()

        assertEquals(ProductFilterModel(), state.filter)
        assertEquals(ProductSamples.all, state.visibleProducts)
    }

    @Test
    fun `categories come from the loaded products`() {
        assertEquals(listOf(ProductSamples.electronics, ProductSamples.jewelery), loaded.categories)
        assertTrue(CatalogState().categories.isEmpty())
    }

    @Test
    fun `no results only when there are products and none matches`() {
        assertTrue(loaded.queryChanged("nothing like this").hasNoResults)
        assertFalse(loaded.hasNoResults)
        assertFalse(CatalogState().productsLoaded(emptyList()).hasNoResults)
    }

    @Test
    fun `loading again keeps the search and the category`() {
        val filtered = loaded.queryChanged("ring").categorySelected(ProductSamples.ring.category)

        assertEquals(filtered.filter, filtered.loadStarted().filter)
    }
}
