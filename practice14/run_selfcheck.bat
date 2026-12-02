@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"
if not exist out mkdir out
(for /r src\main\java %%F in (*.java) do (
    set "source=%%F"
    echo "!source:\=/!"
)) > out\sources.txt
javac --release 21 -encoding UTF-8 -d out @out/sources.txt
if errorlevel 1 exit /b 1
java -Dfile.encoding=UTF-8 -cp out ru.edu.pr14.SelfCheck
