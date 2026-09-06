package com.era.app.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakePreferenciasRepository : PreferenciasRepository {

    private val _modoOscuro = MutableStateFlow(false)
    override val modoOscuro: Flow<Boolean> = _modoOscuro.asStateFlow()

    private val _escalaTexto = MutableStateFlow(1.0f)
    override val escalaTexto: Flow<Float> = _escalaTexto.asStateFlow()

    private val _efectosSonido = MutableStateFlow(true)
    override val efectosSonido: Flow<Boolean> = _efectosSonido.asStateFlow()

    private val _musicaFondo = MutableStateFlow(true)
    override val musicaFondo: Flow<Boolean> = _musicaFondo.asStateFlow()

    override suspend fun guardarModoOscuro(habilitado: Boolean) {
        _modoOscuro.value = habilitado
    }

    override suspend fun guardarEscalaTexto(escala: Float) {
        _escalaTexto.value = escala
    }

    override suspend fun guardarEfectosSonido(habilitado: Boolean) {
        _efectosSonido.value = habilitado
    }

    override suspend fun guardarMusicaFondo(habilitado: Boolean) {
        _musicaFondo.value = habilitado
    }
}
