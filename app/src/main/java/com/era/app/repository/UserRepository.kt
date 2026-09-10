package com.era.app.repository

import com.era.app.remote.dto.user.UserProfile

/**
 * Contrato de cuenta de usuario (módulos D y E): perfil (`GET/PATCH /me`) y
 * eliminación de cuenta (`DELETE /me`, con re-verificación de contraseña).
 * Implementación: [RemoteUserRepository].
 */
interface UserRepository {
    suspend fun obtenerPerfil(): Resultado<UserProfile>
    suspend fun actualizarNombreUsuario(nombre: String): Resultado<UserProfile>
    suspend fun eliminarCuenta(contrasena: String): Resultado<Unit>
}
