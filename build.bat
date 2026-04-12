@echo off
REM HMUS Build Script for Windows
echo === HMUS Build ===

REM Create output directory
if not exist out mkdir out

REM Find all Java files and write to a list
dir /s /b src\*.java > sources.txt

REM Compile
echo Compiling...
javac -d out -sourcepath src @sources.txt

if %ERRORLEVEL% == 0 (
    echo Build successful!
    echo Running HMUS...
    del sources.txt
    java -cp out hmus.Main
) else (
    echo Build failed. Check errors above.
    del sources.txt
)
