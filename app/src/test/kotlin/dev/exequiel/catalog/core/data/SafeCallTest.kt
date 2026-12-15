package dev.exequiel.catalog.core.data

import dev.exequiel.catalog.core.data.network.safeCall
import dev.exequiel.catalog.core.domain.AppError
import dev.exequiel.catalog.core.domain.AppException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class SafeCallTest {

    private suspend fun errorOf(exception: Throwable): AppError {
        val outcome = runCatching { safeCall { throw exception } }
        return (outcome.exceptionOrNull() as AppException).error
    }

    private fun httpError(code: Int) = HttpException(Response.error<Unit>(code, "".toResponseBody()))

    @Test
    fun `the value passes through untouched`() = runTest {
        assertEquals(42, safeCall { 42 })
    }

    @Test
    fun `an IOException is a network error`() = runTest {
        assertEquals(AppError.Network, errorOf(IOException()))
    }

    @Test
    fun `http errors are mapped by status code`() = runTest {
        assertEquals(AppError.Unauthorized, errorOf(httpError(401)))
        assertEquals(AppError.Unauthorized, errorOf(httpError(403)))
        assertEquals(AppError.NotFound, errorOf(httpError(404)))
        assertEquals(AppError.Server(500), errorOf(httpError(500)))
    }

    @Test
    fun `an AppException keeps its error`() = runTest {
        assertEquals(AppError.NotFound, errorOf(AppException(AppError.NotFound)))
    }

    @Test
    fun `anything else is unknown`() = runTest {
        assertTrue(errorOf(IllegalStateException()) is AppError.Unknown)
    }
}
