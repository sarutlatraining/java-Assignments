@echo off
title Student Management System
cd /d "%~dp0"
java -cp "StudentManagementSystem.jar;lib\*" com.chandra.StudentManagementSystem %*
echo.
pause
