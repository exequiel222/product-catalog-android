package dev.exequiel.catalog.core.data

import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.AppException
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FetchWithLastKnownTest {

    private var saved: String? = null

    private suspend fun fetch(fetch: suspend () -> String): String =
        fetchWithLastKnown(fetch = fetch, save = { saved = it }, loadLastKnown = { saved })

    private suspend fun errorOf(block: suspend () -> Unit): AppError =
        (runCatching { block() }.exceptionOrNull() as AppException).error

    @Test
    fun `with connection it returns the new value and saves it`() = runTest {
        saved = "old"

        assertEquals("new", fetch { "new" })
        assertEquals("new", saved)
    }

    @Test
    fun `without connection it returns the last saved value`() = runTest {
        saved = "old"

        assertEquals("old", fetch { throw IOException("sin conexión") })
    }

    @Test
    fun `with the server down it returns the last saved value`() = runTest {
        saved = "old"

        assertEquals("old", fetch { throw AppException(AppError.Server(503)) })
    }

    @Test
    fun `without connection and nothing saved the error goes on`() = runTest {
        assertEquals(AppError.Network, errorOf { fetch { throw IOException("sin conexión") } })
        assertNull(saved)
    }

    @Test
    fun `an answer that it does not exist is not hidden behind an old value`() = runTest {
        saved = "old"

        assertEquals(AppError.NotFound, errorOf { fetch { throw AppException(AppError.NotFound) } })
    }
}
