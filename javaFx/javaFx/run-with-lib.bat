@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

set JAVA_HOME=C:\Program Files\Java\jdk-26.0.1
set JAVAC=%JAVA_HOME%\bin\javac.exe
set JAVA=%JAVA_HOME%\bin\java.exe

if not exist "%JAVAC%" (
  echo ERROR: javac not found.
  pause
  exit /b 1
)

if not exist out mkdir out

set JAR_CP=
for %%j in (lib\*.jar) do (
  if defined JAR_CP (
    set "JAR_CP=!JAR_CP!;%%~fj"
  ) else (
    set "JAR_CP=%%~fj"
  )
)

"%JAVAC%" -cp "%JAR_CP%" -d out src\firstbank\*.java
if errorlevel 1 (
  echo Compilation failed.
  pause
  exit /b 1
)

echo Running application...
"%JAVA%" -cp "out;%JAR_CP%" firstbank.FirstBankUgandaApp

pause
