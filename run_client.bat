@echo off
echo =====================================
echo      Starting Chat Client (Main)...
echo =====================================
cd /d "%~dp0"
if not exist "bin" mkdir "bin"
javac -d bin -sourcepath src src/Main.java
if %errorlevel% neq 0 (
    echo Compilation Failed!
    pause
    exit /b
)
java -cp "bin" Main
pause
