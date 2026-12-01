# Despliegue del cliente Android — ERA

| Campo | Valor |
|:--|:--|
| Proyecto | ERA — Educación, Repaso y Aprendizaje |
| Evidencia | GA10-220501097-AA6/AA7-EV01 |
| Cliente | Android nativo (Kotlin + Jetpack Compose) |
| Backend | `BACKEND_ERA` — API Ktor |
| Versión de corte | 1.2 / `versionCode 3` (anterior: 1.1 / `versionCode 2`) |
| `minSdk` / `targetSdk` | 26 / 36 |
| Distribución | Google Drive (APK release + LEEME) |

El runbook completo del despliegue (base de datos, backend, túnel y validación de extremo a extremo) está en
[`backend_era/docs/DESPLIEGUE_Y_VALIDACION.md`](https://github.com/ArleySV/backend_era/blob/main/docs/DESPLIEGUE_Y_VALIDACION.md).
Este documento cubre solo el cliente Android.

**Acceso del piloto:** API `https://snowboard-outweigh-crafter.ngrok-free.dev` · APK
`https://drive.google.com/drive/folders/1K-3EK8GBx0xKY61QR9v8C8sTwmS3_30f?usp=sharing`. El enlace de Drive
se comparte como público con la carpeta porque el informe es privado; a las personas invitadas se les envía
un correo personal.

---

## 1. Decisiones del cliente

- **URL configurable en compilación:** `NetworkModule` usa `BuildConfig.BACKEND_URL`; el valor se toma de
  `local.properties` (`backend.url`). No hay URL hardcodeada en el código.
- **Catálogo local:** los 20 niveles, preguntas y opciones viven en
  `app/src/main/assets/trivia_catalog.json`; el cliente funciona offline con Room.
- **Sesión cifrada:** el token JWT se guarda con `EncryptedSharedPreferences`/Keystore; no se registra en logs.
- **Offline-first:** el progreso se guarda en Room y se sincroniza con `POST /api/v1/progress/sync` al
  recuperar la red.
- **Firma estable:** el release usa el keystore del equipo; la actualización 1.2 sobre 1.1 conserva los datos
  porque comparte la misma firma y aumenta `versionCode`.

---

## 2. Requisitos

| Recurso | Condición |
|:--|:--|
| JDK | 17 o superior (verificado con Temurin 21) |
| Android Studio | Versión reciente con soporte para AGP 9.2.1 / SDK 37 |
| SDK | `compileSdk 37`, `targetSdk 36`, `minSdk 26` |
| Dispositivo | Android 8.0 o superior; para el piloto se usó un dispositivo físico |
| Backend | API en ejecución y accesible por HTTPS (túnel ngrok) |
| Firma | `keystore.properties` en la raíz del repo (no se versiona) |

---

## 3. Configurar la URL del backend

Cree `local.properties` en la raíz de `FRONTEND_ERA` (no se versiona; está en `.gitignore`):

```properties
sdk.dir=C\:\\Users\\<usuario>\\AppData\\Local\\Android\\Sdk
backend.url=https://<dominio-fijo>.ngrok-free.dev/api/v1/
```

- Para un backend local en la LAN: `backend.url=http://<IP-del-equipo>:8080/api/v1/`.
- Para el túnel del piloto: `backend.url=https://snowboard-outweigh-crafter.ngrok-free.dev/api/v1/`.
- La URL debe terminar en `/api/v1/`.
- `local.properties` no se commitea; cada desarrollador usa la suya.

El valor se compila en `BuildConfig.BACKEND_URL` y `NetworkModule` lo usa como `baseUrl`. Si cambia la URL,
es necesario **recompilar** el APK; no se puede cambiar en tiempo de ejecución.

---

## 4. Compilar

Desde `FRONTEND_ERA`:

```powershell
# Debug (pruebas locales)
.\gradlew.bat assembleDebug

# Release firmado (distribución)
.\gradlew.bat assembleRelease
```

El release requiere `keystore.properties` en la raíz:

```properties
storeFile=<ruta-al-keystore.jks>
storePassword=<password>
keyAlias=<alias>
keyPassword=<password>
```

No commitee `keystore.properties` ni el `.jks`. El APK queda en
`app\build\outputs\apk\release\app-release.apk`.

---

## 5. Instalar y actualizar

```powershell
# Instalación limpia o actualización sobre la versión anterior
adb install -r app\build\outputs\apk\release\app-release.apk
```

Si no hay `adb`, copie el APK al teléfono y ábralo. Para actualizar desde 1.1 a 1.2:

1. No desinstale la versión anterior.
2. Instale el APK 1.2 encima.
3. Abra la app y compruebe que el progreso y la sesión se conservan.

La actualización solo funciona con la **misma firma** y un `versionCode` mayor. Si Android responde
“Aplicación no instalada”, el APK está firmado con otra clave: no desinstale sin antes respaldar los datos.

---

## 6. Ejecutar

1. Arranque MySQL y el backend (`BACKEND_ERA`).
2. Arranque el túnel ngrok con el dominio fijo.
3. Abra la app; la URL debe apuntar al túnel.
4. Registre un usuario o inicie sesión.
5. Juegue un nivel y sincronice el progreso.
6. Pruebe el modo offline: active modo avión, juegue, reactive la red y sincronice.

En desarrollo, el backend con `APP_DEV_MODE=true` usa el OTP fijo `123456`. En el piloto
(`APP_DEV_MODE=false`) el OTP llega por correo.

---

## 7. Validación del cliente

| Flujo | Comprobación | Resultado esperado |
|:--|:--|:--|
| Arranque sin sesión | Abrir la app sin token | Pantalla de login |
| Arranque con sesión | Abrir la app con token guardado | Home |
| Catálogo | Entrar a Trivia | 20 niveles; solo el 1 disponible |
| Juego | Responder una pregunta | Temporizador de 15 s; acierto completa el nivel |
| Pausa | Fallar dos veces consecutivas | Pausa de 15 s y regreso a la misma pregunta |
| Progreso | Abrir Progreso | Niveles completados y porcentaje coherentes con la BD |
| Sincronización | Jugar y sincronizar | `200`; filas persistidas |
| Offline | Modo avión, jugar, reconectar | Progreso local subido; sin duplicados |
| Actualización | Instalar 1.2 sobre 1.1 | Datos y sesión conservados |
| Reinicio | Reiniciar el PC y abrir la app | Backend y túnel disponibles en menos de 10 min |

Resultados de la evidencia AA6/AA7: **19 casos aprobados y 2 no aplica** (`CP-058` tiempo de arranque y
`CP-070` Android 8.0). El detalle está en la hoja `AA6-AA7` de
`BACKEND_ERA/docs/PRUEBAS_DE_SOFTWARE.xlsx`.

---

## 8. Solución de problemas

| Síntoma | Causa probable | Acción |
|:--|:--|:--|
| `401` en la app | Token ausente o vencido | Inicie sesión de nuevo |
| Error de conexión | Túnel caído o URL incorrecta | Verifique ngrok y `local.properties`; recompile si cambió la URL |
| “Aplicación no instalada” | Firma distinta | Use el mismo keystore; no desinstale sin respaldar |
| No llega el OTP | `APP_DEV_MODE=false` y SMTP | Revise spam/SMTP; en pruebas use `true` |
| Progreso no coincide | Sin sincronizar o catálogo del backend incompleto | Sincronice y verifique los 20 `nivel` en la BD |
| La app no actualiza | `versionCode` no aumentó | Suba `versionCode` y recompile |

---

## 9. Referencias

- [Runbook del backend](https://github.com/ArleySV/backend_era/blob/main/docs/DESPLIEGUE_Y_VALIDACION.md)
- [Contrato de la API](https://github.com/ArleySV/backend_era#endpoints-de-la-api-v1)
- [Decisiones técnicas del cliente](decisiones-tecnicas.md)
- [Colección Postman](postman/README.md)
- Android Developers. (2026). *App signing*. https://developer.android.com/studio/publish/app-signing
