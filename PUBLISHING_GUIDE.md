# Guía de Publicación Multiplataforma APK — Car Audio DSP Pro v6.7.0

Esta guía detalla cómo publicar **Car Audio DSP Pro v6.7.0** desde **GitHub** hacia distribución directa de **APK** en **GitHub Releases**, **Obtainium**, **APKPure**, **Aptoide**, notas para **F-Droid** y la web oficial en **GitHub Pages**.

---

## 0. Compilar el APK desde GitHub Actions (paso a paso)

El repositorio ya incluye el flujo `.github/workflows/build-apk.yml`, que compila, ejecuta las pruebas y
publica los APK. No hace falta instalar Android Studio.

**Paso 1 — Subir los cambios**

```bash
git checkout -b renovacion-6.7.0      # rama de respaldo/trabajo
git add -A
git commit -m "Renovación profesional v6.7.0"
git push -u origin renovacion-6.7.0
```

Al hacer push a `main`, `master`, `v6.0` o `v6.5` el flujo se lanza solo. Si trabajas en otra rama,
usa la pestaña **Actions → Build, Test & APK Release → Run workflow** y elige la rama.

**Paso 2 — Seguir la ejecución**

En GitHub: **Actions → Build, Test & APK Release →** la ejecución más reciente. El orden de los pasos es:

1. `Verify Sources Before Building` — aborta si queda alguna referencia al paquete antiguo o falta un archivo.
2. `Install Required Android SDK Platform (36.1)` — instala la plataforma exacta que exige `compileSdk`.
3. `Run Unit, DSP Engine & Compose UI Tests` — 5 clases de prueba.
4. `Build Direct Install APK (Debug)`.
5. `Build Signed Release APK` — solo si los 3 secretos de firma están configurados (sección 2).

**Paso 3 — Descargar el APK**

Al terminar, entra en la ejecución y baja hasta **Artifacts**:

| Artefacto | Cuándo aparece | Para qué sirve |
| :--- | :--- | :--- |
| `CarAudio-DSP-Pro-v6.7.0-debug.apk` | Siempre | Instalar y probar en tu teléfono. No sirve para publicar en tiendas. |
| `CarAudio-DSP-Pro-v6.7.0-release-signed.apk` | Solo con secretos de firma | Distribución real, actualizaciones y tiendas. |
| `SHA256SUMS.txt` | Siempre | Verificar que el archivo descargado no se corrompió. |

**Paso 4 — Instalar en el teléfono**

Descarga el `.apk` en el teléfono y ábrelo. Android pedirá permitir «instalar apps desconocidas» para
el navegador o el gestor de archivos; concédelo solo para esa instalación. Al ser una versión que
conserva el mismo `applicationId`, se instala **encima** de la anterior y mantiene tus ajustes guardados.

> Importante sobre la firma: si instalaste una versión anterior firmada con otra clave, Android
> rechazará la actualización por «firma incompatible». En ese caso hay que desinstalar una vez
> (perdiendo los ajustes locales salvo que antes exportes el respaldo JSON desde Ajustes).

**Crear un Release con la etiqueta de versión**

Puedes lanzarlo a mano marcando **Crear GitHub Release al finalizar** y escribiendo `v6.7.0`, o subir
una etiqueta:

```bash
git tag v6.7.0
git push origin v6.7.0
```

---

## 1. Subir Cambios a GitHub

1. Desde AI Studio o tu terminal local, realiza el `push` hacia la rama de desarrollo o `main` en `https://github.com/luismiguel38338-cmd/Car-audio-`.
2. Al hacer `push`, **GitHub Actions** ejecutará automáticamente:
   - Pruebas unitarias, motor DSP y renderizado Compose (`:app:testDebugUnitTest`).
   - Compilación de `CarAudio-DSP-Pro-v6.7.0-debug.apk` y (si hay Secrets de firma) `CarAudio-DSP-Pro-v6.7.0-release-signed.apk` + `SHA256SUMS.txt`.
   - Publicación automática de la web oficial y Política de Privacidad en **GitHub Pages** (`.github/workflows/deploy-pages.yml`).

---

## 2. Configurar Secrets de Firma Release en GitHub

Para generar `CarAudio-DSP-Pro-v6.7.0-release-signed.apk` automáticamente en CI:

1. Si aún no tienes un almacén de claves, créalo localmente en tu PC (nunca lo subas al repositorio):
   ```bash
   keytool -genkeypair -v \
     -keystore my-upload-key.jks \
     -alias upload \
     -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Convierte `my-upload-key.jks` a Base64:
   - **Linux / macOS:** `base64 -w 0 my-upload-key.jks`
   - **Windows PowerShell:** `[Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks"))`
3. En GitHub → **Settings → Secrets and variables → Actions**, crea los 3 Secrets:
   - `KEYSTORE_BASE64`
   - `STORE_PASSWORD`
   - `KEY_PASSWORD`

---

## 3. Publicación por Plataforma APK

### A. GitHub Releases & Instalación Directa
- Crea un tag `v6.7.0` o ejecuta manualmente el workflow **Build, Test & APK Release** marcando **Crear GitHub Release al finalizar**.
- Se adjuntarán `CarAudio-DSP-Pro-v6.7.0-debug.apk`, `CarAudio-DSP-Pro-v6.7.0-release-signed.apk` (con Secrets activos) y `SHA256SUMS.txt`.
- La propia app consulta `https://api.github.com/repos/luismiguel38338-cmd/Car-audio-/releases/latest` desde **Ajustes → Actualizaciones** y abre la descarga oficial en el navegador del usuario.

### B. Obtainium (Android)
- Añade el repositorio `https://github.com/luismiguel38338-cmd/Car-audio-` en Obtainium para recibir actualizaciones automáticas cada vez que publiques un Release con `.apk`.

### C. APKPure y Aptoide
- Sube el archivo firmado **`CarAudio-DSP-Pro-v6.7.0-release-signed.apk`**.
- Usa el título **`Car Audio DSP Pro`**, identificador **`com.aistudio.caraudio.vxpqtz`**, textos listos en `fastlane/metadata/android/es-ES/` y `en-US/`, y la URL pública de privacidad:
  `https://luismiguel38338-cmd.github.io/Car-audio-/privacidad.html`

### D. F-Droid (Listo para Envío Open Source — Apache-2.0)
- **Requisitos F-Droid verificados:**
  - Licencia abierta explícita en la raíz (`LICENSE` — `Apache-2.0`).
  - Cero SDKs propietarios de Google/Firebase (`google-services`, `firebase-*`, `play-services-*`, `credentials`, `googleid` eliminados).
  - `dependenciesInfo { includeInApk = false; includeInBundle = false }` activo en `app/build.gradle.kts` (sin bloque binario de firma de Play).
  - Metadatos Fastlane en `fastlane/metadata/android/{es-ES,en-US}/` con iconos `512x512` (`icon.png`), capturas reales y `changelogs/67000.txt`.
- **Receta lista para `fdroiddata` (`metadata/com.aistudio.caraudio.vxpqtz.yml`):**
  ```yaml
  Categories:
    - Multimedia
  License: Apache-2.0
  AuthorName: LM Produce — Luis Miguel
  AuthorEmail: luismiguel38338@gmail.com
  SourceCode: https://github.com/luismiguel38338-cmd/Car-audio-
  IssueTracker: https://github.com/luismiguel38338-cmd/Car-audio-/issues
  Changelog: https://github.com/luismiguel38338-cmd/Car-audio-/releases

  AutoName: Car Audio DSP Pro

  RepoType: git
  Repo: https://github.com/luismiguel38338-cmd/Car-audio-.git

  Builds:
    - versionName: 6.5.0
      versionCode: 65000
      commit: v6.7.0
      subdir: app
      gradle:
        - yes

  AutoUpdateMode: Version
  UpdateCheckMode: Tags
  CurrentVersion: 6.5.0
  CurrentVersionCode: 65000
  ```

---

## 4. Transparencia de Permisos y Privacidad

- `MODIFY_AUDIO_SETTINGS`: Procesamiento AudioFX sobre la sesión de reproducción activa.
- `RECORD_AUDIO` *(opcional)*: Analizador RTA por micrófono y SPL relativo cuando el usuario lo solicita.
- `POST_NOTIFICATIONS` *(opcional, Android 13+)*: Alertas locales de diagnóstico o protección contra clipping.
- `INTERNET`: Solo se usa bajo petición explícita en **Ajustes → Comprobar actualizaciones** hacia GitHub Releases API.
- **Sin cuentas, sin inicio de sesión Google, sin nube y sin permisos intrusivos** (`BIND_NOTIFICATION_LISTENER_SERVICE` y `REQUEST_INSTALL_PACKAGES` permanecen excluidos).
