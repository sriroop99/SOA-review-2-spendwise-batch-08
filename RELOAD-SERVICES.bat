@echo off
title SpendWise PS033 - Clean Service Restart
color 0C
echo ===============================================================================
echo   Stopping Old Java Microservice Processes Running Old Code...
echo ===============================================================================
echo.

taskkill /F /IM java.exe 2>nul
echo [*] Stale Java processes stopped.
timeout /t 2 >nul

echo.
echo ===============================================================================
echo   Starting Microservices with NEW Security Configuration...
echo ===============================================================================
echo.

cd /d "D:\review 2 soa"
call "START-TODAY-SPRING-PROJECT.bat"
