package com.era.app.ui.ajustes

import com.era.app.repository.FakePreferenciasRepository
import com.era.app.repository.FakeProgresoRepository
import com.era.app.repository.Resultado
import com.era.app.utils.EraError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AjustesViewModelTest {

    private lateinit var viewModel: AjustesViewModel
    private lateinit var fakePreferencias: FakePreferenciasRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakePreferencias = FakePreferenciasRepository()
        viewModel = AjustesViewModel(fakePreferencias)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `estado inicial refleja valores por defecto`() = runTest {
        val uiState = viewModel.uiState.value
        assertFalse(uiState.modoOscuro)
        assertEquals(1.0f, uiState.escalaTexto)
        assertTrue(uiState.efectosSonido)
        assertTrue(uiState.musicaFondo)
    }

    @Test
    fun `onModoOscuroChanged actualiza el repositorio`() = runTest {
        viewModel.onModoOscuroChanged(true)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.modoOscuro)
    }

    @Test
    fun `onEscalaTextoChanged actualiza el repositorio y oculta el dialogo`() = runTest {
        viewModel.onMostrarDialogoEscala()
        assertTrue(viewModel.uiState.value.dialogoEscalaTextoVisible)

        viewModel.onEscalaTextoChanged(1.15f)
        advanceUntilIdle()

        assertEquals(1.15f, viewModel.uiState.value.escalaTexto)
        assertFalse(viewModel.uiState.value.dialogoEscalaTextoVisible)
    }
}
