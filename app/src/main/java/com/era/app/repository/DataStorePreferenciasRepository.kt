package com.era.app.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStorePreferenciasRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : PreferenciasRepository {

    private object PreferencesKeys {
        val MODO_OSCURO = booleanPreferencesKey("modo_oscuro")
        val ESCALA_TEXTO = floatPreferencesKey("escala_texto")
        val EFECTOS_SONIDO = booleanPreferencesKey("efectos_sonido")
        val MUSICA_FONDO = booleanPreferencesKey("musica_fondo")
    }

    override val modoOscuro: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[PreferencesKeys.MODO_OSCURO] ?: false
        }

    override val escalaTexto: Flow<Float> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[PreferencesKeys.ESCALA_TEXTO] ?: 1.0f
        }

    override val efectosSonido: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[PreferencesKeys.EFECTOS_SONIDO] ?: true
        }

    override val musicaFondo: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[PreferencesKeys.MUSICA_FONDO] ?: true
        }

    override suspend fun guardarModoOscuro(habilitado: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.MODO_OSCURO] = habilitado
        }
    }

    override suspend fun guardarEscalaTexto(escala: Float) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.ESCALA_TEXTO] = escala
        }
    }

    override suspend fun guardarEfectosSonido(habilitado: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.EFECTOS_SONIDO] = habilitado
        }
    }

    override suspend fun guardarMusicaFondo(habilitado: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.MUSICA_FONDO] = habilitado
        }
    }
}
