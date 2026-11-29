@echo off
title SpendWise PS033 - All Microservices Launcher
color 0B
echo =========================================================================
echo   SpendWise PS033 - Corporate Financial Expense Analytics
echo   Hackathon Review 1: Spring Cloud Microservices Master Launcher
echo =========================================================================
echo.

:: 1. Ensure PostgreSQL is Running
echo [*] Checking PostgreSQL status on port 5432...
powershell -NoProfile -Command "$conn = Test-NetConnection -ComputerName localhost -Port 5432 -WarningAction SilentlyContinue; if (!$conn.TcpTestSucceeded) { Write-Host 'Starting PostgreSQL 17 Windows Service...'; Start-Process cmd -ArgumentList '/c net start postgresql-x64-17' -Verb RunAs -Wait }"

:: 2. Set Maven Path to verified local distribution
set "MAVEN_BIN=C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.16\0daed3be3ebd1c706f0e69e8b07c6b73f5cc4ea3dfce72a8d0ec2e849ca2ddb0\bin"
set "PATH=%MAVEN_BIN%;%PATH%"

cd /d "D:\review 2 soa\PS033"

echo.
echo [1/6] Launching Eureka Service Registry (Port 8761)...
start "1 - Eureka Registry [8761]" cmd /k "cd /d D:\review 2 soa\PS033\eurekaserver && color 0E && title Eureka Server (8761) && set PATH=%MAVEN_BIN%;%%PATH%% && mvn spring-boot:run"
echo     Waiting 12 seconds for Eureka to initialize...
timeout /t 12 /nobreak >nul

echo [2/6] Launching Auth Service (Port 8081)...
start "2 - Auth Service [8081]" cmd /k "cd /d D:\review 2 soa\PS033\authservice && color 0A && title Auth Service (8081) && set PATH=%MAVEN_BIN%;%%PATH%% && mvn spring-boot:run"
echo     Waiting 8 seconds...
timeout /t 8 /nobreak >nul

echo [3/6] Launching Category Service (Port 8083)...
start "3 - Category Service [8083]" cmd /k "cd /d D:\review 2 soa\PS033\categoryservice && color 0B && title Category Service (8083) && set PATH=%MAVEN_BIN%;%%PATH%% && mvn spring-boot:run"
echo     Waiting 6 seconds...
timeout /t 6 /nobreak >nul

echo [4/6] Launching Expense Service (Port 8082)...
start "4 - Expense Service [8082]" cmd /k "cd /d D:\review 2 soa\PS033\expenseservice && color 0D && title Expense Service (8082) && set PATH=%MAVEN_BIN%;%%PATH%% && mvn spring-boot:run"
echo     Waiting 6 seconds...
timeout /t 6 /nobreak >nul

echo [5/6] Launching Report Service (Port 8084)...
start "5 - Report Service [8084]" cmd /k "cd /d D:\review 2 soa\PS033\reportservice && color 09 && title Report Service (8084) && set PATH=%MAVEN_BIN%;%%PATH%% && mvn spring-boot:run"
echo     Waiting 6 seconds...
timeout /t 6 /nobreak >nul

echo [6/6] Launching Spring Cloud API Gateway (Port 8080)...
start "6 - API Gateway [8080]" cmd /k "cd /d D:\review 2 soa\PS033\apigateway && color 0F && title API Gateway (8080) && set PATH=%MAVEN_BIN%;%%PATH%% && mvn spring-boot:run"

echo.
echo =========================================================================
echo  [SUCCESS] All 6 Microservices are launching in their own CMD windows!
echo.
echo  *** CRITICAL INSTRUCTION ***
echo  Keep all 6 CMD windows open (you may minimize them).
echo  If you close a window, that microservice will stop!
echo.
echo  - Eureka Dashboard: http://localhost:8761
echo  - API Gateway:      http://localhost:8080
echo =========================================================================
echo.
echo Opening SpendWise Portal in your browser...
start "" "D:\review 2 soa\frontend-ps033\index.html"
echo.
pause
