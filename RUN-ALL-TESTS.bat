@echo off
title SpendWise PS033 - Automated Test Suite (Review 2 Evaluation)
color 0A
echo ===============================================================================
echo   SpendWise PS033 - Microservices Testing Suite Runner
echo   Course: 24SDCS03R - SOA Programming and Microservices (Review 2)
echo   Evaluation Rubric Target: LEVEL 1 (Unit, Integration and Contract Testing)
echo ===============================================================================
echo.

set "JAVA_HOME=C:\Program Files\Java\jdk-17"
set "MAVEN_BIN=C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.16\0daed3be3ebd1c706f0e69e8b07c6b73f5cc4ea3dfce72a8d0ec2e849ca2ddb0\bin"
set "PATH=%JAVA_HOME%\bin;%MAVEN_BIN%;%PATH%"

cd /d "D:\review 2 soa\PS033\expenseservice"

echo [*] Compiling and Executing Level 1, Level 2, and Level 3 Tests...
echo.

"%JAVA_HOME%\bin\java.exe" "@test_cp.txt" com.klu.expenseservice.SpendWiseTestSuiteRunner

echo.
pause
