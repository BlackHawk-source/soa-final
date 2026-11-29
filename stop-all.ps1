# Stop all microservices for EV Platform
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$pidsFile = Join-Path $ScriptDir "logs\running_pids.txt"

Write-Host "Stopping all EV Grid Platform microservices..." -ForegroundColor Yellow

if (Test-Path $pidsFile) {
    $lines = Get-Content $pidsFile
    foreach ($line in $lines) {
        if ($line -match "^(.+)=(\d+)$") {
            $svcName = $Matches[1]
            $procId = [int]$Matches[2]
            try {
                Stop-Process -Id $procId -Force -ErrorAction SilentlyContinue
                Write-Host "Stopped $svcName (PID $procId)" -ForegroundColor Green
            } catch {}
        }
    }
    Remove-Item $pidsFile -Force
}

# Cleanup any orphaned java processes running the platform jars
Get-CimInstance Win32_Process -Filter "Name = 'java.exe'" -ErrorAction SilentlyContinue | Where-Object {
    $_.CommandLine -like "*ev-charging-grid-platform*"
} | ForEach-Object {
    Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue
    Write-Host "Cleaned up orphaned java process (PID $($_.ProcessId))" -ForegroundColor Gray
}

Write-Host "All services stopped." -ForegroundColor Green
