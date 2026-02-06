# test-minimal.ps1
$apiBaseUrl = "http://localhost:8080"

Write-Host "=== Minimal API Test ===" -ForegroundColor Green

# 1. Health Check
Write-Host "`n1. Health Check..." -ForegroundColor Cyan
try {
    $health = Invoke-RestMethod -Uri "$apiBaseUrl/api/health" -Method GET
    Write-Host "   ✅ $($health.status)" -ForegroundColor Green
} catch {
    Write-Host "   ❌ $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# 2. Create Game
Write-Host "`n2. Creating game..." -ForegroundColor Cyan
try {
    $game = Invoke-RestMethod -Uri "$apiBaseUrl/api/game/new" -Method POST -ContentType "application/json" -Body '{}'
    $gameId = $game.gameId
    Write-Host "   ✅ Game ID: $gameId" -ForegroundColor Green
} catch {
    Write-Host "   ❌ $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host "`n=== Basic test passed ===" -ForegroundColor Green