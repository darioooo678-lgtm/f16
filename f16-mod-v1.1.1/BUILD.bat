@echo off
cd /d "%~dp0"
if not exist gradlew.bat (
  echo Please UNZIP the whole folder first, then run BUILD.bat again.
  pause
  exit /b 1
)
echo Building the mod. The first time can take 5-15 minutes, please wait...
java -version > build-log.txt 2>&1
call gradlew.bat build >> build-log.txt 2>&1
if errorlevel 1 (
  type build-log.txt
  echo.
  echo BUILD FAILED. Send the file build-log.txt from this folder to Claude.
) else (
  echo.
  echo SUCCESS! Your mod is in build\libs
  explorer build\libs
)
pause
