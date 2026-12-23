@echo off
setlocal
 title CampusCare - Run Tests
 if not exist "%~dp0backend\mvnw.cmd" (
   echo [ERROR] backend\mvnw.cmd not found. Extract the full ZIP.
   pause
   exit /b 1
 )
 pushd "%~dp0backend"
 call .\mvnw.cmd clean test
 set TEST_EXIT=%ERRORLEVEL%
 popd
 echo.
 if "%TEST_EXIT%"=="0" (echo [SUCCESS] All tests completed successfully.) else (echo [FAILED] Review the test output above.)
 pause
 exit /b %TEST_EXIT%
