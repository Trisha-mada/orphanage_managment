# ==============================================================================
# Orphan Management System — Localhost Startup Script (PowerShell)
# Starts the Spring Boot backend on http://localhost:8080
# ==============================================================================

param (
    [string]$Profile = "local",
    [int]$Port = 8080
)

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $scriptDir

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host " Starting Orphan Management System on localhost:$Port ... " -ForegroundColor Cyan
Write-Host " Active Profile: $Profile" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

# Step 1: Ensure compilation is up-to-date and run unit tests if not compiled
if (-not (Test-Path "target\classes\com\orphanmanagement\OrphanManagementApplication.class") -or -not (Test-Path "target\surefire-reports\TEST-com.orphanmanagement.OrphanManagementApplicationTests.xml")) {
    Write-Host "Compiling classes and executing test validation..." -ForegroundColor Yellow
    & ".\mvnw.cmd" test
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Compilation / Test verification failed!" -ForegroundColor Red
        exit $LASTEXITCODE
    }
}

# Step 2: Extract verified classpath from Maven surefire execution
$xmlPath = "target\surefire-reports\TEST-com.orphanmanagement.OrphanManagementApplicationTests.xml"
if (Test-Path $xmlPath) {
    [xml]$report = Get-Content $xmlPath
    $prop = $report.testsuite.properties.property | Where-Object { $_.name -eq "java.class.path" }
    $cp = $prop.value
} else {
    Write-Host "Running test suite to discover classpath..." -ForegroundColor Yellow
    & ".\mvnw.cmd" test
    [xml]$report = Get-Content $xmlPath
    $prop = $report.testsuite.properties.property | Where-Object { $_.name -eq "java.class.path" }
    $cp = $prop.value
}

$argFilePath = "$scriptDir\args.txt"
$lines = @(
    "-classpath",
    $cp,
    "-Dspring.profiles.active=$Profile",
    "com.orphanmanagement.OrphanManagementApplication",
    "--server.port=$Port"
)

[System.IO.File]::WriteAllLines($argFilePath, $lines)

Write-Host "Launching Spring Boot backend..." -ForegroundColor Green
Write-Host "API Health URL: http://localhost:$Port/api/v1/health" -ForegroundColor Green
if ($Profile -eq "local") {
    Write-Host "H2 Console URL: http://localhost:$Port/h2-console" -ForegroundColor Green
}
Write-Host "Press Ctrl+C to stop the server.`n" -ForegroundColor DarkGray

try {
    & java "@$argFilePath"
} finally {
    if (Test-Path $argFilePath) {
        Remove-Item -Force $argFilePath -ErrorAction SilentlyContinue
    }
}
