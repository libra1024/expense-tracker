# Implementación de Internacionalización (i18n) y Selector de Idioma

## Contexto
El proyecto es una aplicación Compose Multiplatform (Android/iOS) que requiere soporte para múltiples idiomas. Se necesita implementar un sistema para gestionar traducciones y permitir al usuario cambiar el idioma de la aplicación en tiempo de ejecución a través de un menú. Una regla de negocio clave es que los nombres de los idiomas en el menú deben mostrarse en su idioma nativo ("Español", "English") y no traducirse dinámicamente.

## Arquitectura y Decisiones de Diseño

### 1. Sistema de Recursos Base
Se utilizará la librería oficial **Compose Multiplatform Resources** (`org.jetbrains.compose.components.resources`), la cual ya está declarada en las dependencias del proyecto.

**Estructura de archivos:**
- `shared/src/commonMain/composeResources/values/strings.xml`: Contendrá las traducciones para el idioma por defecto (Inglés).
- `shared/src/commonMain/composeResources/values-es/strings.xml`: Contendrá las traducciones para el Español.

El plugin de JetBrains generará automáticamente el código para acceder a estas strings de forma segura (ej: `Res.string.hello`).

### 2. Modelo de Datos del Menú de Idiomas
Para garantizar que los idiomas siempre se muestren con su nombre nativo en la interfaz de selección, independientemente de la configuración regional (locale) actual del dispositivo, se utilizará un `enum` en código Kotlin puro como única fuente de la verdad para el menú:

```kotlin
enum class AppLanguage(val code: String, val nativeName: String) {
    ENGLISH(code = "en", nativeName = "English"),
    SPANISH(code = "es", nativeName = "Español")
}
```

### 3. Interfaz de Usuario (UI)
Se creará un Composable (ej: `LanguagePickerMenu`) que iterará sobre los valores del `AppLanguage` y renderizará el `nativeName` directamente en la UI. Al seleccionar una opción, se disparará una acción para actualizar el estado global.

### 4. Cambio de Idioma y Persistencia
Para soportar el cambio dinámico en la aplicación:
1.  **Persistencia:** La selección del usuario se guardará usando el mecanismo de almacenamiento del proyecto (preferiblemente `DataStore` si está disponible, o multiplatform settings).
2.  **Runtime Update:** Se implementará un mecanismo en el punto de entrada de la aplicación (`App.kt` o similar) para forzar la re-composición cuando el idioma cambie. Dado que el soporte para sobreescribir el idioma en runtime puede variar, se proveerá un `CompositionLocal` o se actualizará la configuración subyacente (`Locale.setDefault` en Android, `NSUserDefaults` en iOS) si es estrictamente necesario, seguido de una re-composición completa de la vista.

## Criterios de Aceptación
- La app soporta traducciones a Inglés (por defecto) y Español mediante archivos XML compartidos en `commonMain`.
- Existe un menú de selección de idiomas en la UI.
- El menú muestra estrictamente "English" y "Español".
- Cambiar el idioma desde el menú actualiza las strings de toda la app al instante.
- (Opcional, sujeto a implementación) La selección persiste tras cerrar y abrir la aplicación.
