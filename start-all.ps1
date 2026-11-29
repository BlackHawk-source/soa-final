# Distributed EV Charging Station & Grid Load Balancing Platform
# Multi-Service Startup Script for PowerShell

$ErrorActionPreference = "Stop"
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path

Write-Host "=================================================================" -ForegroundColor Cyan
Write-Host " Starting EV Charging Station & Grid Load Balancing Platform... " -ForegroundColor Green
Write-Host "=================================================================" -ForegroundColor Cyan

# Set Java Home and Maven
$env:JAVA_HOME = "E:\STS\sts-5.2.0.RELEASE\plugins\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_25.0.3.v20260502-0818\jre"
$env:PATH = "$env:JAVA_HOME\bin;C:\Users\VARUN TEJ\.gemini\antigravity\scratch\tools\apache-maven-3.9.6\bin;$env:PATH"

$services = @(
    @{ Name = "station-service";       Port = 8081; Jar = "$ScriptDir\station-service\target\station-service-1.0.0-SNAPSHOT.jar" },
    @{ Name = "grid-service";          Port = 8082; Jar = "$ScriptDir\grid-service\target\grid-service-1.0.0-SNAPSHOT.jar" },
    @{ Name = "session-service";       Port = 8083; Jar = "$ScriptDir\session-service\target\session-service-1.0.0-SNAPSHOT.jar" },
    @{ Name = "user-service";          Port = 8084; Jar = "$ScriptDir\user-service\target\user-service-1.0.0-SNAPSHOT.jar" },
    @{ Name = "api-gateway";           Port = 8080; Jar = "$ScriptDir\api-gateway\target\api-gateway-1.0.0-SNAPSHOT.jar" },
    @{ Name = "simulation-dashboard";  Port = 8085; Jar = "$ScriptDir\simulation-dashboard\target\simulation-dashboard-1.0.0-SNAPSHOT.jar" }
)

$logsDir = Join-Path $ScriptDir "logs"
if (-not (Test-Path $logsDir)) {
    New-Item -ItemType Directory -Path $logsDir | Out-Null
}

$pidsFile = Join-Path $logsDir "running_pids.txt"
"" | Out-File -FilePath $pidsFile -Encoding ascii

foreach ($svc in $services) {
    Write-Host "Starting $($svc.Name) on port $($svc.Port)..." -ForegroundColor Yellow
    $outLog = Join-Path $logsDir "$($svc.Name).out.log"
    $errLog = Join-Path $logsDir "$($svc.Name).err.log"
    
    $proc = Start-Process -FilePath "java.exe" `
                          -ArgumentList "-jar", "`"$($svc.Jar)`"" `
                          -RedirectStandardOutput $outLog `
                          -RedirectStandardError $errLog `
                          -PassThru
    
    "$($svc.Name)=$($proc.Id)" | Out-File -FilePath $pidsFile -Append -Encoding ascii
    Start-Sleep -Seconds 2
}

Write-Host "`nAll 6 services launched successfully!" -ForegroundColor Green
Write-Host "-----------------------------------------------------------------"
Write-Host " API Gateway:          http://localhost:8080" -ForegroundColor Cyan
Write-Host " Operations Dashboard: http://localhost:8085" -ForegroundColor Cyan
Write-Host " Station Service:      http://localhost:8081" -ForegroundColor Gray
Write-Host " Grid Load Balancer:   http://localhost:8082" -ForegroundColor Gray
Write-Host " Session & Billing:    http://localhost:8083" -ForegroundColor Gray
Write-Host " User & Vehicle:       http://localhost:8084" -ForegroundColor Gray
Write-Host "-----------------------------------------------------------------"
Write-Host "To stop all services, run: .\stop-all.ps1" -ForegroundColor Yellow
