@echo off
REM ==============================================================================
REM Orphan Management System — Localhost Startup Script (CMD)
REM ==============================================================================

cd /d "%~dp0"
powershell -ExecutionPolicy Bypass -File "%~dp0run-local.ps1" %*
