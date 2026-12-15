package dev.exequiel.catalog.core.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel con flujo unidireccional: la UI manda intenciones ([I]), lee un estado
 * ([S]) y recibe efectos de una sola vez ([E]), como navegar o mostrar un mensaje.
 *
 * El estado sólo se modifica desde adentro, con [setState], y cada cambio es atómico.
 */
abstract class BaseMviViewModel<S : Any, I : Any, E : Any>(initialState: S) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    // Un Channel entrega cada efecto una sola vez, y los guarda mientras la UI
    // no está escuchando (por ejemplo, durante una rotación).
    private val _effects = Channel<E>(Channel.BUFFERED)
    val effects: Flow<E> = _effects.receiveAsFlow()

    /** Única puerta de entrada desde la UI. */
    abstract fun onIntent(intent: I)

    protected val currentState: S get() = _state.value

    /** Aplica una transición del reducer. Dos corrutinas que actualizan a la vez no se pisan. */
    protected fun setState(transition: S.() -> S) = _state.update(transition)

    protected fun sendEffect(effect: E) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
