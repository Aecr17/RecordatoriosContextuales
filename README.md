# 📱 Recordatorios Contextuales

Aplicación móvil nativa para Android desarrollada en **Kotlin** con **Jetpack Compose**, diseñada para gestionar tareas y recordatorios diarios organizados por categoría, prioridad, estado, fecha de vencimiento, ubicación y avisos programados, con autenticación y sincronización en la nube mediante **Firebase**.

---

## ✨ Funcionalidades principales

* **Autenticación de usuarios (`AuthGate` / `AuthScreen`):** Registro e inicio de sesión con correo electrónico y contraseña mediante Firebase Authentication, con manejo de estados de carga, validación de formularios, traducción de errores y cierre de sesión.
* **Gestión de recordatorios:** Visualización de resumen de tareas (totales y pendientes) y listado dinámico con etiquetas visuales de categoría, prioridad (`Baja`, `Media`, `Alta`) y estado (`Pendiente`, `En curso`, `Completado`).
* **Contexto enriquecido:** Soporte para fecha de vencimiento, descripción de ubicación y avisos programados por recordatorio.
* **Sincronización con la nube:** Integración con Cloud Firestore (`FirebaseReminderDataSource`) con manejo de estados de interfaz (`CloudUiState`: carga, vacío, error y restauración).
* **Personalización de tema:** Cambio entre **Tema Claro** y **Tema Oscuro** persistido localmente mediante **Jetpack DataStore Preferences**.

---

🛠️ Tecnologías y arquitectura

* **Lenguaje:** Kotlin
* **Interfaz de usuario:** Jetpack Compose + Material Design 3
* **Arquitectura:** MVVM (`AuthViewModel`, `ReminderRepository`, `FirebaseReminderDataSource`)
* **Backend y nube (Firebase BoM `33.7.0`):**
  * Firebase Authentication (`firebase-auth`)
  * Cloud Firestore (`firebase-firestore`)
  * Coroutines Play Services (`kotlinx-coroutines-play-services`)
* **Persistencia local:** DataStore Preferences

---

## 📂 Estructura principal del proyecto

```text
app/src/main/java/com/example/recordatorioscontextuales/
├── data/
│   ├── preferences/        # AppPreferences, AppTheme y PreferencesDataStore
│   ├── remoto/             # FirebaseServices, FirebaseReminderDataSource e interfaz
│   └── ReminderRepository.kt
├── ui/
│   ├── auth/               # AuthGate.kt y AuthScreen.kt
│   └── state/              # CloudUiState.kt
├── ViewModel/
│   └── AuthViewModel.kt    # Lógica de registro, login y traducción de errores
└── MainActivity.kt         # Punto de entrada, tema dinámico y navegación protegida

⚙️ Requisitos previos e instalación (para compilar el proyecto)
Por motivos de seguridad, este repositorio no incluye el archivo de configuración privada de Firebase (google-services.json) ni las claves de firma (*.jks). Si clonás este proyecto para compilarlo localmente en Android Studio, seguí estos pasos:

Clonar el repositorio:

Bash
git clone <URL_DE_TU_REPOSITORIO>
Configurar Firebase:

Creá un proyecto en Firebase Console y registrá una app Android con el nombre de paquete:

Plaintext
com.example.recordatorioscontextuales
Descargá el archivo google-services.json y ubicalo dentro de la carpeta app/:

Plaintext
RecordatoriosContextuales/app/google-services.json
En Authentication > Sign-in method, habilitá el proveedor Correo electrónico/contraseña.

En Firestore Database, creá la base de datos y verificá que las reglas de seguridad permitan lectura/escritura a usuarios autenticados.

Sincronizar y ejecutar:

Abrí el proyecto en Android Studio, ejecutá Sync Project with Gradle Files y presioná Run 'app' (Shift + F10) sobre un emulador con Google Play Services o dispositivo físico.

📦 Instalación directa (APK)
Si contás con el archivo compilado app-release.apk:

Transferilo a un dispositivo Android (Android 8.0 o superior) o arrastralo sobre un emulador activo.
Habilitá la opción Instalar aplicaciones de orígenes desconocidos si el sistema lo solicita.
Abrí la app, seleccioná "No tengo cuenta. Registrarme" para crear un usuario nuevo (contraseña de al menos 6 caracteres) o iniciá sesión con una cuenta existente.

