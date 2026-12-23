@echo off
rem Ouvre une fenetre par service. Docker Desktop doit etre lance.
cd /d "%~dp0"
if not exist "%JAVA_HOME%\bin\java.exe" (
  echo JAVA_HOME doit pointer vers un JDK 21.
  exit /b 1
)
set "PATH=%JAVA_HOME%\bin;%PATH%"
docker compose up -d || exit /b 1
call mvnw.cmd -q -DskipTests package || exit /b 1
start "discovery" cmd /k "cd discovery-service && java -jar target\discovery-service-1.0.0.jar"
timeout /t 20 /nobreak >nul
for %%s in (gateway-service customer-service ebank-service credit-service notification-service audit-service ebank-bot) do (
  start "%%s" cmd /k "cd %%s && java -jar target\%%s-1.0.0.jar"
)
start "angular" cmd /k "cd angular-front && npm install && npm start"
echo Attendez environ une minute, puis ouvrez http://localhost:4200
