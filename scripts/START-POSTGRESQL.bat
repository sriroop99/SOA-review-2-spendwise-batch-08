@echo off
title SpendWise PS033 - PostgreSQL Service Starter
echo =========================================================================
echo   Starting PostgreSQL 17 Service (Port 5432)...
echo =========================================================================
powershell -Command "Start-Process cmd -ArgumentList '/c net start postgresql-x64-17' -Verb RunAs -Wait"
echo.
powershell -NoProfile -Command "$c = Test-NetConnection -ComputerName localhost -Port 5432 -WarningAction SilentlyContinue; if ($c.TcpTestSucceeded) { Write-Host 'SUCCESS: PostgreSQL 17 is running on port 5432!' -ForegroundColor Green } else { Write-Host 'Could not reach port 5432. Please open Services and start postgresql-x64-17.' -ForegroundColor Red }"
echo.
pause
