package com.era.app.repository

/**
 * Contrato de sesión local: token JWT y correo del usuario autenticado.
 * Implementación: [TokenManagerSesion] (adapter sobre [com.era.app.utils.TokenManager],
 * que persiste cifrado en EncryptedSharedPreferences — CLAUDE.md §5).
 * La interfaz existe para permitir fakes en tests (patrón LoginViewModelTest).
 */
interface SesionRepository {
    fun guardarToken(token: String)
    fun obtenerToken(): String?
    fun guardarCorreo(correo: String)
    fun obtenerCorreo(): String?
    fun limpiarToken()
    fun tieneToken(): Boolean
}
