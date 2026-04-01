@echo off
echo ============================================
echo   INSTALACION Y ACTUALIZACION DE TEMPHORA
echo ============================================

:: Paso 1: Descargar las ultimas versiones
echo [1/3] Descargando las ultimas imagenes de Docker Hub...
docker compose pull
if %ERRORLEVEL% neq 0 (
    echo [ERROR] No se pudieron descargar las imagenes. Revisa tu conexion o si el repositorio es privado.
    pause
    exit /b %ERRORLEVEL%
)

:: Paso 2: Limpiar contenedores viejos
echo [2/3] Limpiando contenedores anteriores...
docker compose down

:: Paso 3: Arrancar el sistema
echo [3/3] Iniciando los servicios en segundo plano...
docker compose up -d
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Hubo un problema al iniciar los contenedores.
    pause
    exit /b %ERRORLEVEL%
)

echo ============================================
echo   SISTEMA INSTALADO Y EN EJECUCION
echo   Frontend (WEB): https://localhost
echo   Backend  (API): https://localhost:5001
echo ============================================
pause
