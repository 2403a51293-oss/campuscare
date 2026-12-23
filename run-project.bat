@echo off
setlocal
 title CampusCare - Start Application
 echo =====================================================
 echo             CAMPUSCARE - START APPLICATION
 echo =====================================================
 echo.
 where java >nul 2>nul
 if errorlevel 1 (
   echo [ERROR] Java was not found. Install JDK 21 and reopen this window.
   echo Check with: java -version
   pause
   exit /b 1
 )
 java -version
 echo.
 if not exist "%~dp0backend\mvnw.cmd" (
   echo [ERROR] backend\mvnw.cmd was not found.
   echo Extract the complete ZIP, then double-click this file from the project root.
   pause
   exit /b 1
 )
 if not exist "%~dp0backend\pom.xml" (
   echo [ERROR] backend\pom.xml was not found. Please re-extract the ZIP.
   pause
   exit /b 1
 )
 if not exist "%~dp0.env" if not exist "%~dp0backend\.env" (
   echo [WARNING] No .env file found in the project root or backend folder.
   echo Copy .env.example to .env and configure your MySQL and admin values.
   echo.
 )
 pushd "%~dp0backend"
 echo Starting CampusCare. Keep this window open while using the website.
 echo First launch may download Maven dependencies and take a few minutes.
 echo.
 call .\mvnw.cmd spring-boot:run
 set APP_EXIT=%ERRORLEVEL%
 popd
 echo.
 if not "%APP_EXIT%"=="0" (
   echo [ERROR] CampusCare stopped with exit code %APP_EXIT%.
   echo Read the first ERROR or Caused by message above.
 ) else (
   echo CampusCare has stopped.
 )
 pause
 exit /b %APP_EXIT%
