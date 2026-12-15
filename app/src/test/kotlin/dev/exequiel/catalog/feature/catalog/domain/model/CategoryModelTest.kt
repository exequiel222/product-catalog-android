package dev.exequiel.catalog.feature.catalog.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryModelTest {

    @Test
    fun `the display name starts with a capital letter`() {
        assertEquals("Men's clothing", CategoryModel("men's clothing").displayName)
    }
}
