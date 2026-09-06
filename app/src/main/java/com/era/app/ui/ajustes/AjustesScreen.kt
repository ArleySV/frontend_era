package com.era.app.ui.ajustes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.era.app.ui.components.EraIcons
import com.era.app.ui.components.SettingsCard
import com.era.app.ui.components.SettingsCardRow
import com.era.app.ui.components.SettingsHeader
import com.era.app.ui.components.SettingsSwitchRow
import com.era.app.ui.theme.ColorPrimary

@Composable
fun AjustesScreen(
    onVolver: () -> Unit,
    onSesionExpirada: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AjustesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.eventos.collect { evento ->
            when (evento) {
                AjustesEvento.SesionExpirada -> onSesionExpirada()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("pantalla_ajustes"),
    ) {
        SettingsHeader(
            titulo = "Ajustes",
            onVolver = onVolver,
            iconoVolver = Icons.AutoMirrored.Filled.ArrowBack,
            descripcionVolver = "Volver",
            modifier = Modifier.testTag("cabecera_ajustes"),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
        ) {
            SettingsCard(modifier = Modifier.testTag("tarjeta_ajustes")) {
                SettingsSwitchRow(
                    label = "Efectos de sonido",
                    checked = uiState.efectosSonido,
                    onCheckedChange = viewModel::onEfectosSonidoChanged,
                    icono = EraIcons.VolumeUp,
                    modifier = Modifier.testTag("fila_sonido"),
                )
                SettingsSwitchRow(
                    label = "Música de fondo",
                    checked = uiState.musicaFondo,
                    onCheckedChange = viewModel::onMusicaFondoChanged,
                    icono = EraIcons.MusicNote,
                    modifier = Modifier.testTag("fila_musica"),
                )
                SettingsSwitchRow(
                    label = "Modo oscuro",
                    checked = uiState.modoOscuro,
                    onCheckedChange = viewModel::onModoOscuroChanged,
                    icono = EraIcons.DarkMode,
                    modifier = Modifier.testTag("fila_modo_oscuro"),
                )
                SettingsCardRow(
                    label = "Tamaño de texto",
                    value = escalaALabel(uiState.escalaTexto),
                    icono = EraIcons.TextFields,
                    mostrarDivisor = false,
                    accion = {
                        IconButton(
                            onClick = viewModel::onMostrarDialogoEscala,
                            modifier = Modifier.testTag("boton_cambiar_escala"),
                        ) {
                            Icon(
                                imageVector = EraIcons.ChevronRight,
                                contentDescription = "Cambiar tamaño de texto",
                                tint = ColorPrimary,
                            )
                        }
                    },
                    modifier = Modifier.testTag("fila_escala_texto"),
                )
            }
        }
    }

    if (uiState.dialogoEscalaTextoVisible) {
        DialogoSeleccionEscala(
            escalaActual = uiState.escalaTexto,
            onEscalaSelected = viewModel::onEscalaTextoChanged,
            onDismiss = viewModel::onOcultarDialogoEscala,
        )
    }
}

private fun escalaALabel(escala: Float): String = when (escala) {
    0.85f -> "Pequeño"
    1.15f -> "Grande"
    else -> "Mediano"
}

@Composable
private fun DialogoSeleccionEscala(
    escalaActual: Float,
    onEscalaSelected: (Float) -> Unit,
    onDismiss: () -> Unit,
) {
    val opciones = listOf(
        Triple("Pequeño", 0.85f, "p"),
        Triple("Mediano", 1.0f, "m"),
        Triple("Grande", 1.15f, "g"),
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Tamaño de texto") },
        text = {
            Column(Modifier.selectableGroup()) {
                opciones.forEach { (label, escala, tag) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .selectable(
                                selected = (escala == escalaActual),
                                onClick = { onEscalaSelected(escala) },
                                role = Role.RadioButton,
                            )
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = (escala == escalaActual),
                            onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = ColorPrimary),
                            modifier = Modifier.testTag("radio_$tag"),
                        )
                        Text(
                            text = label,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(start = 16.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = ColorPrimary)
            }
        },
    )
}
