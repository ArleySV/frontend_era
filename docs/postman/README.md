# ERA API — Colección Postman (v3 YAML)

## Requisitos
- **Postman v12+** (formato v3 YAML Local View)

## Estructura

```
docs/postman/
├── .postman/resources.yaml          # Configuración del workspace
├── postman/
│   ├── collections/
│   │   └── ERA API - Demostración/  # Colección con 17 peticiones
│   │       ├── .resources/definition.yaml
│   │       ├── Auth/ (8 requests)
│   │       ├── Usuarios/ (3 requests)
│   │       ├── Progreso/ (3 requests)
│   │       ├── Comentarios/ (1 request)
│   │       └── Avatar/ (2 requests)
│   └── environments/
│       └── ERA Local.environment.yaml
└── README.md
```

## Instrucciones de uso

### 1. Abrir la carpeta en Postman
1. Abre **Postman**
2. Menú superior → **File** → **Open** → **Folder**
3. Selecciona la carpeta `docs/postman`
4. Postman detectará automáticamente la colección y el entorno

### 2. Seleccionar el entorno
1. En la esquina superior derecha, haz clic en el selector de entorno
2. Selecciona **ERA Local**
3. Verifica que las variables estén configuradas

### 3. Ejecutar el flujo en orden

**IMPORTANTE:** Las peticiones deben ejecutarse en este orden porque dependen del token JWT.

#### Flujo de registro y autenticación
1. **1. Registro** → Registra un nuevo usuario
2. **2. Verificar correo** → Usa OTP fijo `123456`
3. **3. Reenvío OTP** → Reenvía el OTP de verificación
4. **4. Login** → Obtiene el JWT en `{{token}}`
5. **5. Logout** → Cierra sesión

#### Flujo de recuperación de contraseña
6. **6. Solicitar OTP** → Pide OTP de recuperación
7. **7. Verificar OTP** → Obtiene `{{resetToken}}`
8. **8. Confirmar nueva contraseña** → Cambia la contraseña

#### Flujo de operaciones del usuario (requiere login)
9. **9. GET /users/me** → Consulta perfil
10. **10. PATCH /users/me** → Actualiza username
11. **11. DELETE /users/me** → Elimina cuenta

#### Progreso
12. **12. GET /progress/sync** → Consulta progreso
13. **13. POST /progress/sync** → Sincroniza progreso
14. **14. POST /progress/reset** → Reinicia progreso

#### Comentarios
15. **15. POST /feedback/comments** → Envía comentario

#### Avatar
16. **16. GET /users/me/avatar** → Descarga avatar (404 si usa preset)
17. **17. PUT /users/me/avatar** → Sube un archivo .jpg

### 4. Ejecutar todas las peticiones
- Haz clic en el botón **Runner** de la colección
- Selecciona el entorno **ERA Local**
- Haz clic en **Run**

### 5. Interpretar los resultados
- ✅ Verde: prueba pasada
- ❌ Rojo: prueba falló

## Variables del entorno

| Variable | Valor | Descripción |
|---|---|---|
| `baseUrl` | `http://127.0.0.1:8080/api/v1` | URL base del backend |
| `token` | *(auto)* | JWT obtenido en login |
| `correo` | `test_era_demo@example.com` | Correo de prueba |
| `usuario` | `test_era_demo` | Nombre de usuario |
| `password` | `M1Sup3r#Segura!` | Contraseña de prueba |
| `resetToken` | *(auto)* | Token de recuperación |

## Notas importantes

- **El OTP de desarrollo es siempre `123456`** (`APP_DEV_MODE=true`)
- La contraseña debe cumplir: mínimo 8 caracteres, mayúscula, minúscula, número y símbolo
- El endpoint de avatar (17) requiere archivo `.jpg`, `.png` o `.webp` menor a 2MB
- Después de **11. DELETE /users/me**, regístrarte de nuevo para continuar
