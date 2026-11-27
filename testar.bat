@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"

call "%~dp0compilar.bat"
if errorlevel 1 goto FIM

if not exist "tests\src\tests\RunTests.java" goto SEM_TESTES
if not exist "build\test-classes" mkdir "build\test-classes"

set "CP=build\classes"
for %%j in ("lib\*.jar") do set "CP=!CP!;%%~fj"

set "SOURCES=%TEMP%\snoop_test_sources.txt"
dir /s /b "tests\src\*.java" > "%SOURCES%"
echo Compilando testes...
javac -encoding UTF-8 -cp "!CP!" -d "build\test-classes" @"%SOURCES%"
set "RESULT=!ERRORLEVEL!"
del "%SOURCES%" >nul 2>nul

if not "!RESULT!"=="0" goto FALHA_COMPILACAO

echo Executando testes de integracao...
java -Dsnoop.home="%~dp0." -cp "build\test-classes;!CP!" tests.RunTests
set "RESULT=!ERRORLEVEL!"

if not "!RESULT!"=="0" goto FALHA_TESTES
echo Todos os testes passaram.
endlocal
exit /b 0

:SEM_TESTES
echo ERRO: tests\src\tests\RunTests.java nao encontrado.
endlocal
exit /b 1

:FALHA_COMPILACAO
echo ERRO: compilacao dos testes falhou.
endlocal
exit /b 1

:FALHA_TESTES
echo ERRO: testes falharam.
endlocal
exit /b 1

:FIM
endlocal
exit /b 1
