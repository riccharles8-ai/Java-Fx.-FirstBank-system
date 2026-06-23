@echo off
setlocal
if not exist "%~dp0lib" mkdir "%~dp0lib"
necho Downloading UCanAccess to %~dp0lib ...
powershell -NoProfile -Command "Invoke-WebRequest -Uri 'https://downloads.sourceforge.net/project/ucanaccess/ucanaccess/5.0.1/ucanaccess-5.0.1-bin.zip' -OutFile (Join-Path '%~dp0lib' 'ucanaccess-5.0.1-bin.zip') -UseBasicParsing"
necho Extracting...
powershell -NoProfile -Command "Expand-Archive -LiteralPath (Join-Path '%~dp0lib' 'ucanaccess-5.0.1-bin.zip') -DestinationPath (Join-Path '%~dp0lib') -Force"
echo Extraction complete. Please verify jars are present in the lib folder.
echo If you prefer manual install, download from: https://ucanaccess.sourceforge.net/site.html
pause