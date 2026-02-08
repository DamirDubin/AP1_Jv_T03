# Исправленный test-api.ps1
$ErrorActionPreference = "Continue"
$apiBaseUrl = "http://localhost:8080"

Write-Host "=== Tic-Tac-Toe API Tests ===" -ForegroundColor Green
Write-Host "API Base URL: $apiBaseUrl" -ForegroundColor Cyan
Write-Host "Start time: $(Get-Date)" -ForegroundColor Gray
Write-Host ""

# Функция для преобразования поля в массив массивов
function ConvertTo-IntArray {
    param($field)

    $result = @()

    if ($field -eq $null) {
        return $result
    }

    foreach ($row in $field) {
        if ($row -is [string]) {
            # Разделяем строку по пробелам
            $rowArray = $row -split ' ' | ForEach-Object { [int]$_ }
            $result += ,@($rowArray)
        }
        elseif ($row -is [Array]) {
            $result += ,@($row)
        }
        else {
            Write-Host "  WARNING: Unknown field format: $($row.GetType())" -ForegroundColor Yellow
            $result += ,@(0,0,0)
        }
    }

    return $result
}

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
        return $null
    }
}

try {
    # Test 1: Health Check
    Test-Endpoint -Name "Health Check" -Url "$apiBaseUrl/api/health"

    # Test 2: Test Endpoint
    Test-Endpoint -Name "Test Endpoint" -Url "$apiBaseUrl/api/test"

    # Test 3: Create New Game (player starts to avoid computer occupying center)
    Write-Host "Creating game where PLAYER starts first..." -ForegroundColor Cyan
    $gameRequest = @{computerStarts = $false} | ConvertTo-Json
    $gameResponse = Test-Endpoint -Name "Create New Game (Player starts)" -Url "$apiBaseUrl/api/game/new" -Method "POST" -Body $gameRequest

    if (-not $gameResponse) {
        throw "Failed to create game"
    }

    $gameId = $gameResponse.gameId
    Write-Host "  Game ID created: $gameId" -ForegroundColor Cyan

    # Test 4: Get Game State
    Test-Endpoint -Name "Get Game State" -Url "$apiBaseUrl/api/game/$gameId"

    # Test 5: Get Game Status
    Test-Endpoint -Name "Get Game Status" -Url "$apiBaseUrl/api/game/$gameId/status"

    # Test 6: Player Move (X to top-left corner - 0,0 since player starts first)
    $playerMove = @{
        x = 0
        y = 0
        player = 1
    } | ConvertTo-Json

    Test-Endpoint -Name "Player Move (X to top-left)" -Url "$apiBaseUrl/api/game/$gameId/move" -Method "POST" -Body $playerMove

    # Test 7: Computer Move (O)
    $computerResponse = Test-Endpoint -Name "Computer Move (O)" -Url "$apiBaseUrl/api/game/$gameId/computer" -Method "POST"

    if ($computerResponse) {
        # Check that computer made a move
        $field = $computerResponse.gameField.field
        if ($field -eq $null) {
            $field = $computerResponse.field
        }

        $board = ConvertTo-IntArray -field $field
        $computerMoves = 0

        if ($board.Count -ge 3) {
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
                Write-Host "  WARNING: Computer didn't make a move (maybe game ended?)" -ForegroundColor Yellow
            }
        } else {
            Write-Host "  WARNING: Could not parse board" -ForegroundColor Yellow
        }
    }

    # Test 8: Validate Game Field
    Write-Host "`n=== VALIDATION TESTS ===" -ForegroundColor Cyan

    # Создаем новую игру специально для теста валидации
    Write-Host "Creating new game for validation tests (computer does NOT start)..." -ForegroundColor Cyan
    $valGameRequest = @{computerStarts = $false} | ConvertTo-Json
    $valGame = Test-Endpoint -Name "Create validation game" -Url "$apiBaseUrl/api/game/new" -Method "POST" -Body $valGameRequest

    if (-not $valGame) {
        Write-Host "Failed to create validation game, skipping validation tests" -ForegroundColor Red
    } else {
        $valGameId = $valGame.gameId
        Write-Host "  Created validation game: $valGameId" -ForegroundColor Cyan

        # Test 8.1: Validate empty field (should pass - no changes)
        Write-Host "`nTesting: Validate empty field" -ForegroundColor Yellow
        try {
            $emptyField = @{field = @(@(0,0,0), @(0,0,0), @(0,0,0))} | ConvertTo-Json
            $response = Invoke-RestMethod -Uri "$apiBaseUrl/api/game/$valGameId/validate" -Method Post -ContentType "application/json" -Body $emptyField
            Write-Host "  SUCCESS: Empty field validation passed (200 OK)" -ForegroundColor Green
        }
        catch {
            Write-Host "  FAILED: Empty field should be valid" -ForegroundColor Red
            Write-Host "  Error: $($_.Exception.Message)" -ForegroundColor Red
        }

        # Test 8.2: Make a player move first
        Write-Host "`nMaking first move in validation game..." -ForegroundColor DarkGray
        $firstMove = @{x=0; y=0; player=1} | ConvertTo-Json
        $moveResult = Test-Endpoint -Name "First move" -Url "$apiBaseUrl/api/game/$valGameId/move" -Method "POST" -Body $firstMove

        if ($moveResult) {
            Write-Host "  First move made successfully" -ForegroundColor Green

            # Test 8.3: Validate field with one move (should pass - one change)
            Write-Host "`nTesting: Validate field with one move" -ForegroundColor Yellow
            try {
                $oneMoveField = @{field = @(@(1,0,0), @(0,0,0), @(0,0,0))} | ConvertTo-Json
                $response = Invoke-RestMethod -Uri "$apiBaseUrl/api/game/$valGameId/validate" -Method Post -ContentType "application/json" -Body $oneMoveField
                Write-Host "  SUCCESS: Field with one move validation passed (200 OK)" -ForegroundColor Green
            }
            catch {
                Write-Host "  FAILED: Field with one move should be valid" -ForegroundColor Red
            }
        }
    }

    # Test 9: Invalid Move (occupied cell) - using the original game
    Write-Host "`n=== ERROR HANDLING TESTS ===" -ForegroundColor Cyan

    # First check current state
    $currentState = Test-Endpoint -Name "Check current game state" -Url "$apiBaseUrl/api/game/$gameId" -Method "GET"

    if ($currentState) {
        Write-Host "Current board state for error testing:" -ForegroundColor Gray
        $field = $currentState.gameField.field
        if ($field -eq $null) {
            $field = $currentState.field
        }

        $board = ConvertTo-IntArray -field $field

        if ($board.Count -ge 3) {
            for ($i = 0; $i -lt 3; $i++) {
                Write-Host "  Row $i : $($board[$i] -join ' ')" -ForegroundColor Gray
            }

            # Test 9.1: Try to move to an occupied cell
            Write-Host "`nTesting: Invalid Move (occupied cell)" -ForegroundColor Yellow

            # Find an occupied cell
            $occupiedX = -1
            $occupiedY = -1

            for ($i = 0; $i -lt 3; $i++) {
                for ($j = 0; $j -lt 3; $j++) {
                    if ($board[$i][$j] -ne 0) {
                        $occupiedX = $i
                        $occupiedY = $j
                        break
                    }
                }
                if ($occupiedX -ne -1) { break }
            }

            if ($occupiedX -ne -1) {
                $badMove = @{x=$occupiedX; y=$occupiedY; player=1} | ConvertTo-Json
                $badResult = Test-Endpoint -Name "Move to occupied cell ($occupiedX,$occupiedY)" -Url "$apiBaseUrl/api/game/$gameId/move" -Method "POST" -Body $badMove

                if (-not $badResult) {
                    Write-Host "  SUCCESS: Correctly rejected invalid move to occupied cell" -ForegroundColor Green
                } else {
                    Write-Host "  FAILED: Should have failed but didn't" -ForegroundColor Red
                }
            } else {
                Write-Host "  SKIPPED: No occupied cells found" -ForegroundColor Yellow
            }
        } else {
            Write-Host "  WARNING: Could not parse board for error testing" -ForegroundColor Yellow
        }
    }

    # Test 10: Move in non-existent game
    Write-Host "`nTesting: Move in non-existent game" -ForegroundColor Yellow
    $fakeGameId = [guid]::NewGuid().ToString()
    $move = @{x=0; y=0; player=1} | ConvertTo-Json
    $nonExistentResult = Test-Endpoint -Name "Move in fake game" -Url "$apiBaseUrl/api/game/$fakeGameId/move" -Method "POST" -Body $move

    if (-not $nonExistentResult) {
        Write-Host "  SUCCESS: Correctly rejected non-existent game" -ForegroundColor Green
    } else {
        Write-Host "  FAILED: Should have failed but didn't" -ForegroundColor Red
    }

    # Test 11: Test the combined move endpoint
    Write-Host "`n=== COMBINED MOVE TEST ===" -ForegroundColor Cyan
    Write-Host "Creating new game for combined move test..." -ForegroundColor Cyan

    # ЯВНО указываем, что начинает игрок, чтобы избежать хода компьютера
    $gameRequest = @{computerStarts = $false} | ConvertTo-Json
    $combinedGame = Test-Endpoint -Name "Create game for combined move" -Url "$apiBaseUrl/api/game/new" -Method "POST" -Body $gameRequest

    if ($combinedGame) {
        $combinedGameId = $combinedGame.gameId
        Write-Host "  Game ID: $combinedGameId" -ForegroundColor Cyan
        Write-Host "  Computer started: $($combinedGame.computerStarts)" -ForegroundColor Cyan

        # Получаем текущее состояние - должно быть пустое поле
        $currentState = Test-Endpoint -Name "Get current state for combined move" -Url "$apiBaseUrl/api/game/$combinedGameId" -Method "GET"

        if ($currentState -and $currentState.currentPlayer -eq 1) {
            # Делаем комбинированный ход
            Write-Host "`nTesting: Combined move (player + computer)" -ForegroundColor Yellow

            # Отправляем поле с ходом игрока
            $combinedMove = @{field = @(@(1,0,0), @(0,0,0), @(0,0,0))} | ConvertTo-Json
            $combinedResult = Test-Endpoint -Name "Combined move" -Url "$apiBaseUrl/api/game/$combinedGameId" -Method "POST" -Body $combinedMove

            if ($combinedResult) {
                Write-Host "  SUCCESS: Combined move completed" -ForegroundColor Green
                Write-Host "  Current player after combined move: $($combinedResult.currentPlayer)" -ForegroundColor Gray

                # Выводим итоговое поле
                $finalField = $combinedResult.gameField.field
                if (-not $finalField) { $finalField = $combinedResult.field }
                $board = ConvertTo-IntArray -field $finalField

                Write-Host "  Final field:" -ForegroundColor Gray
                for ($i = 0; $i -lt 3; $i++) {
                    Write-Host "    $($board[$i] -join ' ')" -ForegroundColor Gray
                }
            }
        } else {
            Write-Host "  SKIPPED: Not player's turn or could not get game state" -ForegroundColor Yellow
        }
    }

    Write-Host ""
    Write-Host "=== ALL TESTS COMPLETED! ===" -ForegroundColor Green
    Write-Host "End time: $(Get-Date)" -ForegroundColor Gray
    Write-Host "Note: Some tests may have failed due to game logic - check results above" -ForegroundColor Cyan

}
catch {
    Write-Host ""
    Write-Host "=== TESTING FAILED WITH ERROR ===" -ForegroundColor Red
    Write-Host "Error: $_" -ForegroundColor Red
    Write-Host "Stack trace: $($_.ScriptStackTrace)" -ForegroundColor Red
    exit 1
}