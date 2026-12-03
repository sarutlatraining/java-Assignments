@echo off
title Scientific Calculator - Chandra Vudutha
cd /d "%~dp0"
set "JAVAC=javac"
if exist "C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\javac.exe" set "JAVAC=C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\javac.exe"
if not exist bin mkdir bin
"%JAVAC%" --release 8 -Xlint:-options -d bin src\com\chandra\calculator\*.java
if errorlevel 1 (
    echo Compilation failed.
    pause
    exit /b 1
)
java -cp bin com.chandra.calculator.ScientificCalculator
pause
