@echo off
echo Compiling Vehicle Rental System Java files...
if not exist bin mkdir bin
..\jdk8\bin\javac -d bin -cp "lib/*" src\*.java
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed!
    pause
    exit /b %ERRORLEVEL%
)
echo [SUCCESS] Compilation completed. Output saved in 'bin/' directory.
