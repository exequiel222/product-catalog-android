package dev.exequiel.catalog.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DataResultTest {

    @Test
    fun `getOrThrow returns the data of a Success`() {
        assertEquals(42, DataResult.Success(42).getOrThrow())
    }

    @Test
    fun `getOrThrow throws the error of a Failure as AppException`() {
        val exception = assertThrows(AppException::class.java) {
            DataResult.Failure(AppError.Network).getOrThrow()
        }

        assertEquals(AppError.Network, exception.error)
    }
}
