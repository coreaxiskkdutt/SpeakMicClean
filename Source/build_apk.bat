@echo off
setlocal
cd /d "%~dp0"

if exist local.properties goto build

if not defined ANDROID_HOME if defined ANDROID_SDK_ROOT set "ANDROID_HOME=%ANDROID_SDK_ROOT%"
if not defined ANDROID_HOME if exist "%LOCALAPPDATA%\Android\Sdk" set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
if not defined ANDROID_HOME (
    echo Android SDK not found.
    echo Set ANDROID_HOME, or open this folder in Android Studio once so it creates local.properties.
    exit /b 1
)

> local.properties echo sdk.dir=%ANDROID_HOME:\=\\%
echo Created local.properties for SDK: %ANDROID_HOME%

:build
echo Building SpeakMicClean ^(debug^)...
call gradlew.bat assembleDebug --console=plain
if errorlevel 1 (
    echo.
    echo Build failed. If Gradle reports an unsupported Java version,
    echo set JAVA_HOME to JDK 17 or 21 and try again.
    exit /b 1
)

echo.
echo Build succeeded.
echo APK: %~dp0app\build\outputs\apk\debug\app-debug.apk
endlocal
