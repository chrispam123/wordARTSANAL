@echo off
setlocal
cd /d "%~dp0"

set "JAVA_HOME=%~dp0.jdk"
set "WORD_ARTESANAL_MOCKUP=1"

echo [wordARTESANAL] Iniciando Prototipo de Direccion Artistica (Ticket Top Bar)...
call "%~dp0gradlew.bat" run --args="--mockup"
