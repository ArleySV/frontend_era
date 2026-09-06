package com.era.app.ui.ajustes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.era.app.repository.PreferenciasRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AjustesViewModel @Inject constructor(
    private val preferenciasRepository: PreferenciasRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AjustesUiState())
    val uiState: StateFlow<AjustesUiState> = _uiState.asStateFlow()

    private val _eventos = Channel<AjustesEvento>(Channel.BUFFERED)
    val eventos: Flow<AjustesEvento> = _eventos.receiveAsFlow()

    init {
        observarPreferencias()
    }

    private fun observarPreferencias() {
        combine(
            preferenciasRepository.modoOscuro,
            preferenciasRepository.escalaTexto,
            preferenciasRepository.efectosSonido,
            preferenciasRepository.musicaFondo,
        ) { modo, escala, efectos, musica ->
            _uiState.update {
                it.copy(
                    modoOscuro = modo,
                    escalaTexto = escala,
                    efectosSonido = efectos,
                    musicaFondo = musica
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onModoOscuroChanged(habilitado: Boolean) {
        viewModelScope.launch {
            preferenciasRepository.guardarModoOscuro(habilitado)
        }
    }

    fun onEscalaTextoChanged(escala: Float) {
        viewModelScope.launch {
            preferenciasRepository.guardarEscalaTexto(escala)
            _uiState.update { it.copy(dialogoEscalaTextoVisible = false) }
        }
    }

    fun onEfectosSonidoChanged(habilitado: Boolean) {
        viewModelScope.launch {
            preferenciasRepository.guardarEfectosSonido(habilitado)
        }
    }

    fun onMusicaFondoChanged(habilitado: Boolean) {
        viewModelScope.launch {
            preferenciasRepository.guardarMusicaFondo(habilitado)
        }
    }

    fun onMostrarDialogoEscala() {
        _uiState.update { it.copy(dialogoEscalaTextoVisible = true) }
    }

    fun onOcultarDialogoEscala() {
        _uiState.update { it.copy(dialogoEscalaTextoVisible = false) }
    }
}
