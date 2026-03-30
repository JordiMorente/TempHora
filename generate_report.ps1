try {
    $Word = New-Object -ComObject Word.Application
    $Word.Visible = $false
    $Doc = $Word.Documents.Add()
    $Selection = $Word.Selection

    # WdBuiltinStyle constants (Locale-independent)
    $wdStyleHeading1 = -2
    $wdStyleHeading2 = -3
    $wdStyleNormal = -1

    # Helper for adding text
    function Add-Header($text, $level) {
        if ($level -eq 1) { $Selection.Style = $wdStyleHeading1 }
        elseif ($level -eq 2) { $Selection.Style = $wdStyleHeading2 }
        $Selection.TypeText($text)
        $Selection.TypeParagraph()
    }

    function Add-Body($text) {
        $Selection.Style = $wdStyleNormal
        $Selection.TypeText($text)
        $Selection.TypeParagraph()
    }

    function Add-Item($text) {
        $Selection.Style = $wdStyleNormal
        $Selection.Range.ListFormat.ApplyBulletDefault()
        $Selection.TypeText($text)
        $Selection.TypeParagraph()
        $Selection.Range.ListFormat.RemoveNumbers()
    }

    # --- Document Content ---
    Add-Header "Informe de Arquitectura y Tecnologías - Proyecto TempHora" 1
    Add-Body "Este documento detalla la arquitectura, frameworks y librerías utilizadas en los distintos componentes del proyecto TempHora (Backend, Frontend y Aplicaciones Móviles)."

    Add-Header "1. Backend (BACK)" 2
    Add-Item "Framework Principal: .NET 9.0 (ASP.NET Core Web API)."
    Add-Item "ORM / Base de Datos: Entity Framework Core 9.0 (SQL Server). Las listas de registros se organizan por empresa, usuario y fecha."
    Add-Item "Autenticación: JWT (Microsoft.AspNetCore.Authentication.JwtBearer)."
    Add-Item "Documentación: Swagger / OpenAPI via Swashbuckle."

    Add-Header "2. Frontend (FRONT)" 2
    Add-Item "Framework: Vue.js 3 (Composition API)."
    Add-Item "Build Tool: Vite 7."
    Add-Item "Estado: Pinia y Vuex."
    Add-Item "Estilos: Tailwind CSS 3."
    Add-Item "Mobile (Híbrido): Capacitor 7."

    Add-Header "3. Aplicaciones Móviles Nativas (MOBILE)" 2
    Add-Item "Arquitectura: Kotlin Multiplatform (KMP)."
    Add-Item "UI: Compose Multiplatform."
    Add-Item "Networking: Ktor Client."

    Add-Header "Conclusión" 2
    Add-Body "El proyecto TempHora posee una arquitectura full-stack moderna basada en .NET 9 con clientes Vue 3 y aplicaciones nativas Kotlin Multiplatform."

    # Finalize and Save
    $DesktopPath = [Environment]::GetFolderPath("Desktop")
    $SavePath = "$DesktopPath\Informe_TempHora.docx"
    
    # Try SaveAs with explicit file format 12 (wdFormatXMLDocument)
    # Using [ref] with a string variable initialized outside can avoid PSObject wrapper issues.
    [string]$path = $SavePath
    $Doc.SaveAs([ref]$path, [ref]12)
    
    $Doc.Close()
    $Word.Quit()
    
    Write-Host "SUCCESS: El documento se ha generado correctamente en: $SavePath"
} catch {
    if ($Word) { $Word.Quit() }
    Write-Host "ERROR: Fallo al generar el documento. Detalle: $($_.Exception.Message)"
    exit 1
}
