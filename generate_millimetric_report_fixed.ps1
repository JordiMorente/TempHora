# Definicion de caracteres especiales para evitar errores de codificacion en el parser de PowerShell
$o_til = [char]0x00F3 # ó
$e_til = [char]0x00E9 # é
$i_til = [char]0x00ED # í
$a_til = [char]0x00E1 # á
$u_til = [char]0x00FA # ú
$n_ene = [char]0x00F1 # ñ
$O_TIL = [char]0x00D3 # Ó
$E_TIL = [char]0x00C9 # É

try {
    $Word = New-Object -ComObject Word.Application
    $Word.Visible = $false
    $Doc = $Word.Documents.Add()
    $Selection = $Word.Selection

    function Add-H1($text) {
        $Selection.Font.Name = "Segoe UI Semibold"
        $Selection.Font.Size = 24
        $Selection.Font.Color = 2962496
        $Selection.Font.Bold = $true
        $Selection.TypeText($text)
        $Selection.TypeParagraph()
    }
    function Add-P($text) {
        $Selection.Font.Name = "Segoe UI"
        $Selection.Font.Size = 11
        $Selection.Font.Color = 0
        $Selection.Font.Bold = $false
        $Selection.TypeText($text)
        $Selection.TypeParagraph()
    }

    # Titulo Principal
    $titulo = "ESPECIFICACI" + $O_TIL + "N T" + $E_TIL + "CNICA MILIM" + $E_TIL + "TRICA - PROYECTO TEMPHORA"
    Add-H1 $titulo

    $subtitulo = "Documentaci" + $o_til + "n del Sistema Integral de Control Horario y Gesti" + $o_til + "n Laboral"
    Add-P $subtitulo
    $Selection.TypeParagraph()

    # Seccion 1
    $sec1 = "1. ARQUITECTURA GLOBAL DEL SISTEMA"
    Add-H1 $sec1
    $desc1 = "El ecosistema TempHora se basa en una arquitectura de servicios desacoplados que interact" + $u_til + "an mediante una API RESTful protegida por JWT. El sistema se divide en tres capas principales:"
    Add-P $desc1
    
    $Selection.Range.ListFormat.ApplyBulletDefault()
    $Selection.TypeText("Capa de Datos: SQL Server gestionado mediante Entity Framework Core 9.0.")
    $Selection.TypeParagraph()
    $Selection.TypeText("Capa de L" + $o_til + "gica (Backend): Servidor ASP.NET Core 9.0 (C# 13).")
    $Selection.TypeParagraph()
    $Selection.TypeText("Capa de Cliente (Frontend/Mobile): Vue.js 3 y Aplicaciones Nativas.")
    $Selection.TypeParagraph()
    $Selection.Range.ListFormat.RemoveNumbers()
    $Selection.TypeParagraph()

    # Seccion 2
    $sec2 = "2. DISE" + $N_ENE + "O F" + $I_TIL + "SICO DE BASE DE DATOS"
    Add-H1 $sec2
    Add-P ("Especificaci" + $o_til + "n detallada de las tablas y campos:")
    Add-P "USERS: Id, Username, Email, PasswordHash, Pin, Role, EmpresaId, Language, IsNotActive."
    Add-P "REGISTROS: Id, Tipo, FechaHoraOriginal, FechaHoraModificada, Latitud, Longitud, EmpresaId, UsuarioId, MotivoId. Las listas se sirven por empresa, usuario y fecha."
    $Selection.TypeParagraph()

    # Seccion 3
    $sec3 = "3. CAT" + $A_TIL + "LOGO DE ENDPOINTS API"
    Add-H1 $sec3
    $Selection.Range.ListFormat.ApplyBulletDefault()
    $Selection.TypeText("POST /api/Auth/login: Autenticaci" + $o_til + "n de usuarios.")
    $Selection.TypeParagraph()
    $Selection.TypeText("POST /api/Registros: Firma de jornada laboral.")
    $Selection.TypeParagraph()
    $Selection.TypeText("GET /api/Usuario: Gesti" + $o_til + "n de perfiles administrativos.")
    $Selection.TypeParagraph()
    $Selection.Range.ListFormat.RemoveNumbers()

    # Guardado
    $Desktop = [Environment]::GetFolderPath("Desktop")
    $Path = [IO.Path]::Combine($Desktop, "Especificacion_Tecnica_Milimetrica_TempHora_Fixed.docx")
    
    [string]$final = $Path
    $Doc.SaveAs([ref]$final, [ref]12)
    $Doc.Close()
    $Word.Quit()

    Write-Host "SUCCESS: Informe generado correctamente con acentos."
} catch {
    if ($Word) { $Word.Quit() }
    Write-Host "ERROR: $($_.Exception.Message)"
    exit 1
}
