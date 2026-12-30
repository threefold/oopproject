@echo off
rem Pre-Loved Marketplace launcher: compiles then runs the app.
rem Always compiled with --release 17 so the classes run on ANY Java 17+,
rem which stops the "class file version 71.0" UnsupportedClassVersionError
rem that happens when Eclipse's older Java runs newer-compiled classes.
setlocal
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo ERROR: Java JDK not found. Install a JDK 17 or newer and reopen this folder.
    pause
    exit /b 1
)

echo Compiling...
javac -encoding UTF-8 --release 17 -cp "lib/mysql-connector-j-8.4.0.jar;lib/openpdf-1.3.43.jar" -sourcepath src -d bin src/com/marketplace/Main.java
if errorlevel 1 (
    echo ERROR: Compilation failed.
    pause
    exit /b 1
)

echo Starting Pre-Loved Marketplace...
java -cp "bin;lib/mysql-connector-j-8.4.0.jar;lib/openpdf-1.3.43.jar" com.marketplace.Main
if errorlevel 1 pause
endlocal
