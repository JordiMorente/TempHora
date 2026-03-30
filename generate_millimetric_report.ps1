# Forzar codificación UTF-8 para evitar problemas con acentos
$OutputEncoding = [System.Text.Encoding]::UTF8
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

try {
    $Word = New-Object -ComObject Word.Application
    $Word.Visible = $false
    $Doc = $Word.Documents.Add()
    $Selection = $Word.Selection

    function Set-Style($name, $size, $bold, $color, $italic=$false) {
        $Selection.Font.Name = $name
        $Selection.Font.Size = $size
        $Selection.Font.Bold = $bold
        $Selection.Font.Color = $color
        $Selection.Font.Italic = $italic
    }

    $Primary = 2962496
    $Secondary = 6908265

    # TÍTULO PRINCIPAL (Usando acentos correctamente)
    Set-Style "Segoe UI Semibold" 28 $true $Primary
    $Selection.TypeText("ESPECIFICACIÓN TÉCNICA MILIMÉTRICA - PROYECTO TEMPHORA")
    $Selection.TypeParagraph()
    Set-Style "Segoe UI" 12 $false $Secondary $true
    $Selection.TypeText("Documentación del Sistema Integral de Control Horario y Gestión Laboral")
    $Selection.TypeParagraph()
    $Selection.TypeParagraph()

    # 1. ARQUITECTURA DE SISTEMA
    Set-Style "Segoe UI Semibold" 20 $true $Primary
    $Selection.TypeText("1. ARQUITECTURA GLOBAL DEL SISTEMA")
    $Selection.TypeParagraph()
    Set-Style "Segoe UI" 11 $false 0
    $Selection.TypeText("El ecosistema TempHora se basa en una arquitectura de servicios desacoplados que interactúan mediante una API RESTful protegida por JWT. El sistema se divide en tres capas principales:")
    $Selection.TypeParagraph()
    $Selection.Range.ListFormat.ApplyBulletDefault()
    $Selection.TypeText("Capa de Datos: SQL Server gestionado mediante Entity Framework Core 9.0.")
    $Selection.TypeParagraph()
    $Selection.TypeText("Capa de Lógica (Backend): Servidor ASP.NET Core 9.0 (C# 13).")
    $Selection.TypeParagraph()
    $Selection.TypeText("Capa de Cliente (Frontend/Mobile): Single Page Application (Vue.js 3) y Aplicaciones Nativas (Kotlin Multiplatform).")
    $Selection.TypeParagraph()
    $Selection.Range.ListFormat.RemoveNumbers()
    $Selection.TypeParagraph()

    # 2. ESPECIFICACIÓN DE BASE DE DATOS
    Set-Style "Segoe UI Semibold" 18 $true $Primary
    $Selection.TypeText("2. DISEÑO FÍSICO DE BASE DE DATOS")
    $Selection.TypeParagraph()
    
    $Tables = @(
        "TABLA USERS: Id (PK, identity), Username (NVARCHAR 100), Email (NVARCHAR 200, UNIQUE), PasswordHash (NVARCHAR MAX), Pin (NVARCHAR MAX, Hashed), Role (NVARCHAR 50), EmpresaId (FK, INT), BiometricToken (NVARCHAR 255), Language (NVARCHAR 10), IsNotActive (BIT).",
        "TABLA REGISTROS: Id (PK, identity), UsuarioId (FK, INT), EmpresaId (FK, INT), MotivoId (FK, INT, NULL), Tipo (NVARCHAR 20: 'entrada'/'salida'), FechaHoraOriginal (DATETIME2), FechaHoraModificada (DATETIME2), LatitudOriginal/Modificada (NVARCHAR 50), LongitudOriginal/Modificada (NVARCHAR 50), IsNotUpdated (BIT). Las listas deben ser por empresa, usuario y fecha.",
        "TABLA EMPRESA: Id (PK, identity), Name (NVARCHAR 200), Language (NVARCHAR 10).",
        "TABLA MOTIVOS: Id (PK, identity), Codigo (NVARCHAR 20), Texto_ES/CA/EN/EU/GL/FR/IT (NVARCHAR 100).",
        "TABLA TEMPHORA_LABOR_DAYS: Id (PK, identity), Date (DATETIME2), Type (NVARCHAR 20: 'Festivo'/'Laborable'), EmpresaId (INT).",
        "TABLA TEMPHORA_VACATION_REQUESTS: Id (PK, identity), Date (DATETIME2), UsuarioId (FK, INT), Status (NVARCHAR 20: 'PENDING'/'APPROVED'/'REJECTED'), DateRequested (DATETIME2)."
    )
    foreach($t in $Tables) {
        $Selection.Font.Bold = $true
        $Selection.TypeText($t.Split(":")[0] + ":")
        $Selection.Font.Bold = $false
        $Selection.TypeText($t.Split(":")[1])
        $Selection.TypeParagraph()
    }
    $Selection.TypeParagraph()

    # 3. DEFINICIÓN DE ENDPOINTS API
    Set-Style "Segoe UI Semibold" 18 $true $Primary
    $Selection.TypeText("3. CATÁLOGO DE ENDPOINTS API REST")
    $Selection.TypeParagraph()
    
    $Endpoints = @(
        "POST /api/Auth/login: Autenticación. Payload: {Email, Password/Pin, Latitud, Longitud, IpPublica}. Retorna: JWT Token + User Info.",
        "POST /api/Auth/biometric-login: Autenticación rápida. Payload: {Email, BiometricToken, Latitud, Longitud}. Retorna: JWT Token.",
        "GET /api/Registros/{id}: Obtiene histórico. Parámetros: from (date), to (date), lang (string).",
        "POST /api/Registros: Firma de jornada. Payload: {UsuarioId, EmpresaId, Tipo, FechaHora, Latitud, Longitud, MotivoId}.",
        "PUT /api/Usuario/{id}: Actualización de perfil administrativo. Requiere Rol: ADMIN.",
        "POST /api/Usuario/NewUsuario: Creación de nuevo empleado con asignación de empresa e idioma."
    )
    foreach($e in $Endpoints) {
        $Selection.Range.ListFormat.ApplyBulletDefault()
        $Selection.TypeText($e)
        $Selection.TypeParagraph()
    }
    $Selection.Range.ListFormat.RemoveNumbers()
    $Selection.TypeParagraph()

    # 4. STACK TECNOLÓGICO FRONTEND
    Set-Style "Segoe UI Semibold" 18 $true $Primary
    $Selection.TypeText("4. STACK TECNOLÓGICO DETALLADO: FRONTEND")
    $Selection.TypeParagraph()
    $Selection.TypeText("Dependencias de Núcleo:")
    $Selection.TypeParagraph()
    $Selection.Range.ListFormat.ApplyBulletDefault()
    $Selection.TypeText("Vue.js 3.2.37 (Composition API)")
    $Selection.TypeParagraph()
    $Selection.TypeText("Vite 7.1.7 (Next Generation Tooling)")
    $Selection.TypeParagraph()
    $Selection.TypeText("Pinia 3.0.3 (Store management)")
    $Selection.TypeParagraph()
    $Selection.TypeText("Tailwind CSS 3.1.8 (Utility styles)")
    $Selection.TypeParagraph()
    $Selection.TypeText("Capacitor 7.4.4 (Cross-platform bridge)")
    $Selection.TypeParagraph()
    $Selection.Range.ListFormat.RemoveNumbers()
    $Selection.TypeParagraph()

    # 5. ECOSISTEMA MOBILE
    Set-Style "Segoe UI Semibold" 18 $true $Primary
    $Selection.TypeText("5. ECOSISTEMA MOBILE (KMP & COMPOSE)")
    $Selection.TypeParagraph()
    $Selection.TypeText("Módulo Shared (CommonMain): Lógica compartida, networking y modelos asíncronos.")
    $Selection.TypeParagraph()
    $Selection.TypeText("Componentes UI: Visualización unificada de marcajes y calendarios mediante Compose Multiplatform.")
    $Selection.TypeParagraph()

    # GUARDADO FINAL
    $Desktop = [Environment]::GetFolderPath("Desktop")
    $Path = [IO.Path]::Combine($Desktop, "Especificacion_Tecnica_Milimetrica_TempHora.docx")
    
    [string]$final = $Path
    $Doc.SaveAs([ref]$final, [ref]12)
    $Doc.Close()
    $Word.Quit()

    Write-Host "SUCCESS: Especificación milimétrica generada correctamente."
} catch {
    if ($Word) { $Word.Quit() }
    Write-Host "ERROR: $($_.Exception.Message)"
    exit 1
}
