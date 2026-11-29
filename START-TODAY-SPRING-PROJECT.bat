@echo off
title SpendWise PS033 - Spring Boot Microservices Launcher
color 0B
echo =========================================================================
echo   SpendWise PS033 - Corporate Financial Expense Analytics
echo   Hackathon Review 1 & 2: Spring Cloud Microservices
echo =========================================================================
echo.

:: 1. Ensure PostgreSQL 17 is Running on Port 5432
echo [*] Step 1/3: Checking PostgreSQL on port 5432...
powershell -NoProfile -Command "$conn = Test-NetConnection -ComputerName localhost -Port 5432 -WarningAction SilentlyContinue; if (!$conn.TcpTestSucceeded) { Write-Host 'Requesting permission to start PostgreSQL 17 service...'; Start-Process cmd -ArgumentList '/c net start postgresql-x64-17' -Verb RunAs -Wait }"

:: 2. Set Verified JDK 17 & Maven Paths
set "JAVA_HOME=C:\Program Files\Java\jdk-17"
set "MAVEN_BIN=C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.16\0daed3be3ebd1c706f0e69e8b07c6b73f5cc4ea3dfce72a8d0ec2e849ca2ddb0\bin"
set "PATH=%JAVA_HOME%\bin;%MAVEN_BIN%;%PATH%"

cd /d "D:\review 2 soa\PS033"

echo [*] Step 2/3: Launching all Microservice Nodes in separate windows...
echo.

echo   [1/7] Starting Eureka Service Registry (Port 8761)...
start "1 - Eureka Registry [8761]" cmd /k "color 0E && title Eureka Server (8761) && set JAVA_HOME=C:\Program Files\Java\jdk-17&& set PATH=C:\Program Files\Java\jdk-17\bin;%MAVEN_BIN%;%%PATH%% && cd /d D:\review 2 soa\PS033\eurekaserver && mvn spring-boot:run"
echo         Waiting 10 seconds for Eureka to initialize...
timeout /t 10 /nobreak >nul

echo   [2/7] Starting Auth Service (Port 8081)...
start "2 - Auth Service [8081]" cmd /k "color 0A && title Auth Service (8081) && set JAVA_HOME=C:\Program Files\Java\jdk-17&& set PATH=C:\Program Files\Java\jdk-17\bin;%MAVEN_BIN%;%%PATH%% && cd /d D:\review 2 soa\PS033\authservice && mvn spring-boot:run"
echo         Waiting 5 seconds...
timeout /t 5 /nobreak >nul

echo   [3/7] Starting Category Service (Port 8083)...
start "3 - Category Service [8083]" cmd /k "color 0B && title Category Service (8083) && set JAVA_HOME=C:\Program Files\Java\jdk-17&& set PATH=C:\Program Files\Java\jdk-17\bin;%MAVEN_BIN%;%%PATH%% && cd /d D:\review 2 soa\PS033\categoryservice && mvn spring-boot:run"
echo         Waiting 5 seconds...
timeout /t 5 /nobreak >nul

echo   [4/7] Starting Expense Service - Node 1 (Port 8082)...
start "4A - Expense Service Node 1 [8082]" cmd /k "color 0D && title Expense Service Node 1 (8082) && set JAVA_HOME=C:\Program Files\Java\jdk-17&& set PATH=C:\Program Files\Java\jdk-17\bin;%MAVEN_BIN%;%%PATH%% && cd /d D:\review 2 soa\PS033\expenseservice && mvn spring-boot:run"
echo         Waiting 5 seconds...
timeout /t 5 /nobreak >nul

echo   [5/7] Starting Expense Service - Node 2 (Port 8085 for Load Balancing)...
start "4B - Expense Service Node 2 [8085]" cmd /k "color 05 && title Expense Service Node 2 (8085) && set JAVA_HOME=C:\Program Files\Java\jdk-17&& set PATH=C:\Program Files\Java\jdk-17\bin;%MAVEN_BIN%;%%PATH%% && cd /d D:\review 2 soa\PS033\expenseservice && mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8085"
echo         Waiting 5 seconds...
timeout /t 5 /nobreak >nul

echo   [6/7] Starting Report Service (Port 8084)...
start "5 - Report Service [8084]" cmd /k "color 09 && title Report Service (8084) && set JAVA_HOME=C:\Program Files\Java\jdk-17&& set PATH=C:\Program Files\Java\jdk-17\bin;%MAVEN_BIN%;%%PATH%% && cd /d D:\review 2 soa\PS033\reportservice && mvn spring-boot:run"
echo         Waiting 5 seconds...
timeout /t 5 /nobreak >nul

echo   [7/7] Starting Spring Cloud API Gateway (Port 8080)...
start "6 - API Gateway [8080]" cmd /k "color 0F && title API Gateway (8080) && set JAVA_HOME=C:\Program Files\Java\jdk-17&& set PATH=C:\Program Files\Java\jdk-17\bin;%MAVEN_BIN%;%%PATH%% && cd /d D:\review 2 soa\PS033\apigateway && mvn spring-boot:run"

echo.
echo =========================================================================
echo   [*] Waiting for API Gateway to come online on port 8080...
echo =========================================================================

powershell -NoProfile -Command "$ready = $false; for ($i=0; $i -lt 30; $i++) { $tcp = New-Object System.Net.Sockets.TcpClient; try { $tcp.Connect('127.0.0.1', 8080); $ready = $true; $tcp.Close(); break } catch { Start-Sleep -Seconds 2 } }; if ($ready) { Write-Host '`n[SUCCESS] API Gateway is ONLINE and accepting requests on http://localhost:8080!' -ForegroundColor Green } else { Write-Host '`n[NOTICE] API Gateway is still initializing in its window. Please wait a few seconds.' -ForegroundColor Yellow }"

echo.
echo =========================================================================
echo   [SUCCESS] All Microservices are running in their own windows!
echo.
echo   *** IMPORTANT: KEEP ALL CMD WINDOWS OPEN (MINIMIZE THEM) ***
echo.
echo   - Eureka Dashboard:       http://localhost:8761
echo   - API Gateway:            http://localhost:8080
echo   - Expense Node 1:         http://localhost:8082
echo   - Expense Node 2 (LB):    http://localhost:8085
echo =========================================================================
echo.
echo [*] Step 3/3: Opening SpendWise Web Portal in your browser...
timeout /t 3 >nul
start "" "D:\review 2 soa\frontend-ps033\index.html"
echo.
pause
