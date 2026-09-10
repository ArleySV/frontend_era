package com.era.app.utils

import com.era.app.remote.dto.common.ErrorResponse
import java.io.IOException

/**
 * Error-mapper central (D-02, CLAUDE.md §7): traduce respuestas HTTP y excepciones
 * de red a la jerarquía de dominio [EraError].
 *
 * Regla de oro: se mapea SIEMPRE por el campo `error` del body, NUNCA por el
 * mensaje — los textos del backend son deliberadamente genéricos (anti-enumeración).
 */
object ErrorMapper {

    fun desdeHttp(status: Int, body: ErrorResponse?): EraError {
        if (body == null) return EraError.Desconocido(status)
        return when (body.error) {
            "VALIDATION_ERROR" -> EraError.Validacion(
                detalles = body.details.orEmpty().map { it.message }
            )
            "INVALID_REQUEST" -> EraError.Validacion(
                detalles = listOf("Solicitud inválida")
            )
            "EMAIL_ALREADY_REGISTERED" -> EraError.CorreoRegistrado
            "EMAIL_LOCKED" -> EraError.CorreoBloqueado
            "CONFLICT" -> EraError.UsuarioEnUso
            "OTP_INVALID_OR_EXPIRED" -> EraError.OtpInvalido
            "OTP_RESEND_THROTTLED" -> EraError.ReenvioThrottled
            "RESET_TOKEN_INVALID" -> EraError.ResetTokenInvalido
            "PASSWORD_REUSED" -> EraError.PasswordReusada
            "INVALID_CREDENTIALS" -> EraError.CredencialesInvalidas
            "ACCOUNT_LOCKED" -> EraError.CuentaBloqueada
            "ACCOUNT_INACTIVE" -> EraError.CuentaInactiva
            "UNAUTHORIZED" -> EraError.SesionExpirada
            "NOT_FOUND" -> EraError.PerfilNoEncontrado
            "INTERNAL_ERROR" -> EraError.ErrorServidor
            else -> EraError.Desconocido(status)
        }
    }

    // IOException (sin host, timeout, DNS...) es el único caso "sin conexión";
    // el resto se reporta como desconocido para no enmascarar bugs.
    fun desdeThrowable(t: Throwable): EraError = when (t) {
        is IOException -> EraError.ErrorConexion
        else -> EraError.Desconocido(null)
    }
}
