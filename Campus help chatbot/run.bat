@echo off
setlocal

set "JAVAC=javac"
set "JAVA=java"

where javac >nul 2>&1
if errorlevel 1 (
    if exist "C:\Program Files\JetBrains\PyCharm 2026.3\jbr\bin\javac.exe" (
        set "JAVAC=C:\Program Files\JetBrains\PyCharm 2026.3\jbr\bin\javac.exe"
        set "JAVA=C:\Program Files\JetBrains\PyCharm 2026.3\jbr\bin\java.exe"
    ) else (
        echo Could not find javac. Please install a JDK or add javac to PATH.
        exit /b 1
    )
)

if not exist out mkdir out
"%JAVAC%" -d out src\campusbot\*.java
if errorlevel 1 exit /b 1

"%JAVA%" -cp out campusbot.Main %*
