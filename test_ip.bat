@echo off
setlocal
for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr "IPv4" ^| findstr "192.168. 10. 172."') do (
    set IP=%%a
    goto :ip_found
)
:ip_found
set IP=%IP: =%
echo IP FOUND: %IP%
