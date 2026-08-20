@REM ----------------------------------------------------------------------------
@REM Maven Start Up Batch script for Windows
@REM ----------------------------------------------------------------------------
@IF "%DEBUG%" == "" @ECHO OFF
@SETLOCAL ENABLEDELAYEDEXPANSION

SET "DIR=%~dp0"
IF "%DIR:~-1%"=="\" SET "DIR=%DIR:~0,-1%"

SET "WRAPPER_JAR=%DIR%\.mvn\wrapper\maven-wrapper.jar"
SET "WRAPPER_PROPERTIES=%DIR%\.mvn\wrapper\maven-wrapper.properties"

IF NOT EXIST "%WRAPPER_JAR%" (
    ECHO Error: Could not find %WRAPPER_JAR%
    EXIT /B 1
)

IF NOT DEFINED JAVA_HOME (
    SET "JAVA_CMD=java"
) ELSE (
    SET "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
)

"%JAVA_CMD%" -Dmaven.multiModuleProjectDirectory="%DIR%" -cp "%WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain %*
EXIT /B %ERRORLEVEL%
