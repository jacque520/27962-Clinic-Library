@echo off
setlocal
cd /d "%~dp0"

powershell.exe -NoProfile -Command "try { $response = Invoke-WebRequest -UseBasicParsing 'http://127.0.0.1:8081/api/offices/all' -TimeoutSec 3; if ($response.StatusCode -eq 200 -and $response.Content.TrimStart().StartsWith('[')) { exit 0 } } catch {}; exit 1"
if not errorlevel 1 (
    echo Clinic is already running at http://127.0.0.1:8081.
    exit /b 0
)

where mvn.cmd >nul 2>&1
if not errorlevel 1 (
    call mvn.cmd spring-boot:run
) else (
    call mvnw.cmd spring-boot:run
)
exit /b %errorlevel%
