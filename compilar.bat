@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 goto SEM_JAVAC

if not exist "lib\mysql-connector-j-8.3.0.jar" goto SEM_LIBS
if not exist "src\main\java\app\Main.java" goto SEM_FONTES

if not exist "build\classes" mkdir "build\classes"

set "CP="
for %%j in ("lib\*.jar") do set "CP=!CP!;%%~fj"

set "SOURCES=%TEMP%\snoop_main_sources.txt"
dir /s /b "src\main\java\*.java" > "%SOURCES%"
echo Compilando aplicacao...
javac -encoding UTF-8 -cp "!CP!" -d "build\classes" @"%SOURCES%"
set "RESULT=!ERRORLEVEL!"
del "%SOURCES%" >nul 2>nul

if not "!RESULT!"=="0" goto FALHA
echo Compilacao concluida.
endlocal
exit /b 0

:SEM_JAVAC
echo ERRO: javac nao encontrado no PATH.
endlocal
exit /b 1

:SEM_LIBS
echo ERRO: bibliotecas em lib nao encontradas.
endlocal
exit /b 1

:SEM_FONTES
echo ERRO: fontes em src\main\java nao encontrados.
endlocal
exit /b 1

:FALHA
echo ERRO: compilacao falhou.
endlocal
exit /b 1
