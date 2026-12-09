@echo off
rem Nyalain backend Java (port 8000) + frontend (port 8080) buat main game
cd /d "%~dp0"
start "FSKTM Backend" cmd /c "java -cp backend fsktm.GameApp"
start "FSKTM Frontend" cmd /c "python -m http.server 8080"
timeout /t 2 >nul
start http://localhost:8080
echo Backend + frontend jalan. Buka http://localhost:8080 kalau browsernya gak kebuka otomatis.
pause
