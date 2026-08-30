@echo off
setlocal
cd /d "%~dp0"

echo Running Selenium automation tests...
echo.

set "MVN_CMD="

for /f "delims=" %%I in ('where.exe mvn 2^>nul') do (
    set "MVN_CMD=%%I"
    goto :found_mvn
)

for /f "delims=" %%I in ('powershell -NoProfile -Command "$m = Get-Command mvn -ErrorAction SilentlyContinue; if($m){$m.Source}" 2^>nul') do (
    set "MVN_CMD=%%I"
    goto :found_mvn
)

if exist "%ProgramFiles%\Apache\maven\bin\mvn.cmd" (
    set "MVN_CMD=%ProgramFiles%\Apache\maven\bin\mvn.cmd"
)

if exist "%ProgramFiles(x86)%\Apache\maven\bin\mvn.cmd" (
    set "MVN_CMD=%ProgramFiles(x86)%\Apache\maven\bin\mvn.cmd"
)

for /f "delims=" %%I in ('dir /b /s "%USERPROFILE%\apache-maven-*\bin\mvn.cmd" 2^>nul') do (
    set "MVN_CMD=%%I"
    goto :found_mvn
)

:found_mvn
if defined MVN_CMD (
    echo Using Maven: %MVN_CMD%
    echo.
    pushd "%~dp0automation"
    call "%MVN_CMD%" test
    if errorlevel 1 (
        echo.
        echo Tests failed. Please check the output above.
    ) else (
        echo.
        echo Tests completed successfully.
    )
    popd
) else (
    echo Maven was not found on this machine.
    echo Please install Maven and make sure mvn.cmd is available, or add Maven to PATH.
)

echo.
echo Press any key to close this window...
pause >nul
