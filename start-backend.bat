@echo off
echo ====================================================
echo Starting PawsFind Spring Boot Backend (MySQL)
echo ====================================================
cd /d "%~dp0backend"
mvn spring-boot:run
pause
