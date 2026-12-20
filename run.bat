@echo off
setlocal
cd /d "%~dp0"

set "JAVA_HOME=%~dp0.jdk"

echo [wordARTESANAL] Iniciando entorno grafico...
call "%~dp0gradlew.bat" run
