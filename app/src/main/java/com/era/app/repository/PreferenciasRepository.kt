package com.era.app.repository

import kotlinx.coroutines.flow.Flow

interface PreferenciasRepository {
    val modoOscuro: Flow<Boolean>
    val escalaTexto: Flow<Float>
    val efectosSonido: Flow<Boolean>
    val musicaFondo: Flow<Boolean>

    suspend fun guardarModoOscuro(habilitado: Boolean)
    suspend fun guardarEscalaTexto(escala: Float)
    suspend fun guardarEfectosSonido(habilitado: Boolean)
    suspend fun guardarMusicaFondo(habilitado: Boolean)
}
