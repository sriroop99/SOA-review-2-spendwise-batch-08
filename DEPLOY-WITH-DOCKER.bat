@echo off
title SpendWise PS033 - Docker Deployment Manager
color 0B
echo ===============================================================================
echo   SpendWise PS033 - Docker Deployment Manager
echo   Course: 24SDCS03R - SOA Programming and Microservices (Review 2)
echo ===============================================================================
echo.

set "DOCKER_DIR=C:\Users\HP\AppData\Local\Programs\DockerDesktop\resources\bin"
set "DOCKER_EXE=%DOCKER_DIR%\docker.exe"
set "COMPOSE_EXE=%DOCKER_DIR%\docker-compose.exe"
set "PATH=%DOCKER_DIR%;%PATH%"

echo [*] Checking Docker Installation...
if not exist "%DOCKER_EXE%" (
    echo [ERROR] docker.exe not found at %DOCKER_EXE%
    pause
    exit /b
)

"%DOCKER_EXE%" --version
"%COMPOSE_EXE%" --version
echo.

echo ===============================================================================
echo   DOCKER DEPLOYMENT OPTIONS:
echo   1. View Running Containers (docker ps)
echo   2. Start Review 2 Full Stack (docker-compose up -d)
echo   3. Stop Containers (docker-compose down)
echo   4. View Container Logs (docker-compose logs -f)
echo ===============================================================================
echo.
set /p choice="Enter choice (1-4, or press Enter for status): "

if "%choice%"=="1" goto view_ps
if "%choice%"=="2" goto start_compose
if "%choice%"=="3" goto stop_compose
if "%choice%"=="4" goto view_logs

:view_ps
echo.
echo [*] Running Containers:
"%DOCKER_EXE%" ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
goto done

:start_compose
echo.
echo [*] Building and Starting Docker Compose Deployment (Multi-Instance with Nginx / PostgreSQL)...
cd /d "D:\review 2 soa"
"%COMPOSE_EXE%" up -d --build
echo.
echo ===============================================================================
echo [SUCCESS] Docker Compose command issued!
echo Check your Docker Desktop window - containers will appear there shortly.
echo ===============================================================================
goto done

:stop_compose
echo.
echo [*] Stopping all containers...
cd /d "D:\review 2 soa"
"%COMPOSE_EXE%" down
echo [SUCCESS] Containers stopped.
goto done

:view_logs
echo.
echo [*] Streaming Docker logs (Press Ctrl+C to stop)...
cd /d "D:\review 2 soa"
"%COMPOSE_EXE%" logs -f
goto done

:done
echo.
pause
