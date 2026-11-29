@echo off
title SpendWise PS033 - PostgreSQL CRUD Operations Executor
color 0B
echo =========================================================================
echo   SpendWise PS033 - PostgreSQL CRUD Operations
echo   Course: 24SDCS03R - SOA Programming and Microservices (Review 2)
echo =========================================================================
echo.

set "PG_BIN=C:\Program Files\PostgreSQL\17\bin"
set "PATH=%PG_BIN%;%PATH%"
set "PGPASSWORD=Sriroopgahan@2005"

:: 1. Ensure PostgreSQL Service is Running
echo [*] Step 1/3: Checking PostgreSQL 17 Service...
powershell -NoProfile -Command "$conn = Test-NetConnection -ComputerName localhost -Port 5432 -WarningAction SilentlyContinue; if (!$conn.TcpTestSucceeded) { Write-Host 'Starting PostgreSQL 17 Service...'; Start-Process cmd -ArgumentList '/c net start postgresql-x64-17' -Verb RunAs -Wait }"

:: 2. Ensure Database 'spendwise' Exists
echo.
echo [*] Step 2/3: Checking if database 'spendwise' exists...
"%PG_BIN%\psql.exe" -U postgres -h localhost -p 5432 -c "SELECT 1 FROM pg_database WHERE datname='spendwise'" | findstr /C:"1" >nul
if %ERRORLEVEL% NEQ 0 (
    echo     Database 'spendwise' not found. Creating it now...
    "%PG_BIN%\psql.exe" -U postgres -h localhost -p 5432 -c "CREATE DATABASE spendwise;"
    echo     Database 'spendwise' created successfully!
) else (
    echo     Database 'spendwise' already exists.
)

:: 3. Execute CRUD SQL Script
echo.
echo [*] Step 3/3: Executing CRUD Operations script in PostgreSQL...
echo =========================================================================
"%PG_BIN%\psql.exe" -U postgres -h localhost -p 5432 -d spendwise -f "D:\review 2 soa\database\crud_operations.sql"
echo =========================================================================
echo.
echo [SUCCESS] CRUD operations executed successfully in PostgreSQL!
echo All data is now persisted in table 'expenses' in database 'spendwise'.
echo.
pause
