$o_til = [char]0x00F3
$e_til = [char]0x00E9

try {
    $Word = New-Object -ComObject Word.Application
    $Word.Visible = $false
    $Doc = $Word.Documents.Add()
    $Selection = $Word.Selection

    $Selection.Font.Name = "Segoe UI Semibold"
    $Selection.Font.Size = 24
    $Selection.Font.Color = 2962496
    $Selection.TypeText(("Arquitecturas y Tecnolog" + [char]0x00ED + "as TempHora"))
    $Selection.TypeParagraph()

    $Selection.Font.Name = "Segoe UI"
    $Selection.Font.Size = 11
    $Selection.Font.Color = 0
    $Selection.TypeText(("Breve resumen detallado con acentos y tildes corregidos: Tecnolog" + [char]0x00ED + "a, Gesti" + [char]0x00F3 + "n, Log" + [char]0x00ED + "stica."))
    $Selection.TypeParagraph()

    # Guardado
    $dt = [Environment]::GetFolderPath("Desktop")
    $sp = [IO.Path]::Combine($dt, "Informe_TempHora_Fixed.docx")
    
    [string]$final = $sp
    $Doc.SaveAs([ref]$final, [ref]12)
    $Doc.Close()
    $Word.Quit()

    Write-Host "SUCCESS: Informe simple corregido."
} catch {
    if ($Word) { $Word.Quit() }
    exit 1
}
