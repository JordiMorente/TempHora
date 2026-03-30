# Codigos de caracteres especiales
$o_til = [char]0x00F3
$e_til = [char]0x00E9
$i_til = [char]0x00ED
$a_til = [char]0x00E1
$n_ene = [char]0x00F1
$O_TIL = [char]0x00D3
$E_TIL = [char]0x00C9
$I_TIL = [char]0x00CD

try {
    $Word = New-Object -ComObject Word.Application
    $Word.Visible = $false
    $Doc = $Word.Documents.Add()
    $Selection = $Word.Selection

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
    function Add-P($text) {
        $Selection.Font.Name = "Segoe UI"
        $Selection.Font.Size = 11
        $Selection.Font.Color = 0
        $Selection.TypeText($text)
        $Selection.TypeParagraph()
    }

    # Título Total
    Add-H1 ("INFORME TECNOL" + $O_TIL + "GICO TOTAL: PROYECTO TEMPHORA")
    Add-P ("Este informe detalla la infraestructura, base de datos, endpoints y pantallas de tecnolog" + $i_til + "a.")

    # Backend
    Add-H2 ("1. BACKEND: .NET 9 CORE & WEB API")
    Add-P ("Arquitectura s" + $o_til + "lida basada en ASP.NET y Entity Framework Core 9.")
    Add-P ("Tablas representativas: USERS (Usuarios), REGISTROS (Marcajes por empresa, usuario y fecha), EMPRESAS y MOTIVOS.")

    # Frontend
    Add-H2 ("2. FRONTEND: VUE 3 & VITE")
    Add-P ("Interfaz reactiva con gesti" + $o_til + "n de estado mediante Pinia y estilizaci" + $o_til + "n con Tailwind CSS.")

    # Mobile
    Add-H2 ("3. MOBILE: KOTLIN MULTIPLATFORM")
    Add-P ("L" + $o_til + "gica de negocio compartida y UI nativa con Compose Multiplatform.")

    # Guardado
    $Desktop = [Environment]::GetFolderPath("Desktop")
    $Path = [IO.Path]::Combine($Desktop, "Informe_Tecnologico_TOTAL_TempHora_Fixed.docx")
    
    [string]$final = $Path
    $Doc.SaveAs([ref]$final, [ref]12)
    $Doc.Close()
    $Word.Quit()

    Write-Host "SUCCESS: Informe total generado con acentos corregidos."
} catch {
    if ($Word) { $Word.Quit() }
    Write-Host "ERROR: $($_.Exception.Message)"
    exit 1
}
