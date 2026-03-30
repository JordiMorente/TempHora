@echo off
set USERNAME=jmorente
echo [INFO] Iniciando proceso de subida a Docker Hub para el usuario: %USERNAME%

:: Paso 1: Login (Opcional si ya estas logueado, pero es mejor incluirlo)
echo [1/4] Comprobando inicio de sesion en Docker...
docker login

:: Paso 2: Construir imagenes
echo [2/4] Construyendo imagen de Frontend...
docker build -t %USERNAME%/temphora-frontend ./FRONT/temphora
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Error construyendo la imagen frontend
    pause
    exit /b %ERRORLEVEL%
)

echo [2/4] Construyendo imagen de Backend...
docker build -t %USERNAME%/temphora-backend ./BACK/JwtAuth
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Error construyendo la imagen backend
    pause
    exit /b %ERRORLEVEL%
)

:: Paso 3: Subir imagenes
echo [3/4] Subiendo imagen de Frontend a Docker Hub...
docker push %USERNAME%/temphora-frontend
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Error subiendo la imagen frontend
    pause
    exit /b %ERRORLEVEL%
)

echo [3/4] Subiendo imagen de Backend a Docker Hub...
docker push %USERNAME%/temphora-backend
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Error subiendo la imagen backend
    pause
    exit /b %ERRORLEVEL%
)

:: Fin
echo [4/4] Proceso finalizado con exito.
pause
