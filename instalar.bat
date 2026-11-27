@echo off
setlocal EnableExtensions
cd /d "%~dp0"

echo ==========================================
echo  LOCADORA SNOOP - INSTALACAO
echo ==========================================

where java >nul 2>nul
if errorlevel 1 goto SEM_JAVA
where javac >nul 2>nul
if errorlevel 1 goto SEM_JAVAC

set "MYSQL=C:\xampp\mysql\bin\mysql.exe"
if not exist "%MYSQL%" goto SEM_MYSQL
if not exist "config\app.properties" goto SEM_CONFIG
if not exist "database\locadora_snoop.sql" goto SEM_SQL

"%MYSQL%" -u root -e "SELECT 1" >nul 2>nul
if errorlevel 1 goto SEM_SERVIDOR

set "CHECK=%TEMP%\snoop_db_check.txt"
"%MYSQL%" -u root -N -e "SELECT COUNT(*) FROM information_schema.SCHEMATA WHERE SCHEMA_NAME='locadora_snoop'" > "%CHECK%" 2>nul
set "DBEXISTS="
set /p DBEXISTS=<"%CHECK%"
del "%CHECK%" >nul 2>nul

if "%DBEXISTS%"=="1" goto DB_PRONTO

echo Criando banco de dados locadora_snoop...
"%MYSQL%" -u root --default-character-set=utf8mb4 < "database\locadora_snoop.sql"
if errorlevel 1 goto ERRO_SQL
echo Banco de dados criado.

:DB_PRONTO
if not exist "build" mkdir "build"
if not exist "build\classes" mkdir "build\classes"
if not exist "build\test-classes" mkdir "build\test-classes"
if not exist "storage" mkdir "storage"
if not exist "storage\uploads" mkdir "storage\uploads"
if not exist "storage\backups" mkdir "storage\backups"
if not exist "logs" mkdir "logs"
if not exist "docs" mkdir "docs"
if not exist "tests\src" mkdir "tests\src"
echo Instalacao concluida.
echo Usuario administrador inicial: Evanei Freitas
echo Senha inicial gravada como hash BCrypt em database\locadora_snoop.sql
goto FIM

:SEM_JAVA
echo ERRO: Java nao encontrado no PATH. Instale o JDK 17 ou superior.
goto FIM

:SEM_JAVAC
echo ERRO: javac nao encontrado no PATH. Instale o JDK 17 ou superior.
goto FIM

:SEM_MYSQL
echo ERRO: MySQL do XAMPP nao encontrado em %MYSQL%.
goto FIM

:SEM_CONFIG
echo ERRO: config\app.properties nao encontrado.
goto FIM

:SEM_SQL
echo ERRO: database\locadora_snoop.sql nao encontrado.
goto FIM

:SEM_SERVIDOR
echo ERRO: nao foi possivel conectar ao MySQL com usuario root sem senha.
echo Inicie o MySQL no XAMPP ou ajuste db.user/db.password em config\app.properties.
goto FIM

:ERRO_SQL
echo ERRO: falha ao importar database\locadora_snoop.sql.
goto FIM

:FIM
endlocal
pause
