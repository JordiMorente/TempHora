@echo off
setlocal

:: --- CONFIGURACIÓN ---
set "DB_NAME=TEMPHORA"
set "DB_USER=root"
set "DB_PASS=Siemens1"
set "MYSQL_BIN_PATH=C:\Program Files\MySQL\MySQL Server 8.0\bin"
:: --- FIN CONFIGURACIÓN ---

:: Crear la carpeta de copias si no existe
if not exist "backups" mkdir "backups"

:: Obtener fecha y hora de forma robusta mediante PowerShell
for /f "tokens=*" %%a in ('powershell -NoProfile -Command "Get-Date -Format 'yyyyMMdd_HHmm'"') do set DATETIME=%%a
set "FILE_NAME=backups\backup_%DB_NAME%_%DATETIME%.sql"

echo Iniciando copia de seguridad de la base de datos %DB_NAME%...
echo Generando: %FILE_NAME%

:: Ejecutar mysqldump
if exist "%MYSQL_BIN_PATH%\mysqldump.exe" (
    "%MYSQL_BIN_PATH%\mysqldump.exe" -u %DB_USER% -p%DB_PASS% %DB_NAME% > %FILE_NAME%
) else (
    echo [AVISO] La ruta especificada para MySQL no es correcta. Intentando usar comando directo...
    mysqldump -u %DB_USER% -p%DB_PASS% %DB_NAME% > %FILE_NAME%
)

if %ERRORLEVEL% equ 0 (
    echo.
    echo [OK] Copia de seguridad finalizada con exito.
    echo Guardada en: %FILE_NAME%
) else (
    echo.
    echo [ERROR] Se ha producido un error durante el volcado. 
    echo Verifica que el servicio MySQL este activo y las credenciales sean correctas.
)

pause
