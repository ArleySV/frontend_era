package com.era.app.repository

import kotlinx.coroutines.flow.Flow

/**
 * Contrato de preferencias de Ajustes (Fase 10 S5, D-70a): modo oscuro, escala
 * de texto, efectos de sonido y música de fondo. Lectura reactiva vía [Flow];
 * escritura suspendida. Implementación: [DataStorePreferenciasRepository].
 */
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
