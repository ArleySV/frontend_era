package com.era.app.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.era.app.R
import com.era.app.repository.PreferenciasRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferenciasRepository: PreferenciasRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var bgmPlayer: MediaPlayer? = null
    private var soundPool: SoundPool? = null

    private var sfxCorrectaId: Int = 0
    private var sfxIncorrectaId: Int = 0

    private var musicaHabilitada = true
    private var efectosHabilitados = true
    private var sesionActiva = false
    private var appEnPrimerPlano = false

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .setAudioAttributes(audioAttributes)
            .build()

        sfxCorrectaId = soundPool?.load(context, R.raw.sfx_correcta, 1) ?: 0
        sfxIncorrectaId = soundPool?.load(context, R.raw.sfx_incorrecta, 1) ?: 0

        observarPreferencias()
    }

    private fun observarPreferencias() {
        combine(
            preferenciasRepository.musicaFondo,
            preferenciasRepository.efectosSonido,
        ) { musica, efectos ->
            musicaHabilitada = musica
            efectosHabilitados = efectos
            actualizarEstadoBgm()
        }.launchIn(scope)
    }

    fun setSesionActiva(activa: Boolean) {
        sesionActiva = activa
        actualizarEstadoBgm()
    }

    fun setAppEnPrimerPlano(enPrimerPlano: Boolean) {
        appEnPrimerPlano = enPrimerPlano
        actualizarEstadoBgm()
    }

    private fun actualizarEstadoBgm() {
        if (sesionActiva && musicaHabilitada && appEnPrimerPlano) {
            iniciarBgm()
        } else {
            pausarBgm()
        }
    }

    private fun iniciarBgm() {
        try {
            if (bgmPlayer == null) {
                bgmPlayer = MediaPlayer.create(context, R.raw.bgm_era_principal).apply {
                    isLooping = true
                    setVolume(0.4f, 0.4f)
                }
            }
            if (bgmPlayer?.isPlaying == false) {
                bgmPlayer?.start()
            }
        } catch (e: Exception) {
            // Manejar error de inicialización silenciosamente
        }
    }

    private fun pausarBgm() {
        if (bgmPlayer?.isPlaying == true) {
            bgmPlayer?.pause()
        }
    }

    fun reproducirSfxCorrecta() {
        if (efectosHabilitados) {
            soundPool?.play(sfxCorrectaId, 1f, 1f, 1, 0, 1f)
        }
    }

    fun reproducirSfxIncorrecta() {
        if (efectosHabilitados) {
            soundPool?.play(sfxIncorrectaId, 1f, 1f, 1, 0, 1f)
        }
    }

    fun liberar() {
        bgmPlayer?.stop()
        bgmPlayer?.release()
        bgmPlayer = null
        soundPool?.release()
        soundPool = null
    }
}
