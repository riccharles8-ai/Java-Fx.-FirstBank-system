@echo off 
cd /d \"%%~dp0\" 
\"C:\Program Files\Java\jdk-26.0.1\bin\javac.exe\" -d out src\firstbank\*.java 
if errorlevel 1 ( 
  echo Compilation failed. 
  pause 
  exit /b  
) 
echo Running application... 
\"C:\Program Files\Java\jdk-26.0.1\bin\java.exe\" -cp \"out;lib\*\" firstbank.FirstBankUgandaApp
