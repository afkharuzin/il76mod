@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo === IL-76 Mod - compilar e instalar ===

where java >nul 2>nul
if errorlevel 1 (
  echo [ERRO] Java nao encontrado. Instale o Java 21: https://adoptium.net/temurin/releases/?version=21
  pause & exit /b 1
)

if not exist gradlew.bat (
  echo Baixando o MDK do NeoForge 1.21.1 para pegar o Gradle...
  powershell -NoProfile -Command "Invoke-WebRequest 'https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle/archive/refs/heads/main.zip' -OutFile mdk.zip; Expand-Archive mdk.zip -DestinationPath mdk_tmp -Force; $d=(Get-ChildItem mdk_tmp)[0].FullName; Copy-Item \"$d\gradle\" . -Recurse -Force; Copy-Item \"$d\gradlew*\" . -Force; Remove-Item mdk.zip; Remove-Item mdk_tmp -Recurse -Force"
  if not exist gradlew.bat ( echo [ERRO] Falha ao baixar o MDK. & pause & exit /b 1 )
)

echo Compilando (a primeira vez demora alguns minutos)...
call gradlew.bat build
if errorlevel 1 (
  echo [ERRO] A compilacao falhou. Copie as mensagens de erro acima e mande para o Claude.
  pause & exit /b 1
)

set MODS=%APPDATA%\.minecraft\mods
if not exist "%MODS%" mkdir "%MODS%"
for %%f in (build\libs\il76mod-*.jar) do copy /y "%%f" "%MODS%\" >nul && echo Instalado: %MODS%\%%~nxf

echo.
echo Pronto! Abra o Minecraft com o perfil NeoForge 1.21.1.
pause
