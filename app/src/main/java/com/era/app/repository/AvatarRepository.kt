package com.era.app.repository

/**
 * Contrato de avatar personalizado (módulo I, Fase 9): subida multipart
 * (`PUT /users/me/avatar`, ≤2 MB jpeg/png/webp — validado en cliente por
 * AvatarFileValidator, D-57) y descarga del binario (`GET /users/me/avatar`,
 * requiere JWT; 404 si el usuario usa preset).
 */
interface AvatarRepository {
    suspend fun subirAvatar(bytes: ByteArray, filename: String?, mimeType: String): Resultado<Unit>
    suspend fun obtenerAvatarBytes(): Resultado<ByteArray>
}
