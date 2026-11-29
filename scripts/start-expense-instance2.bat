@echo off
title SpendWise - Expense Service (Instance 2 on Port 8085)
color 0D
echo =========================================================================
echo   Starting Expense Service Instance #2 (Port 8085)
echo   Connects to Shared PostgreSQL Database: localhost:5432/spendwise
echo   Registers with Eureka: http://localhost:8761
echo =========================================================================
echo.
cd /d "D:\review 2 soa\PS033\expenseservice"
set "MAVEN_BIN=C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.16\0daed3be3ebd1c706f0e69e8b07c6b73f5cc4ea3dfce72a8d0ec2e849ca2ddb0\bin"
set "PATH=%MAVEN_BIN%;%PATH%"
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8085
pause
