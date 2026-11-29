@echo off
title SpendWise - Previous Review 2 Project (Node.js + React)
color 0A
echo =========================================================================
echo   SpendWise - Corporate Financial Expense Analytics (Review 2 Project)
echo   Starting Node.js Microservices + React Frontend...
echo =========================================================================
echo.

cd /d "D:\review 2 soa"

echo [1/2] Launching Backend Microservices (Gateway 5000, Load Balancer 8080, Eureka 8761)...
start "SpendWise Backend Services" cmd /k "color 0B && title SpendWise Backend Services && npm run dev"

echo Waiting 5 seconds for backend services to initialize...
timeout /t 5 /nobreak >nul

echo [2/2] Launching React Frontend (Port 3000)...
start "SpendWise React Frontend" cmd /k "color 0D && title SpendWise React Frontend && npm run frontend"

echo.
echo =========================================================================
echo   [SUCCESS] Both Backend & Frontend are running!
echo.
echo   - React Web App:   http://localhost:3000
echo   - API Gateway:     http://localhost:5000
echo   - Load Balancer:   http://localhost:8080
echo   - Eureka Registry: http://localhost:8761
echo =========================================================================
echo.
timeout /t 3 >nul
start http://localhost:3000
echo.
pause
