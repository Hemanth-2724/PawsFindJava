@echo off
echo ====================================================
echo Starting PawsFind Spring Boot Backend (H2 Fallback)
echo ====================================================
cd /d "%~dp0backend"
mvn spring-boot:run -Dspring-boot.run.profiles=h2
pause
