package com.era.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.era.app.repository.PreferenciasRepository
import com.era.app.repository.SesionRepository
import com.era.app.ui.navigation.EraNavHost
import com.era.app.ui.theme.ERATheme
import com.era.app.utils.AudioService
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferenciasRepository: PreferenciasRepository

    @Inject
    lateinit var sesionRepository: SesionRepository

    @Inject
    lateinit var audioService: AudioService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val modoOscuro by preferenciasRepository.modoOscuro.collectAsState(initial = false)
            val escalaTexto by preferenciasRepository.escalaTexto.collectAsState(initial = 1.0f)

            // Observar sesión para la música de fondo
            LaunchedEffect(Unit) {
                while (true) {
                    audioService.setSesionActiva(sesionRepository.tieneToken())
                    kotlinx.coroutines.delay(2000)
                }
            }

            ERATheme(darkTheme = modoOscuro, textScale = escalaTexto) {
                val navController = rememberNavController()
                val snackbarHostState = remember { SnackbarHostState() }
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                ) { innerPadding ->
                    EraNavHost(
                        navController = navController,
                        snackbarHostState = snackbarHostState,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        audioService.setAppEnPrimerPlano(true)
    }

    override fun onStop() {
        super.onStop()
        audioService.setAppEnPrimerPlano(false)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            audioService.liberar()
        }
    }
}
