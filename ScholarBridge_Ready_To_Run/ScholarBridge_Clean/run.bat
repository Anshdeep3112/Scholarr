@echo off
setlocal
cd /d "%~dp0"
echo ==========================================
echo          ScholarBridge Launcher
echo ==========================================
set SCHOLARBRIDGE_DB_USER=root
set /p SCHOLARBRIDGE_DB_PASSWORD=Enter your MySQL root password: 
echo.
echo Starting ScholarBridge...
echo Keep this window open while using the website.
call mvn -q compile exec:java
echo.
echo ScholarBridge has stopped. If an error appeared above, read it before closing.
pause
