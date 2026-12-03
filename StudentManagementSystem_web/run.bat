@echo off
setlocal
title Student Management System - Maven build

set "PROJECT=%~dp0"
set "MAVEN=C:\Users\ajgun\tools\apache-maven-3.9.16\bin\mvn.cmd"
set "CATALINA_HOME=C:\Users\ajgun\Downloads\apache-tomcat-10.1.62-windows-x64\apache-tomcat-10.1.62"
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot"
set "URL=http://localhost:8080/StudentManagementSystem_maven/"

if not exist "%PROJECT%src\main\resources\db.properties" (
    echo db.properties not found.
    echo Copy src\main\resources\db.properties.example to db.properties and put your MySQL password in it.
    pause
    exit /b 1
)

cd /d "%PROJECT%"
echo Building with Maven: mvn clean package
call "%MAVEN%" -B clean package
if errorlevel 1 (
    echo Maven build failed.
    pause
    exit /b 1
)

echo Deploying target\StudentManagementSystem_maven.war to Tomcat...
copy /y "%PROJECT%target\StudentManagementSystem_maven.war" "%CATALINA_HOME%\webapps\" >nul

netstat -ano | findstr /R /C:":8080 .*LISTENING" >nul
if errorlevel 1 (
    echo Starting Tomcat in a new window...
    start "Tomcat" "%CATALINA_HOME%\bin\catalina.bat" run
    timeout /t 10 /nobreak >nul
) else (
    echo Tomcat is already running - it will redeploy the new WAR.
    timeout /t 6 /nobreak >nul
)

echo Opening %URL%
start "" "%URL%"
echo.
echo Login: admin / admin
timeout /t 5 >nul
