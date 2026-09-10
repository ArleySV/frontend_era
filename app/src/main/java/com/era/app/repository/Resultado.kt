package com.era.app.repository

import com.era.app.utils.EraError

/**
 * Resultado sellado de las operaciones de repositorio: éxito con datos o fallo
 * con un [EraError] de dominio. Ninguna capa de UI ve excepciones de red crudas.
 */
sealed interface Resultado<out T> {
    data class Exito<T>(val data: T) : Resultado<T>

    /** `Nothing` permite reutilizar el mismo [Fallo] para cualquier `T`. */
    data class Fallo(val error: EraError) : Resultado<Nothing>
}
