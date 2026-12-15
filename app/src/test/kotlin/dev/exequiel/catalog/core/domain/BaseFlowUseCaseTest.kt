package dev.exequiel.catalog.core.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BaseFlowUseCaseTest {

    private class FakeFlowUseCase(private val source: Flow<Int>) : BaseFlowUseCase<Unit, Int>() {
        override fun execute(params: Unit): Flow<Int> = source
    }

    @Test
    fun `each value is emitted as Success`() = runTest {
        val results = FakeFlowUseCase(flowOf(1, 2))().toList()

        assertEquals(listOf(DataResult.Success(1), DataResult.Success(2)), results)
    }

    @Test
    fun `an AppException ends the flow with a Failure`() = runTest {
        val source = flow {
            emit(1)
            throw AppException(AppError.Network)
        }

        val results = FakeFlowUseCase(source)().toList()

        assertEquals(listOf(DataResult.Success(1), DataResult.Failure(AppError.Network)), results)
    }

    @Test
    fun `an unexpected exception ends the flow with Unknown`() = runTest {
        val results = FakeFlowUseCase(flow { error("boom") })().toList()

        val failure = results.single()
        assertTrue(failure is DataResult.Failure && failure.error is AppError.Unknown)
    }

    @Test
    fun `an exception while building the flow is emitted as a Failure`() = runTest {
        val useCase = object : BaseFlowUseCase<Unit, Int>() {
            override fun execute(params: Unit): Flow<Int> = throw AppException(AppError.NotFound)
        }

        val results = useCase().toList()

        assertEquals(listOf(DataResult.Failure(AppError.NotFound)), results)
    }
}
