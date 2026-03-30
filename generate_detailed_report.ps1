# Definición de datos para el informe detallado
$reportData = @{
    Title = "Informe Técnico Detallado: Proyecto TempHora"
    Description = "Análisis exhaustivo de la arquitectura, componentes, frameworks y esquemas de datos del ecosistema TempHora (Backend, Frontend y Mobile)."
    Sections = @(
        @{
            Title = "1. BACKEND: Arquitectura REST & Acceso a Datos"
            Content = "El backend actúa como el núcleo centralizado de datos y autenticación, diseñado sobre .NET 9.0 con un enfoque en seguridad y escalabilidad."
            Items = @(
                "Framework: ASP.NET Core Web API 9.0.",
                "Acceso a Datos: Entity Framework Core 9.0 utilizando el patrón Code First.",
                "Base de Datos: Microsoft SQL Server.",
                "Gestión de Identidad: Implementación personalizada de JWT (JSON Web Tokens) con hashing de contraseñas mediante Microsoft.AspNetCore.Identity.PasswordHasher.",
                "Middleware Principal: CORS (configurado para permitir clientes Vue y Mobile), Authentication, Authorization, Routing, Swagger/OpenAPI.",
                "Servicios Transversales: JwtService (generación de tokens), Logging de accesos con localización (IP, Lat/Long)."
            )
            SubSections = @(
                @{
                    Title = "Definición de API REST"
                    Items = @(
                        "Auth: /api/Auth/login (Soporta Password y PIN), /api/Auth/biometric-login, /api/Auth/register.",
                        "Registros: /api/Registros (Control de entradas/salidas, visitas médicas, etc.).",
                        "Calendario: /api/Calendar (Gestión de días laborales y solicitudes de vacaciones).",
                        "Empresas: /api/Empresas (Administración de entidades corporativas).",
                        "Usuarios: /api/Usuario (Gestión de perfiles, idiomas y configuración de biometría)."
                    )
                },
                @{
                    Title = "Esquema de Base de Datos (Principales Entidades)"
                    Items = @(
                        "User: Credenciales, Roles (USER/ADMIN), Token Biométrico, Idioma, Relación con Empresa.",
                        "Empresa: Identificador y nombre comercial.",
                        "Registro: Histórico de marcajes con Tipo (Inicio/Fin), Timestamp, Geolocalización y Comentarios. Las listas de registros deben ser por empresa, usuario y fecha.",
                        "Motivo: Diccionario multilingüe para tipos de jornada (INICIO, FINAL, MEDICO, OTROS).",
                        "LoginLog: Auditoría detallada de cada inicio de sesión con datos geográficos e IP pública."
                    )
                }
            )
        },
        @{
            Title = "2. FRONTEND: Aplicación Web & Híbrida"
            Content = "Interfaz de usuario reactiva construida para ofrecer una experiencia fluida tanto en navegadores como en dispositivos móviles a través de Capacitor."
            Items = @(
                "Framework Nucleo: Vue.js 3 (Composition API).",
                "Gestión de Estado: Pinia (moderno) y Vuex (legacy/transicional).",
                "Enrutamiento: Vue Router para la navegación SPA.",
                "Comunicación: Axios con interceptores para gestión de tokens JWT y errores.",
                "Estilos: Tailwind CSS 3 (Utility-first CSS) con PostCSS.",
                "Internacionalización: vue-i18n con soporte completo para ES, CA, EN, EU, GL, FR, IT.",
                "Bridge Móvil: Capacitor 7 (incluye plugins para Geolocation y Native Biometric)."
            )
        },
        @{
            Title = "3. MOBILE: Multiplataforma Nativo (KMP)"
            Content = "Desarrollo de próxima generación utilizando Kotlin Multiplatform para maximizar la reutilización de código entre Android e iOS."
            Items = @(
                "Framework KMP: Kotlin Multiplatform para compartir la capa de datos y lógica de negocio.",
                "UI Shared: Compose Multiplatform 1.7.0 para interfaces de usuario consistentes.",
                "Cliente HTTP: Ktor Client 3.0.1 con motores específicos (OkHttp para Android, Darwin para iOS).",
                "Serialización: kotlinx-serialization para el mapeo de JSON desde la API.",
                "Gestión de Tiempo: kotlinx-datetime para precisión en registros de jornada.",
                "Almacenamiento Seguro: Implementación multiplataforma para almacenamiento de credenciales y tokens."
            )
            SubSections = @(
                @{
                    Title = "Componentes Compartidos"
                    Items = @(
                        "TempHoraApi: Implementación de la lógica de red y control de sesiones.",
                        "CalendarView & RecordsView: Componentes visuales de alta complejidad compartidos.",
                        "Strings: Sistema de traducción reactivo compartido nativamente."
                    )
                }
            )
        }
    )
}

# Iniciar Word via COM
$Word = New-Object -ComObject Word.Application
$Word.Visible = $false
$Doc = $Word.Documents.Add()
$Selection = $Word.Selection

# Estilos de fuentes para "Premium Look"
$TitleFont = "Segoe UI Semibold"
$BodyFont = "Segoe UI"
$BlueColor = 2962496 # Color azul oscuro

# Título Principal
$Selection.Font.Name = $TitleFont
$Selection.Font.Size = 24
$Selection.Font.Color = $BlueColor
$Selection.TypeText($reportData.Title)
$Selection.TypeParagraph()

# Descripción
$Selection.Font.Name = $BodyFont
$Selection.Font.Size = 12
$Selection.Font.Color = 0
$Selection.Font.Italic = $true
$Selection.TypeText($reportData.Description)
$Selection.TypeParagraph()
$Selection.Font.Italic = $false
$Selection.TypeParagraph()

# Iterar sobre las secciones
foreach ($section in $reportData.Sections) {
    # Título de Sección
    $Selection.Font.Name = $TitleFont
    $Selection.Font.Size = 16
    $Selection.Font.Color = $BlueColor
    $Selection.TypeText($section.Title)
    $Selection.TypeParagraph()

    # Contenido de Sección
    $Selection.Font.Name = $BodyFont
    $Selection.Font.Size = 11
    $Selection.Font.Color = 0
    $Selection.TypeText($section.Content)
    $Selection.TypeParagraph()

    # Items de Sección
    foreach ($item in $section.Items) {
        $Selection.Range.ListFormat.ApplyBulletDefault()
        $Selection.TypeText($item)
        $Selection.TypeParagraph()
    }
    $Selection.Range.ListFormat.RemoveNumbers()

    # SubSecciones
    if ($section.SubSections) {
        foreach ($sub in $section.SubSections) {
            $Selection.Font.Bold = $true
            $Selection.TypeText($sub.Title)
            $Selection.TypeParagraph()
            $Selection.Font.Bold = $false
            
            foreach ($subItem in $sub.Items) {
                $Selection.Range.ListFormat.ApplyBulletDefault()
                $Selection.TypeText($subItem)
                $Selection.TypeParagraph()
            }
            $Selection.Range.ListFormat.RemoveNumbers()
        }
    }
    $Selection.TypeParagraph()
}

# Guardar y cerrar
$DesktopPath = [Environment]::GetFolderPath("Desktop")
$SavePath = Join-Path $DesktopPath "Informe_Tecnico_TempHora_Detallado.docx"

# Forzar codificación UTF-8 en la ruta si fuera necesario, aunque COM usa strings Unicode nativas
[string]$finalPath = $SavePath
$Doc.SaveAs([ref]$finalPath, [ref]12)
$Doc.Close()
$Word.Quit()

Write-Output "SUCCESS: El informe detallado se ha generado en: $SavePath"
