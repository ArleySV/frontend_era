package com.era.app.repository

import com.era.app.data.model.NivelConProgreso
import com.era.app.utils.EraError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeProgresoRepository : ProgresoRepository {

    private val _niveles = MutableStateFlow<List<NivelConProgreso>>(emptyList())
    var resultadoSync: Resultado<Unit> = Resultado.Exito(Unit)

    override fun obtenerNivelesConProgreso(): Flow<List<NivelConProgreso>> = _niveles.asStateFlow()

    override suspend fun registrarResultado(orden: Int, exito: Boolean): Resultado<Unit> {
        return Resultado.Exito(Unit)
    }

    override suspend fun sincronizarConServidor(): Resultado<Unit> = resultadoSync

    override suspend fun reiniciarProgreso(contrasena: String): Resultado<Unit> {
        return Resultado.Exito(Unit)
    }

    fun emitirNiveles(niveles: List<NivelConProgreso>) {
        _niveles.value = niveles
    }
}
