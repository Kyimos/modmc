@echo off
cd /d "%~dp0"
echo Telechargement de gradle-wrapper.jar...
powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -Uri 'https://github.com/FabricMC/fabric-example-mod/raw/1.21/gradle/wrapper/gradle-wrapper.jar' -OutFile 'gradle\wrapper\gradle-wrapper.jar' -UseBasicParsing"
if errorlevel 1 (
  echo Echec. Verifie ta connexion Internet.
  pause
  exit /b 1
)
echo OK : gradle\wrapper\gradle-wrapper.jar
pause
