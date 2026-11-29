@echo off
setlocal
title Student Management System - Spring Boot

set "PROJECT=%~dp0"
set "MAVEN=C:\Users\ajgun\tools\apache-maven-3.9.16\bin\mvn.cmd"
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot"
set "URL=http://localhost:8081/students"

if not exist "%PROJECT%src\main\resources\db.properties" (
    echo db.properties not found.
    echo Copy src\main\resources\db.properties.example to db.properties and put your MySQL password in it.
    pause
    exit /b 1
)

cd /d "%PROJECT%"
echo Building with Maven: mvn clean package
call "%MAVEN%" -B -q clean package -DskipTests
if errorlevel 1 (
    echo Maven build failed.
    pause
    exit /b 1
)

echo Starting Spring Boot on port 8081 - the browser opens in a few seconds.
echo Press Ctrl+C in this window to stop the application.
start "" cmd /c "timeout /t 8 /nobreak >nul & start "" %URL%"
"%JAVA_HOME%\bin\java" -jar "%PROJECT%target\StudentManagementSystem_spring.jar"
pause
