package dev.exequiel.catalog.core.presentation

import app.cash.turbine.test
import dev.exequiel.catalog.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BaseMviViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    /** Devuelve cada intención como efecto. */
    private class EchoViewModel : BaseMviViewModel<Unit, String, String>(initialState = Unit) {
        override fun onIntent(intent: String) = sendEffect(intent)
    }

    @Test
    fun `an effect sent while nobody listens arrives later, and only once`() = runTest {
        val viewModel = EchoViewModel()

        // Por ejemplo, durante una rotación: la pantalla todavía no escucha.
        viewModel.onIntent("abrir el carrito")
        advanceUntilIdle()

        viewModel.effects.test {
            assertEquals("abrir el carrito", awaitItem())
        }
        // La pantalla nueva no lo recibe otra vez: no navega dos veces.
        viewModel.effects.test {
            expectNoEvents()
        }
    }
}
