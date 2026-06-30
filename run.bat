@echo off
echo Starting Vehicle Rental System (RentalUI)...
..\jdk8\bin\java -cp "bin;lib/*" RentalUI
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Application exited with code %ERRORLEVEL%
    pause
)
