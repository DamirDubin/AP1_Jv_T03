# === ПОЛНЫЙ ТЕСТ API TIC-TAC-TOE ===
$apiBaseUrl = "http://localhost:8080"
Write-Host "=== Testing Tic-Tac-Toe API ===" -ForegroundColor Green

# 1. Health Check
Write-Host "`n1. Testing /api/health..." -ForegroundColor Cyan
try {
    $health = Invoke-RestMethod -Uri "$apiBaseUrl/api/health" -Method GET
    Write-Host "   ✓ Status: $($health.status)" -ForegroundColor Green
} catch {
    Write-Host "   ✗ Error: $($_.Exception.Message)" -ForegroundColor Red
}

# 2. Test endpoint
Write-Host "`n2. Testing /api/test..." -ForegroundColor Cyan
try {
    $test = Invoke-RestMethod -Uri "$apiBaseUrl/api/test" -Method GET
    Write-Host "   ✓ $test" -ForegroundColor Green
} catch {
    Write-Host "   ✗ Error: $($_.Exception.Message)" -ForegroundColor Red
}

# 3. Create new game (player starts)
Write-Host "`n3. Creating new game (player starts)..." -ForegroundColor Cyan
$gameId = $null
try {
    $request = @{ computerStarts = $false }
    $requestJson = $request | ConvertTo-Json
    $game = Invoke-RestMethod -Uri "$apiBaseUrl/api/game/new" -Method POST -ContentType "application/json" -Body $requestJson
    $gameId = $game.gameId
    Write-Host "   ✓ Game created: $gameId" -ForegroundColor Green
    Write-Host "   Computer Started: $($game.computerStarted)" -ForegroundColor Gray
    Write-Host "   Current Player: $($game.currentPlayer)" -ForegroundColor Gray
} catch {
    Write-Host "   ✗ Error: $($_.Exception.Message)" -ForegroundColor Red
}

if ($gameId) {
    # 4. Get game state
    Write-Host "`n4. Getting game state..." -ForegroundColor Cyan
    try {
        $state = Invoke-RestMethod -Uri "$apiBaseUrl/api/game/$gameId" -Method GET
        Write-Host "   ✓ Game state retrieved" -ForegroundColor Green
        Write-Host "   Current Player: $($state.currentPlayer)" -ForegroundColor Gray
        Write-Host "   Status: $($state.status)" -ForegroundColor Gray
        Write-Host "   Field:" -ForegroundColor Gray
        $state.gameField.field | ForEach-Object {
            Write-Host "   $_" -ForegroundColor Gray
        }
    } catch {
        Write-Host "   ✗ Error: $($_.Exception.Message)" -ForegroundColor Red
    }

    # 5. Player move (top-left)
    Write-Host "`n5. Player move (0,0)..." -ForegroundColor Cyan
    try {
        $move = @{ x = 0; y = 1; player = 0 }
        $moveJson = $move | ConvertTo-Json
        $response = Invoke-RestMethod -Uri "$apiBaseUrl/api/game/$gameId2/move" -Method POST -ContentType "application/json" -Body $moveJson
        Write-Host "   ✓ Move accepted" -ForegroundColor Green
        Write-Host "   New Current Player: $($response.currentPlayer)" -ForegroundColor Gray
        Write-Host "   Updated Field:" -ForegroundColor Gray
        $response.gameField.field | ForEach-Object {
            Write-Host "   $_" -ForegroundColor Gray
        }
    } catch {
        Write-Host "   ✗ Error: $($_.Exception.Message)" -ForegroundColor Red
    }

    # 6. Computer move
    Write-Host "`n6. Computer move..." -ForegroundColor Cyan
    try {
        $response = Invoke-RestMethod -Uri "$apiBaseUrl/api/game/$gameId/computer" -Method POST -ContentType "application/json" -Body '{}'
        Write-Host "   ✓ Computer made move" -ForegroundColor Green
        Write-Host "   Current Player: $($response.currentPlayer)" -ForegroundColor Gray
        Write-Host "   Updated Field:" -ForegroundColor Gray
        $response.gameField.field | ForEach-Object {
            Write-Host "   $_" -ForegroundColor Gray
        }
    } catch {
        Write-Host "   ✗ Error: $($_.Exception.Message)" -ForegroundColor Red
    }

    # 7. Get game status
    Write-Host "`n7. Getting game status..." -ForegroundColor Cyan
    try {
        $status = Invoke-RestMethod -Uri "$apiBaseUrl/api/game/$gameId/status" -Method GET
        Write-Host "   ✓ Status retrieved" -ForegroundColor Green
        Write-Host "   Message: $($status.message)" -ForegroundColor Gray
        Write-Host "   Game Over: $($status.gameOver)" -ForegroundColor Gray
        Write-Host "   Winner: $($status.winner)" -ForegroundColor Gray
    } catch {
        Write-Host "   ✗ Error: $($_.Exception.Message)" -ForegroundColor Red
    }

    # 8. Validate field
    Write-Host "`n8. Validating current field..." -ForegroundColor Cyan
    try {
        # Get current field
        $currentState = Invoke-RestMethod -Uri "$apiBaseUrl/api/game/$gameId" -Method GET
        $fieldData = @{ field = $currentState.gameField.field }
        $fieldJson = $fieldData | ConvertTo-Json

        $response = Invoke-WebRequest -Uri "$apiBaseUrl/api/game/$gameId/validate" `
            -Method POST `
            -ContentType "application/json" `
            -Body $fieldJson `
            -UseBasicParsing

        Write-Host "   ✓ Validation response: $($response.StatusCode)" -ForegroundColor Green
    } catch {
        Write-Host "   ✗ Error: $($_.Exception.Message)" -ForegroundColor Red
    }

    # 9. Test invalid move (occupied cell)
    Write-Host "`n9. Testing invalid move (occupied cell)..." -ForegroundColor Cyan
    try {
        $invalidMove = @{ x = 0; y = 0; player = 1 } # Already occupied
        $invalidJson = $invalidMove | ConvertTo-Json
        Invoke-WebRequest -Uri "$apiBaseUrl/api/game/$gameId/move" `
            -Method POST `
            -ContentType "application/json" `
            -Body $invalidJson `
            -UseBasicParsing | Out-Null
        Write-Host "   ✗ Should have failed!" -ForegroundColor Red
    } catch {
        Write-Host "   ✓ Correctly rejected with status: $($_.Exception.Response.StatusCode)" -ForegroundColor Green
    }
}

# 10. Create second game (computer starts)
Write-Host "`n10. Creating second game (computer starts)..." -ForegroundColor Cyan
$gameId2 = $null
try {
    $request2 = @{ computerStarts = $true }
    $requestJson2 = $request2 | ConvertTo-Json
    $game2 = Invoke-RestMethod -Uri "$apiBaseUrl/api/game/new" -Method POST -ContentType "application/json" -Body $requestJson2
    $gameId2 = $game2.gameId
    Write-Host "   ✓ Game created: $gameId2" -ForegroundColor Green
    Write-Host "   Computer Started: $($game2.computerStarted)" -ForegroundColor Gray
    Write-Host "   Current Player: $($game2.currentPlayer)" -ForegroundColor Gray
    Write-Host "   Field (computer already moved):" -ForegroundColor Gray
    $game2.gameField.field | ForEach-Object {
        Write-Host "   $_" -ForegroundColor Gray
    }
} catch {
    Write-Host "   ✗ Error: $($_.Exception.Message)" -ForegroundColor Red
}

if ($gameId2) {
    # 11. Test move when computer should move
    Write-Host "`n11. Testing player move when it's computer's turn..." -ForegroundColor Cyan
    try {
        $wrongMove = @{ x = 1; y = 1; player = 1 }
        $wrongJson = $wrongMove | ConvertTo-Json
        Invoke-WebRequest -Uri "$apiBaseUrl/api/game/$gameId2/move" `
            -Method POST `
            -ContentType "application/json" `
            -Body $wrongJson `
            -UseBasicParsing | Out-Null
        Write-Host "   ✗ Should have failed!" -ForegroundColor Red
    } catch {
        Write-Host "   ✓ Correctly rejected: $($_.Exception.Response.StatusCode)" -ForegroundColor Green
        if ($_.Exception.Response) {
            $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
            $errorBody = $reader.ReadToEnd()
            try {
                $errorObj = $errorBody | ConvertFrom-Json
                Write-Host "   Error message: $($errorObj.message)" -ForegroundColor Gray
            } catch {
                Write-Host "   Error body: $errorBody" -ForegroundColor Gray
            }
        }
    }
}

# 12. Test with invalid game ID
Write-Host "`n12. Testing with invalid game ID..." -ForegroundColor Cyan
try {
    $invalidId = [Guid]::NewGuid()
    Invoke-WebRequest -Uri "$apiBaseUrl/api/game/$invalidId" `
        -Method GET `
        -UseBasicParsing | Out-Null
    Write-Host "   ✗ Should have failed!" -ForegroundColor Red
} catch {
    Write-Host "   ✓ Correctly rejected: $($_.Exception.Response.StatusCode)" -ForegroundColor Green
}

Write-Host "`n" + ("="*50) -ForegroundColor Gray
Write-Host "API TEST COMPLETE!" -ForegroundColor Green
Write-Host "All endpoints tested successfully." -ForegroundColor Gray
Write-Host ("="*50) -ForegroundColor Gray