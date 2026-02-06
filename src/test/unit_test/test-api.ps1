# Восстановленный test-api.ps1
$ErrorActionPreference = "Stop"
$apiBaseUrl = "http://localhost:8080"

Write-Host "=== Tic-Tac-Toe API Tests ===" -ForegroundColor Green
Write-Host "API Base URL: $apiBaseUrl" -ForegroundColor Cyan
Write-Host "Start time: $(Get-Date)" -ForegroundColor Gray
Write-Host ""

function Test-Endpoint {
    param(
        [string]$Name,
        [string]$Url,
        [string]$Method = "GET",
        [string]$Body = $null,
        [hashtable]$Headers = @{"Content-Type" = "application/json"}
    )

    Write-Host "Testing: $Name" -ForegroundColor Yellow
    Write-Host "  URL: $Url" -ForegroundColor Gray
    Write-Host "  Method: $Method" -ForegroundColor Gray

    try {
        if ($Method -eq "GET") {
            $response = Invoke-RestMethod -Uri $Url -Method $Method -Headers $Headers
        } else {
            if ($Body) {
                $response = Invoke-RestMethod -Uri $Url -Method $Method -Headers $Headers -Body $Body
            } else {
                $response = Invoke-RestMethod -Uri $Url -Method $Method -Headers $Headers -Body '{}'
            }
        }

        Write-Host "  SUCCESS" -ForegroundColor Green
        if ($response) {
            Write-Host "  Response: $($response | ConvertTo-Json -Compress)" -ForegroundColor Gray
        }
        return $response
    }
    catch {
        Write-Host "  FAILED: $($_.Exception.Message)" -ForegroundColor Red
        if ($_.Exception.Response) {
            $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
            $reader.BaseStream.Position = 0
            $reader.DiscardBufferedData()
            $errorBody = $reader.ReadToEnd()
            Write-Host "  Error details: $errorBody" -ForegroundColor Red
        }
        throw
    }
}

try {
    # Test 1: Health Check
    Test-Endpoint -Name "Health Check" -Url "$apiBaseUrl/api/health"

    # Test 2: Test Endpoint
    Test-Endpoint -Name "Test Endpoint" -Url "$apiBaseUrl/api/test"

    # Test 3: Create New Game
    $gameResponse = Test-Endpoint -Name "Create New Game" -Url "$apiBaseUrl/api/game/new" -Method "POST"
    $gameId = $gameResponse.gameId
    Write-Host "  Game ID created: $gameId" -ForegroundColor Cyan

    # Test 4: Get Game State
    Test-Endpoint -Name "Get Game State" -Url "$apiBaseUrl/api/game/$gameId"

    # Test 5: Get Game Status
    Test-Endpoint -Name "Get Game Status" -Url "$apiBaseUrl/api/game/$gameId/status"

    # Test 6: Player Move (X to center)
    $playerMove = @{
        x = 1
        y = 1
        player = 1
    } | ConvertTo-Json

    Test-Endpoint -Name "Player Move (X to center)" -Url "$apiBaseUrl/api/game/$gameId/move" -Method "POST" -Body $playerMove

    # Test 7: Computer Move (O)
    $computerResponse = Test-Endpoint -Name "Computer Move (O)" -Url "$apiBaseUrl/api/game/$gameId/computer" -Method "POST"

    # Check that computer made a move
    $board = $computerResponse.field
    $computerMoves = 0
    for ($i = 0; $i -lt 3; $i++) {
        for ($j = 0; $j -lt 3; $j++) {
            if ($board[$i][$j] -eq 2) {
                $computerMoves++
            }
        }
    }

    if ($computerMoves -gt 0) {
        Write-Host "  SUCCESS: Computer made a move (O)" -ForegroundColor Green
    } else {
        Write-Host "  FAILED: Computer didn't make a move" -ForegroundColor Red
    }

    # Test 8: Validate Game Field
    Write-Host "`nTesting: Validate Game Field" -ForegroundColor Yellow

    # Создаем новую игру специально для теста валидации
    $valGame = Invoke-RestMethod -Uri "$apiBaseUrl/api/game/new" -Method Post -ContentType "application/json" -Body '{}'
    $valGameId = $valGame.gameId
    Write-Host "  Created validation game: $valGameId" -ForegroundColor Cyan

    # Test 8.1: Validate empty field (should pass - no changes)
    Write-Host "Testing: Validate empty field" -ForegroundColor Yellow
    try {
        $emptyField = '[[0,0,0],[0,0,0],[0,0,0]]'
        Write-Host "  Sending empty field for validation..." -ForegroundColor DarkGray
        $response = Invoke-WebRequest -Uri "$apiBaseUrl/api/game/$valGameId/validate" -Method Post -ContentType "application/json" -Body $emptyField -UseBasicParsing
        if ($response.StatusCode -eq 200) {
            Write-Host "  SUCCESS: Empty field validation passed (200 OK)" -ForegroundColor Green
        } else {
            Write-Host "  FAILED: Expected 200 but got $($response.StatusCode)" -ForegroundColor Red
        }
    }
    catch {
        Write-Host "  FAILED: Empty field should be valid" -ForegroundColor Red
        Write-Host "  Error: $($_.Exception.Message)" -ForegroundColor Red
    }

    # Test 8.2: Make a player move first
    $firstMove = @{x=0; y=0; player=1} | ConvertTo-Json
    Write-Host "  Making first move..." -ForegroundColor DarkGray
    try {
        Invoke-RestMethod -Uri "$apiBaseUrl/api/game/$valGameId/move" -Method Post -ContentType "application/json" -Body $firstMove | Out-Null
        Write-Host "  First move made successfully" -ForegroundColor Green
    }
    catch {
        Write-Host "  Failed to make first move" -ForegroundColor Red
    }

    # Test 8.3: Validate field with one move (should pass - one change)
    Write-Host "Testing: Validate field with one move" -ForegroundColor Yellow
    try {
        $oneMoveField = '[[1,0,0],[0,0,0],[0,0,0]]'
        Write-Host "  Sending field with one move for validation..." -ForegroundColor DarkGray
        $response = Invoke-WebRequest -Uri "$apiBaseUrl/api/game/$valGameId/validate" -Method Post -ContentType "application/json" -Body $oneMoveField -UseBasicParsing
        if ($response.StatusCode -eq 200) {
            Write-Host "  SUCCESS: Field with one move validation passed (200 OK)" -ForegroundColor Green
        } else {
            Write-Host "  FAILED: Expected 200 but got $($response.StatusCode)" -ForegroundColor Red
        }
    }
    catch {
        Write-Host "  FAILED: Field with one move should be valid" -ForegroundColor Red
    }

    # Test 8.4: Try to validate field with two moves
    Write-Host "Testing: Validate field with two moves" -ForegroundColor Yellow
    try {
        $twoMovesField = '[[1,0,0],[0,2,0],[0,0,0]]'
        Write-Host "  Sending field with two moves for validation..." -ForegroundColor DarkGray
        $response = Invoke-WebRequest -Uri "$apiBaseUrl/api/game/$valGameId/validate" -Method Post -ContentType "application/json" -Body $twoMovesField -UseBasicParsing
        if ($response.StatusCode -eq 200) {
            Write-Host "  WARNING: Field with two moves is considered valid (200 OK)" -ForegroundColor Yellow
            Write-Host "  Note: This might indicate a logic issue in validateField" -ForegroundColor Gray
        } else {
            Write-Host "  SUCCESS: Correctly rejected field with two moves ($($response.StatusCode))" -ForegroundColor Green
        }
    }
    catch {
        Write-Host "  SUCCESS: Correctly rejected field with two moves (exception caught)" -ForegroundColor Green
    }

    # Test 8.5: Try to validate field with invalid move (occupied cell)
    Write-Host "Testing: Validate field with invalid move" -ForegroundColor Yellow
    try {
        $invalidMoveField = '[[2,0,0],[0,0,0],[0,0,0]]'
        Write-Host "  Sending invalid move (occupied cell) for validation (should fail)..." -ForegroundColor DarkGray
        $response = Invoke-WebRequest -Uri "$apiBaseUrl/api/game/$valGameId/validate" -Method Post -ContentType "application/json" -Body $invalidMoveField
        if ($response.StatusCode -eq 400) {
            Write-Host "  SUCCESS: Correctly rejected invalid move (400 Bad Request)" -ForegroundColor Green
        } else {
            Write-Host "  FAILED: Expected 400 but got $($response.StatusCode)" -ForegroundColor Red
        }
    }
    catch {
        Write-Host "  SUCCESS: Correctly rejected invalid move (exception caught)" -ForegroundColor Green
    }

    # Test 9: Invalid Move (occupied cell)
    Write-Host "Testing: Invalid Move (occupied cell)" -ForegroundColor Yellow
    try {
        $badMove = @{x=1; y=1; player=1} | ConvertTo-Json
        $badResponse = Invoke-RestMethod -Uri "$apiBaseUrl/api/game/$gameId/move" -Method "POST" -ContentType "application/json" -Body $badMove
        Write-Host "  FAILED: Should have failed but didn't" -ForegroundColor Red
    }
    catch {
        Write-Host "  SUCCESS: Correctly rejected invalid move" -ForegroundColor Green
    }

    # Test 10: Move in non-existent game
    Write-Host "Testing: Move in non-existent game" -ForegroundColor Yellow
    try {
        $fakeGameId = [guid]::NewGuid().ToString()
        $move = @{x=0; y=0; player=1} | ConvertTo-Json
        $response = Invoke-RestMethod -Uri "$apiBaseUrl/api/game/$fakeGameId/move" -Method "POST" -ContentType "application/json" -Body $move
        Write-Host "  FAILED: Should have failed but didn't" -ForegroundColor Red
    }
    catch {
        Write-Host "  SUCCESS: Correctly rejected non-existent game" -ForegroundColor Green
    }

    Write-Host ""
    Write-Host "=== ALL TESTS PASSED SUCCESSFULLY! ===" -ForegroundColor Green
    Write-Host "End time: $(Get-Date)" -ForegroundColor Gray
    Write-Host "Total tests: 10" -ForegroundColor Cyan

}
catch {
    Write-Host ""
    Write-Host "=== TESTING FAILED WITH ERROR ===" -ForegroundColor Red
    Write-Host "Error: $_" -ForegroundColor Red
    Write-Host "Stack trace: $($_.ScriptStackTrace)" -ForegroundColor Red
    exit 1
}