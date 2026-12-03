@echo off
rem Trackr - Windows Gradle launcher (equivalent to ./gradlew, no MSYS needed)
rem Usage: .\gradlew.bat :androidApp:assembleRelease
setlocal EnableExtensions
set "DIRNAME=%~dp0"
if "%DIRNAME%"=="" set "DIRNAME=.\".
set "WRAPPER_JAR=%DIRNAME%gradle\wrapper\gradle-wrapper.jar"
if not exist "%WRAPPER_JAR%" (
  echo ERROR: %WRAPPER_JAR% not found. Run this script from the repository root.
  exit /b 1
)
set "JAVA_EXE=java.exe"
if defined JAVA_HOME set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
"%JAVA_EXE%" -jar "%WRAPPER_JAR%" %*
exit /b %ERRORLEVEL%
