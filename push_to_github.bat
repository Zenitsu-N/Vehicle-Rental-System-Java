@echo off
echo Initializing local Git repository...
git init
git checkout -b main
git add .
git commit -m "Initial commit: Vehicle Rental System in Java Swing & JDBC"
echo Adding remote origin...
git remote remove origin >nul 2>&1
git remote add origin https://Zenitsu-N@github.com/Zenitsu-N/Vehicle-Rental-System-Java.git
echo Pushing to GitHub...
git push -u origin main
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Push failed.
    echo Please ensure:
    echo 1. You created the empty repository 'Vehicle-Rental-System-Java' at https://github.com/Zenitsu-N/Vehicle-Rental-System-Java
    echo 2. You have Git credentials set up on this machine.
    pause
    exit /b %ERRORLEVEL%
)
echo [SUCCESS] Code pushed successfully!
