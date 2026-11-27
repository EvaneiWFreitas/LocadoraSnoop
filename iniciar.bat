@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"

if not exist "build\classes\app\Main.class" call "%~dp0compilar.bat"
if errorlevel 1 goto FIM

set "CP=build\classes"
for %%j in ("lib\*.jar") do set "CP=!CP!;%%~fj"

java -Dsnoop.home="%~dp0." -cp "!CP!" app.Main

:FIM
endlocal
pause
