@echo off
title Java 8 Assignments - Chandra Vudutha
cd /d "%~dp0"
set "JAVAC=javac"
if exist "C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\javac.exe" set "JAVAC=C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\javac.exe"
if not exist bin mkdir bin
"%JAVAC%" --release 8 -Xlint:-options -d bin src\com\chandra\java8\*.java
if errorlevel 1 (
    echo Compilation failed.
    pause
    exit /b 1
)

:menu
echo.
echo ========== JAVA 8 ASSIGNMENTS ==========
echo 1. Library Management System       (Date API)
echo 2. Email Notification System       (Functional Interfaces)
echo 3. Employee Department Analysis    (Collectors.groupingBy)
echo 0. Exit
set /p choice=Choose a program: 
if "%choice%"=="1" java -cp bin com.chandra.java8.LibraryManagementSystem
if "%choice%"=="2" java -cp bin com.chandra.java8.EmailNotificationSystem
if "%choice%"=="3" java -cp bin com.chandra.java8.EmployeeDepartmentAnalysis
if "%choice%"=="0" exit /b 0
goto menu
