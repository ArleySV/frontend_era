package com.era.app.utils

/**
 * Jerarquía de errores de dominio de la app, mapeada 1:1 desde los códigos del
 * backend por [ErrorMapper] (CLAUDE.md §7). Los mensajes al usuario se resuelven
 * en `MensajeError.kt` — aquí solo vive la semántica, no el texto.
 */
sealed class EraError {
    data class Validacion(val detalles: List<String>) : EraError()
    data object CorreoRegistrado : EraError()
    data object CorreoBloqueado : EraError()
    data object UsuarioEnUso : EraError()
    data object OtpInvalido : EraError()
    data object ReenvioThrottled : EraError()
    data object ResetTokenInvalido : EraError()
    data object PasswordReusada : EraError()
    data object CredencialesInvalidas : EraError()
    data object CuentaBloqueada : EraError()
    data object CuentaInactiva : EraError()
    data object SesionExpirada : EraError()
    data object PerfilNoEncontrado : EraError()
    data object ErrorServidor : EraError()
    data object ErrorConexion : EraError()
    data class Desconocido(val codigoHttp: Int?) : EraError()
}
