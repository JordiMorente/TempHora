# Configuración de iOS para TempHora

Este proyecto utiliza **Compose Multiplatform**. Para compilarlo en iOS, sigue estos pasos en un ordenador con **macOS** y **Xcode**:

## Requisitos
1.  **Xcode** (Versión 15+)
2.  **CocoaPods** (opcional, pero recomendado si usas librerías nativas)
3.  **Kotlin Multiplatform Mobile Plugin** en Android Studio.

## Pasos para ejecutar:

1.  **Abrir Xcode**: Crea un nuevo proyecto de tipo "App" en la carpeta `iosApp`.
2.  **Añadir Archivos**: Añade los archivos `ContentView.swift` y `iOSApp.swift` que ya están en la carpeta al proyecto.
3.  **Configurar Gradle Framework**:
    *   En Xcode, ve a las opciones de tu Target -> **Build Phases**.
    *   Crea un nuevo **Run Script Phase**.
    *   Pega el siguiente script para llamar a Gradle y generar el binario compartido:
        ```bash
        cd "$SRCROOT/.."
        ./gradlew :shared:embedAndSignAppleFrameworkForXcode
        ```
    *   Mueve este script por encima de la fase "Compile Sources".
4.  **Enlazar el Framework**:
    *   En **Build Settings**, añade el path a los frameworks generados en `Search Paths -> Framework Search Paths`:
        `$(SRCROOT)/../shared/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)`
    *   En **General**, añade el framework `shared.framework` (lo encontrarás en la ruta anterior después de la primera compilación).

## Notas:
*   El diseño que hemos hecho en Compose se verá **exactamente igual** en iOS que en Android.
*   El botón de "Atrás" en iOS se maneja por gestos (deslizar desde el borde), no por botón físico.
