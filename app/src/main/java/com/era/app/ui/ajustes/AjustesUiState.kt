package com.era.app.ui.ajustes

data class AjustesUiState(
    val modoOscuro: Boolean = false,
    val escalaTexto: Float = 1.0f,
    val efectosSonido: Boolean = true,
    val musicaFondo: Boolean = true,
    val dialogoEscalaTextoVisible: Boolean = false,
)

sealed interface AjustesEvento {
    data object SesionExpirada : AjustesEvento
}
