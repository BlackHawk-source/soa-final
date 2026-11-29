# Automated End-to-End Test Suite for EV Grid Platform
$ErrorActionPreference = "Continue"

Write-Host "========================================================================" -ForegroundColor Cyan
Write-Host " Running E2E Integration Tests: EV Charging & Grid Load Balancing Platform " -ForegroundColor Green
Write-Host "========================================================================" -ForegroundColor Cyan

$gatewayUrl = "http://localhost:8080/api"
$script:testPassed = 0
$script:testFailed = 0

function Assert-Step($title, $success, $detail = "") {
    if ($success) {
        Write-Host " [PASS] $title" -ForegroundColor Green
        if ($detail) { Write-Host "        $detail" -ForegroundColor Gray }
        $script:testPassed++
    } else {
        Write-Host " [FAIL] $title" -ForegroundColor Red
        if ($detail) { Write-Host "        $detail" -ForegroundColor DarkYellow }
        $script:testFailed++
    }
}

# 1. Gateway Health
Write-Host "`n--- Step 1: API Gateway Health Check ---" -ForegroundColor Yellow
try {
    $res = Invoke-RestMethod -Uri "$gatewayUrl/gateway/health" -Method Get
    Assert-Step "API Gateway responded" ($res.success -eq $true) "Gateway Status: $($res.data.gateway)"
} catch {
    Assert-Step "API Gateway responded" $false $_.Exception.Message
}

# 2. Query Regional Grid Zones
Write-Host "`n--- Step 2: Grid Substation & Feeder Monitoring ---" -ForegroundColor Yellow
try {
    $res = Invoke-RestMethod -Uri "$gatewayUrl/grid/zones" -Method Get
    $zoneCount = $res.data.Count
    Assert-Step "Retrieved Regional Grid Zones" ($zoneCount -ge 3) "Found $zoneCount grid zones. North-01 Tariff: $($res.data[0].dynamicTariffPerKwh)/kWh"
} catch {
    Assert-Step "Retrieved Regional Grid Zones" $false $_.Exception.Message
}

# 3. Query Charging Stations & Connectors
Write-Host "`n--- Step 3: Station Service & OCPP Connectors ---" -ForegroundColor Yellow
try {
    $res = Invoke-RestMethod -Uri "$gatewayUrl/stations" -Method Get
    $stCount = $res.data.Count
    $connCount = 0
    foreach ($st in $res.data) { $connCount += $st.connectors.Count }
    Assert-Step "Retrieved Charging Hubs and Stations" ($stCount -ge 5) "Found $stCount stations with $connCount total connectors"
} catch {
    Assert-Step "Retrieved Charging Hubs and Stations" $false $_.Exception.Message
}

# 4. Query Drivers and Electric Vehicles
Write-Host "`n--- Step 4: Driver Fleet & Vehicle Profiles ---" -ForegroundColor Yellow
try {
    $res = Invoke-RestMethod -Uri "$gatewayUrl/users" -Method Get
    $uCount = $res.data.Count
    Assert-Step "Retrieved EV Drivers & Fleet" ($uCount -ge 4) "Found $uCount drivers with registered electric vehicles"
} catch {
    Assert-Step "Retrieved EV Drivers & Fleet" $false $_.Exception.Message
}

# 5. Start a New Charging Session via Gateway
Write-Host "`n--- Step 5: Start New Charging Session (OCPP Transaction) ---" -ForegroundColor Yellow
$testSessionId = $null
try {
    $startPayload = @{
        userId = "USER-ALICE"
        vehicleId = "VEH-TESLA-02"
        stationId = "STATION-DT-102"
        connectorId = "CONN-DT-102-1"
        currentSocPercent = 20.0
        targetSocPercent = 85.0
        batteryCapacityKwh = 82.0
        priority = "VIP"
    } | ConvertTo-Json

    $res = Invoke-RestMethod -Uri "$gatewayUrl/sessions/start" -Method Post -Body $startPayload -ContentType "application/json"
    $testSessionId = $res.data.sessionId
    Assert-Step "New EV Session Started" ($testSessionId -ne $null) "Session ID: $testSessionId, Priority: $($res.data.priority), Allocated: $($res.data.allocatedPowerKw) kW"
} catch {
    Assert-Step "New EV Session Started" $false $_.Exception.Message
}

# 6. Test Dynamic Load Balancer (DLM) Under Grid Stress
Write-Host "`n--- Step 6: Test DLM Autonomous Grid Congestion Balancing ---" -ForegroundColor Yellow
try {
    # Simulate a sudden municipal spike in Downtown Zone to 1,100 kW (leaving only 100 kW headroom)
    $simPayload = @{
        baseLoadKw = 1100.0
        solarGenerationKw = 20.0
    } | ConvertTo-Json
    
    $simRes = Invoke-RestMethod -Uri "$gatewayUrl/grid/zones/ZONE-NORTH-01/simulate-demand" -Method Post -Body $simPayload -ContentType "application/json"
    Assert-Step "Simulated Grid Spike Injection" ($simRes.data.baseLoadKw -eq 1100.0) "Downtown Base Load set to 1,100 kW. Health: $($simRes.data.status)"

    # Trigger DLM calculation
    $activeRes = Invoke-RestMethod -Uri "$gatewayUrl/sessions/active?gridZoneId=ZONE-NORTH-01" -Method Get
    $activeSessionsJson = $activeRes.data | ConvertTo-Json
    
    $balRes = Invoke-RestMethod -Uri "$gatewayUrl/grid/balance/ZONE-NORTH-01?strategy=DYNAMIC_PROPORTIONAL" -Method Post -Body $activeSessionsJson -ContentType "application/json"
    $allocs = $balRes.data.allocations
    $curtailment = $balRes.data.curtailmentRatio
    
    Assert-Step "DLM Optimized Power Allocation" ($allocs.Count -gt 0) "Curtailed ratio: $curtailment. Dispatch: $($balRes.data.dispatchMessage)"
} catch {
    Assert-Step "DLM Optimized Power Allocation" $false $_.Exception.Message
}

# 7. Conclude Session and Finalize Invoice
Write-Host "`n--- Step 7: Stop Session & Calculate Final Billing ---" -ForegroundColor Yellow
if ($testSessionId) {
    try {
        $res = Invoke-RestMethod -Uri "$gatewayUrl/sessions/$testSessionId/stop" -Method Post
        Assert-Step "Session Concluded & Unplugged" ($res.data.status -eq "COMPLETED") "Total Cost: `$$($res.data.totalCost), Delivered: $($res.data.energyDeliveredKwh) kWh"
    } catch {
        Assert-Step "Session Concluded & Unplugged" $false $_.Exception.Message
    }
}

Write-Host "`n========================================================================" -ForegroundColor Cyan
Write-Host " Test Summary: $script:testPassed Passed, $script:testFailed Failed" -ForegroundColor $(if ($script:testFailed -eq 0) { "Green" } else { "Red" })
Write-Host "========================================================================" -ForegroundColor Cyan
