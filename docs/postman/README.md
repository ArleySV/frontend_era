# ERA API — Colección Postman

## Instrucciones de uso

### 1. Importar la colección
1. Abre **Postman**
2. Menú superior → **Import** → **Import File**
3. Selecciona el archivo:
   ```
   docs/postman/ERA-API.postman_collection.json
   ```
4. Confirma la importación

### 2. Importar el entorno
1. En Postman, haz clic en el icono de **engranaje** (esquina superior derecha) → **Manage Environments**
2. Haz clic en **Import File**
3. Selecciona:
   ```
   docs/postman/ERA-local.postman_environment.json
   ```
4. Selecciona el entorno **ERA Local** como activo (checkbox)

### 3. Ejecutar el flujo en orden

**IMPORTANTE:** Las peticiones deben ejecutarse en este orden porque algunas dependen del token JWT obtenido en pasos anteriores.

#### Flujo de registro y autenticación
1. **1. Registro** → Registra un nuevo usuario
2. **2. Verificar correo** → Usa OTP fijo `123456`
3. **3. Login** → Obtiene el JWT que se guarda automáticamente en `{{token}}`
4. **4. Logout** → Cierra sesión

#### Flujo de recuperación de contraseña
5. **5. Solicitar OTP** → Pide OTP de recuperación
6. **6. Verificar OTP** → Obtiene `{{resetToken}}`
7. **7. Confirmar nueva contraseña** → Cambia la contraseña

#### Flujo de operaciones del usuario (requiere login primero)
8. **8. GET /users/me** → Consulta perfil
9. **9. PATCH /users/me** → Actualiza username
10. **10. DELETE /users/me** → Elimina cuenta

#### Progreso
11. **11. GET /progress/sync** → Consulta progreso
12. **12. POST /progress/sync** → Sincroniza progreso
13. **13. POST /progress/reset** → Reinicia progreso

#### Comentarios
14. **14. POST /feedback/comments** → Envía comentario

#### Avatar
15. **15. GET /users/me/avatar** → Descarga avatar (404 si usa preset)
16. **16. PUT /users/me/avatar** → Sube un archivo .jpg

### 4. Ejecutar todas las peticiones
- En la vista de colección, haz clic en el botón **Runner** (esquina superior derecha)
- Selecciona el entorno **ERA Local**
- Haz clic en **Run** para ejecutar todas las peticiones en orden
- Postman validará automáticamente cada respuesta con las pruebas `pm.test`

### 5. Interpretar los resultados
- ✅ Verde: la prueba pasó (código HTTP esperado y validaciones correctas)
- ❌ Rojo: la prueba falló (revisa el código de respuesta)

## Variables del entorno

| Variable | Valor | Descripción |
|---|---|---|
| `baseUrl` | `http://192.168.0.101:8080/api/v1` | URL base del backend |
| `token` | *(auto)* | JWT obtenido en login |
| `correo` | `test_era_demo@example.com` | Correo de prueba |
| `usuario` | `test_era_demo` | Nombre de usuario de prueba |
| `password` | `TestPassword123!` | Contraseña de prueba |
| `resetToken` | *(auto)* | Token de recuperación de contraseña |

## Notas importantes

- **El OTP de desarrollo es siempre `123456`** (configurado en el backend con `APP_DEV_MODE=true`)
- La contraseña de prueba debe cumplir: mínimo 8 caracteres, al menos una mayúscula, una minúscula, un número y un símbolo
- El endpoint de avatar (16) requiere seleccionar manualmente un archivo `.jpg`, `.png` o `.webp` menor a 2MB en Postman
- Después de ejecutar **10. DELETE /users/me**, necesitas registrarte de nuevo para continuar con las siguientes pruebas
