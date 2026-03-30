@echo off
echo ======================================================
echo   INSTALACION Y ACTUALIZACION DE TEMPHORA (LINUX)
echo ======================================================

:: Paso 1: Login
echo [1/4] Comprobando inicio de sesion en Docker...
docker login

:: Paso 2: Descargar las ultimas versiones Linux
echo [2/4] Descargando las ultimas imagenes LINUX de Docker Hub...
docker compose -f docker-compose-linux.yml pull
if %ERRORLEVEL% neq 0 (
    echo [ERROR] No se pudieron descargar las imagenes linux.
    pause
    exit /b %ERRORLEVEL%
)

:: Paso 3: Limpiar contenedores viejos
echo [3/4] Limpiando contenedores anteriores...
docker compose -f docker-compose-linux.yml down

:: Paso 4: Arrancar el sistema Linux
echo [4/4] Iniciando los servicios Linux en segundo plano...
docker compose -f docker-compose-linux.yml up -d
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Hubo un problema al iniciar los contenedores linux.
    pause
    exit /b %ERRORLEVEL%
)

echo ======================================================
echo   SISTEMA LINUX INSTALADO Y EN EJECUCION
echo   Frontend (WEB): https://temphora.net
echo   Backend  (API): https://temphora.net:5001
echo ======================================================
pause
