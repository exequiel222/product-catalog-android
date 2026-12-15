package dev.exequiel.catalog.core.domain

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BaseUseCaseTest {

    private class FakeUseCase(private val block: () -> Int) : BaseUseCase<Unit, Int>() {
        override suspend fun execute(params: Unit): Int = block()
    }

    @Test
    fun `a value becomes Success`() = runTest {
        val useCase = FakeUseCase { 42 }

        assertEquals(DataResult.Success(42), useCase())
    }

    @Test
    fun `an AppException becomes Failure with its error`() = runTest {
        val useCase = FakeUseCase { throw AppException(AppError.Network) }

        val result = useCase()

        assertEquals(DataResult.Failure(AppError.Network), result)
    }

    @Test
    fun `an unexpected exception becomes Unknown`() = runTest {
        val useCase = FakeUseCase { error("boom") }

        val result = useCase()

        assertTrue(result is DataResult.Failure && result.error is AppError.Unknown)
    }

    @Test
    fun `cancellation is rethrown instead of being turned into a Failure`() = runTest {
        val useCase = FakeUseCase { throw CancellationException("cancelled") }

        val outcome = runCatching { useCase() }

        assertTrue(outcome.exceptionOrNull() is CancellationException)
    }
}
