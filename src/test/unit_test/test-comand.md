===== БАЗОВЫЕ КОМАНДЫ =====

# Проверка сервера
curl.exe -X GET "http://localhost:8080/api/health"

# Тестовый эндпоинт
curl.exe -X GET "http://localhost:8080/api/test"

===== СОЗДАНИЕ ИГРЫ =====
$gameId = "5dd644a4-5cb1-4837-8974-b9038a6e65fe"

# Случайный первый ход
curl.exe -X POST "http://localhost:8080/api/game/new" -H "Content-Type: application/json" -d "{}"

# Компьютер начинает (вариант 1)
curl -X POST "http://localhost:8080/api/game/new" -H "Content-Type: application/json" -d "{""computerStarts"": true}"
Invoke-RestMethod -Uri "http://localhost:8080/api/game/new" -Method Post -Body (@{computerStarts = $true} | ConvertTo-Json) -ContentType "application/json"

# Игрок начинает
curl -X POST "http://localhost:8080/api/game/new" -H "Content-Type: application/json" -d "{""computerStarts"": false}"
Invoke-RestMethod -Uri "http://localhost:8080/api/game/new" -Method Post -Body (@{computerStarts = $false} | ConvertTo-Json) -ContentType "application/json"
===== ХОДЫ (замените YOUR_GAME_ID) =====

# Ход игрока:
curl -X POST "http://localhost:8080/api/game/YOUR_GAME_ID/move" -H "Content-Type: application/json" -d "{""x"": 0, ""y"": 0, ""player"": 1}"

$body = @{
x = 0  # координата X (0-2)
y = 0  # координата Y (0-2)
player = 1  # всегда 1 для игрока
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/game/$gameId/move" -Method Post -Body $body -ContentType "application/json"

# Ход компьютера
curl -X POST "http://localhost:8080/api/game/YOUR_GAME_ID/computer"
Invoke-RestMethod -Uri "http://localhost:8080/api/game/$gameId/computer" -Method Post

===== ИНФОРМАЦИЯ ОБ ИГРЕ =====

# Получить состояние игры
curl -X GET "http://localhost:8080/api/game/YOUR_GAME_ID"

$gameId = "80c0b855-c6ff-462c-9449-d4c4aeb2744d"
Invoke-RestMethod -Uri "http://localhost:8080/api/game/$gameId" -Method Get

# Получить статус игры
curl -X GET "http://localhost:8080/api/game/YOUR_GAME_ID/status"
$gameId = "c830bbe9-f56b-45b0-a6ab-139ef34c3b9b"
Invoke-RestMethod -Uri "http://localhost:8080/api/game/$gameId/status" -Method Get

===== КОМБИНИРОВАННЫЙ ХОД =====

curl -X POST "http://localhost:8080/api/game/YOUR_GAME_ID" -H "Content-Type: application/json" -d "{""field"": [[1,0,0],[0,0,0],[0,0,0]]}"
$body = @{
field = @(
@(1, 0, 0),
@(0, 2, 0),
@(1, 0, 0)
)
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/game/$gameId" -Method Post -Body $body -ContentType "application/json"

===== ВАЛИДАЦИЯ =====

curl.exe -X POST "http://localhost:8080/api/game/YOUR_GAME_ID/validate" -H "Content-Type: application/json" -d "{""field"": [[1,0,0],[0,0,0],[0,0,0]]}"

$body = @{
field = @(
@(1, 0, 0),
@(0, 2, 0),
@(0, 0, 0)
)
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/game/$gameId/validate" -Method Post -Body $body -ContentType "application/json"