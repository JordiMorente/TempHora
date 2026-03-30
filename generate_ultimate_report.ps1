try {
    $Word = New-Object -ComObject Word.Application
    $Word.Visible = $false
    $Doc = $Word.Documents.Add()
    $Selection = $Word.Selection

    # Configuración de estilos
    function Add-H1($text) {
        $Selection.Font.Name = "Segoe UI Semibold"
        $Selection.Font.Size = 24
        $Selection.Font.Color = 2962496
        $Selection.TypeText($text)
        $Selection.TypeParagraph()
    }
    function Add-H2($text) {
        $Selection.Font.Name = "Segoe UI Semibold"
        $Selection.Font.Size = 18
        $Selection.Font.Color = 2962496
        $Selection.TypeText($text)
        $Selection.TypeParagraph()
    }
    function Add-H3($text) {
        $Selection.Font.Name = "Segoe UI Semibold"
        $Selection.Font.Size = 14
        $Selection.Font.Color = 6908265
        $Selection.TypeText($text)
        $Selection.TypeParagraph()
    }
    function Add-P($text) {
        $Selection.Font.Name = "Segoe UI"
        $Selection.Font.Size = 11
        $Selection.Font.Color = 0
        $Selection.Font.Bold = $false
        $Selection.Font.Italic = $false
        $Selection.TypeText($text)
        $Selection.TypeParagraph()
    }
    function Add-Bullet($text) {
        $Selection.Range.ListFormat.ApplyBulletDefault()
        $Selection.Font.Name = "Segoe UI"
        $Selection.Font.Size = 10
        $Selection.Font.Bold = $false
        $Selection.TypeText($text)
        $Selection.TypeParagraph()
        $Selection.Range.ListFormat.RemoveNumbers()
    }

    # CONTENIDO #

    Add-H1 "INFORME TECNOLOGICO TOTAL: PROYECTO TEMPHORA"
    Add-P "Este documento técnico detalla de forma exhaustiva la infraestructura, base de datos, endpoints de API y vistas de usuario del ecosistema TempHora."
    $Selection.TypeParagraph()

    # SECCION 1: BACKEND
    Add-H2 "1. BACKEND: .NET 9.0 CORE & WEB API"
    Add-H3 "Tecnologias y Frameworks:"
    Add-Bullet "Lenguaje: C# 13 / .NET 9.0 (ASP.NET Core Web API)"
    Add-Bullet "ORM: Entity Framework Core 9.0 (Code First)"
    Add-Bullet "Base de Datos: SQL Server"
    Add-Bullet "Autenticación: JWT Bearer & PasswordHasher para seguridad criptográfica"
    Add-Bullet "Documentación: OpenAPI / Swagger UI interactivo"

    Add-H3 "Modelos de Base de Datos y tablas:"
    Add-P "USERS (Usuarios): Id (INT PK), Username, Email, PasswordHash, Pin, Role, EmpresaId (FK), Language, IsNotActive, BiometricToken."
    Add-P "REGISTROS (Marcajes): Id (INT PK), Tipo (Entrada/Salida), FechaHoraOriginal, FechaHoraModificada, LatitudOriginal/Modificada, LongitudOriginal/Modificada, EmpresaId (FK), UsuarioId (FK), MotivoId (FK), IsNotUpdated. Importante: Las listas de registros deben ser por empresa, usuario y fecha."
    Add-P "EMPRESA: Id (INT PK), Name."
    Add-P "MOTIVOS: Id (INT PK), Codigo, Textos Multilingües (ES, CA, EN, EU, GL, FR, IT)."

    Add-H3 "Relaciones de Dominio:"
    Add-Bullet "Empresa 1 : N Usuarios (Propiedad de entidad empresarial)"
    Add-Bullet "Usuario 1 : N Registros (Histórico de jornada del empleado)"
    Add-Bullet "Motivo 1 : N Registros (Tipificación de cada marcaje)"

    Add-H3 "Endpoints API REST Principales:"
    Add-Bullet "AUTH: /api/Auth/login, /api/Auth/register, /api/Auth/biometric-login"
    Add-Bullet "REGISTROS: /api/Registros (GET por User/Empresa, POST para crear, PUT para editar)"
    Add-Bullet "DASHBOARD: /api/Dashboard (Estadísticas y resúmenes de horas)"
    Add-Bullet "USUARIO: /api/Usuario (Gestión de perfil y configuración regional)"
    $Selection.InsertBreak(7)

    # SECCION 2: FRONTEND
    Add-H2 "2. FRONTEND: VUE.JS 3 & VITE"
    Add-H3 "Staff Tecnológico:"
    Add-Bullet "Framework Principal: Vue.js 3 (Composition API / Setup script)"
    Add-Bullet "Build Tool: Vite 7 con soporte para HMR y empaquetado optimizado"
    Add-Bullet "Gestión de Estado: Pinia para datos de sesión y UI state"
    Add-Bullet "Estilos: Tailwind CSS para diseño responsivo mobile-first"
    Add-Bullet "PWA: Soporte para instalación como aplicación web nativa"

    Add-H3 "Descripciones de Pantallas (Vistas):"
    Add-P "Dashboard Principal: Panel de control con botones táctiles para inicio y fin de jornada, y cronómetro de tiempo trabajado."
    Add-P "Historial de Registros: Tabla filtrable para visualizar todos los marcajes, con mapa de geolocalización integrado."
    Add-P "Configuración de Perfil: Gestión de idioma, PIN de acceso rápido y biometría."
    Add-P "Administración: Vistas de listado y edición para Usuarios y Empresas."
    $Selection.InsertBreak(7)

    # SECCION 3: MOBILE
    Add-H2 "3. MOBILE: KOTLIN MULTIPLATFORM (KMP)"
    Add-H3 "Componentes y UI:"
    Add-Bullet "Arquitectura: Compartición de lógica de negocio y API en Kotlin Common."
    Add-Bullet "UI Shared: Compose Multiplatform para layouts únicos en Android e iOS."
    Add-Bullet "Cliente HTTP: Ktor Client para comunicaciones seguras con el Backend."
    Add-Bullet "Seguridad: Secure Storage nativo para credenciales de usuario."
    Add-Bullet "Integración: Sensores de GPS y Biométrica activados nativamente."

    # GUARDADO FINAL #
    $dt = [Environment]::GetFolderPath("Desktop")
    $sp = [IO.Path]::Combine($dt, "Informe_Tecnologico_TOTAL_TempHora.docx")
    
    [string]$finalPath = $sp
    $Doc.SaveAs([ref]$finalPath, [ref]12)
    $Doc.Close()
    $Word.Quit()

    Write-Host "SUCCESS: El informe total se ha generado correctamente."
} catch {
    if ($Word) { $Word.Quit() }
    Write-Host "ERROR: $($_.Exception.Message)"
    exit 1
}
