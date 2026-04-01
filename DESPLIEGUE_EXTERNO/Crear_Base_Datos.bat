@echo off
echo.
echo ===========================================
echo Creando Base de Datos TEMPHORA en MySQL...
echo ===========================================
echo.

:: El comando solicitara la contrasena de root de MySQL
mysql -u root -p < "C:\Install\DESPLIEGUE_EXTERNO\createdb.sql"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo [OK] Base de datos creada con exito.
) else (
    echo.
    echo [ERROR] Hubo un problema al crear la base de datos.
    echo Asegurate de tener MySQL instalado y en el PATH del sistema.
)

echo.
pause
