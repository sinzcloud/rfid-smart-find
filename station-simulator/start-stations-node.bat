@echo off
setlocal

set "ROOT_DIR=%~dp0"
set "CONFIG_PATH=%~1"
if "%CONFIG_PATH%"=="" set "CONFIG_PATH=%ROOT_DIR%stations.config.json"

set "MQTT_HOST_ARG=%~2"
if not "%MQTT_HOST_ARG%"=="" set "MQTT_HOST=%MQTT_HOST_ARG%"

set "MQTT_PORT_ARG=%~3"
if not "%MQTT_PORT_ARG%"=="" set "MQTT_PORT=%MQTT_PORT_ARG%"

node --version >nul 2>&1
if errorlevel 1 (
  echo [ERROR] Node.js is not available in PATH.
  exit /b 1
)

if not exist "%CONFIG_PATH%" (
  echo [ERROR] Config file not found: %CONFIG_PATH%
  exit /b 1
)

if not exist "%ROOT_DIR%package.json" (
  echo [ERROR] Missing package.json under station-simulator.
  exit /b 1
)

if not exist "%ROOT_DIR%node_modules\mqtt\package.json" (
  echo [ERROR] Missing dependency: mqtt
  echo Install with:
  echo   cd /d "%ROOT_DIR%"
  echo   npm install
  exit /b 1
)

echo Using config: %CONFIG_PATH%
if not "%MQTT_HOST%"=="" echo Override MQTT_HOST=%MQTT_HOST%
if not "%MQTT_PORT%"=="" echo Override MQTT_PORT=%MQTT_PORT%
echo.

node "%ROOT_DIR%start-stations.js" "%CONFIG_PATH%"
