@echo off
setlocal
cd /d "%~dp0"

if not exist out mkdir out

echo Compiling First Bank Uganda application...
javac -d out src\firstbank\*.java
if errorlevel 1 (
    echo.
    echo Compilation failed. Check the messages above.
    pause
    exit /b 1
)

echo Starting GUI...
java -cp "out;lib\*" firstbank.FirstBankUgandaApp
if errorlevel 1 (
    echo.
    echo Application closed with an error. If this happened on submit,
    echo make sure UCanAccess jars are inside the lib folder.
)

pause
