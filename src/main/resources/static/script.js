let currentGameId = null;
let gameActive = false;
let isMakingMove = false;

// DOM элементы
const gameBoard = document.getElementById('gameBoard');
const statusDiv = document.getElementById('status');
const newGameBtn = document.getElementById('newGameBtn');
const restartBtn = document.getElementById('restartBtn');

// Инициализация
document.addEventListener('DOMContentLoaded', () => {
    createBoard();
    enableBoard(false);

    // Назначение обработчиков событий
    newGameBtn.addEventListener('click', startNewGame);
    restartBtn.addEventListener('click', restartGame);
});

// Создаем игровое поле
function createBoard() {
    gameBoard.innerHTML = '';

    for (let i = 0; i < 3; i++) {
        for (let j = 0; j < 3; j++) {
            const cell = document.createElement('div');
            cell.className = 'cell';
            cell.dataset.row = i;
            cell.dataset.col = j;
            cell.textContent = '';
            cell.addEventListener('click', () => makeMove(i, j));
            gameBoard.appendChild(cell);
        }
    }
}

// Начать новую игру
async function startNewGame() {
    try {
        console.log("1. Отправляем запрос на создание игры...");

        const response = await fetch('http://localhost:8080/api/game/new', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({})
        });

        console.log("2. Ответ получен, статус:", response.status);

        if (!response.ok) {
            throw new Error('Ошибка при создании игры');
        }

        const game = await response.json();
        console.log("3. Данные игры:", game);

        // Используем новую структуру данных
        currentGameId = game.gameId || game.id;
        console.log("4. Текущий gameId установлен как:", currentGameId);

        gameActive = true;

        // Определяем, кто начал игру
        let statusMessage = 'Ваш ход! Вы играете за X';
        let computerStarted = game.computerStarted || false;

        // Обновляем поле
        updateBoardFromResponse(game);

        const currentPlayer = game.currentPlayer || game.currentPlayer;

        if (computerStarted) {
            if (currentPlayer === 1) {
                // Сейчас ход игрока
                statusMessage = 'Компьютер начал игру. Теперь ваш ход!';
                updateStatus(statusMessage);
                enableBoard(true); // Разрешаем игроку ходить
            } else {
                // На всякий случай, если что-то пошло не так
                statusMessage = 'Компьютер начал игру. Ждите...';
                updateStatus(statusMessage);
                enableBoard(false);
            }
        } else {
            // Игрок начинает первым
            statusMessage = 'Ваш ход! Вы играете за X';
            updateStatus(statusMessage);
            enableBoard(true); // Разрешаем игроку ходить сразу
        }

         newGameBtn.disabled = true;
         restartBtn.disabled = false;

         console.log("7. Игра начата успешно!");

    } catch (error) {
        console.error("Ошибка в startNewGame:", error);
        updateStatus('Ошибка: ' + error.message);
    }
}

// Сделать ход
async function makeMove(row, col) {
    // Блокируем если уже делаем ход
    if (!gameActive || !currentGameId || isMakingMove) return;

    isMakingMove = true;

    // Проверяем что клетка пустая
    const cell = document.querySelector(`.cell[data-row="${row}"][data-col="${col}"]`);
    if (cell.textContent !== '') {
            isMakingMove = false;
            return;
        }

    // Отключаем поле на время обработки
    enableBoard(false);
    updateStatus('Ход обрабатывается...');

    try {
        console.log(`Делаем ход на (${row}, ${col})`);

        // Отправляем ход игрока через новый эндпоинт /api/game/{gameId}/move
        const moveData = {
            x: row,  // Внимание! В API x может быть строкой или числом
            y: col,  // Внимание! В API y может быть строкой или числом
            player: 1
        };

        console.log("Отправляем данные:", moveData);

        const response = await fetch(`http://localhost:8080/api/game/${currentGameId}/move`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(moveData)
            });

            console.log("Ответ получен, статус:", response.status);

            // Проверяем статус ответа
            if (response.status === 400) {
                const errorData = await response.json();
                throw new Error(errorData.message || 'Ошибка хода');
            }

            if (!response.ok) {
                throw new Error(`Ошибка при отправке хода: ${response.status}`);
            }

            const gameState = await response.json();
            console.log("Состояние игры после хода игрока:", gameState);

            // Обновляем доску
            updateBoardFromResponse(gameState);

            // Проверяем статус игры
            if (gameState.status && gameState.status.includes("WIN")) {
                if (gameState.status === "PLAYER_WIN" || gameState.winner === 1) {
                    endGame(1, "🎉 Вы победили!");
                } else if (gameState.status === "COMPUTER_WIN" || gameState.winner === 2) {
                    endGame(2, "😞 Компьютер победил");
                }
            } else if (gameState.gameOver || (gameState.status && gameState.status === "DRAW")) {
                endGame(0, "🤝 Ничья!");
            } else {
                // Если игра продолжается, делаем ход компьютера
                updateStatus('Ход компьютера...');
                await computerMove();
            }

        } catch (error) {
            console.error("Ошибка в makeMove:", error);
            updateStatus('Ошибка: ' + error.message);
            enableBoard(true); // Включаем доску обратно при ошибке
        } finally {
            isMakingMove = false;
        }
}

// Ход компьютера
async function computerMove() {
    try {
        console.log("Делаем ход компьютера...");

        const response = await fetch(`http://localhost:8080/api/game/${currentGameId}/computer`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({}) // Пустое тело для запроса
        });

        console.log("Ответ компьютера, статус:", response.status);

        if (!response.ok) {
            throw new Error(`Ошибка при ходе компьютера: ${response.status}`);
        }

        const gameState = await response.json();
        console.log("Состояние игры после хода компьютера:", gameState);

        // Обновляем доску
        updateBoardFromResponse(gameState);

        // Проверяем статус игры
        if (gameState.status && gameState.status.includes("WIN")) {
            if (gameState.status === "PLAYER_WIN" || gameState.winner === 1) {
                endGame(1, "🎉 Вы победили!");
            } else if (gameState.status === "COMPUTER_WIN" || gameState.winner === 2) {
                endGame(2, "😞 Компьютер победил");
            }
        } else if (gameState.gameOver || (gameState.status && gameState.status === "DRAW")) {
            endGame(0, "🤝 Ничья!");
        } else {
            // Если игра продолжается, разрешаем ход игроку
            updateStatus('Ваш ход! Вы играете за X');
            enableBoard(true);
        }

    } catch (error) {
        console.error("Ошибка в computerMove:", error);
        updateStatus('Ошибка: ' + error.message);
        enableBoard(true); // Включаем доску обратно при ошибке
    }
}

// Обновить доску из ответа API (универсальная функция)
function updateBoardFromResponse(gameData) {
    let field;

    // Определяем, в каком формате пришло поле
    if (gameData.gameField && gameData.gameField.field) {
        field = gameData.gameField.field;
    } else if (gameData.field) {
        field = gameData.field;
    } else {
        console.error("Некорректный формат ответа:", gameData);
        return;
    }

    updateBoard(field);
}

// Обновить доску
function updateBoard(field) {
    for (let i = 0; i < 3; i++) {
        for (let j = 0; j < 3; j++) {
            const cell = document.querySelector(`.cell[data-row="${i}"][data-col="${j}"]`);
            if (field[i][j] === 1) {
                cell.textContent = 'X';
                cell.className = 'cell x';
            } else if (field[i][j] === 2) {
                cell.textContent = 'O';
                cell.className = 'cell o';
            } else {
                cell.textContent = '';
                cell.className = 'cell';
            }
        }
    }
}

// Обновить статус
function updateStatus(message) {
    statusDiv.textContent = message;
    statusDiv.className = 'status';
}

// Завершить игру
function endGame(winner, message) {
    gameActive = false;
    isMakingMove = false;

    statusDiv.className = 'status';

    if (winner === 1) {
        statusDiv.textContent = message;
        statusDiv.classList.add('win');
    } else if (winner === 2) {
        statusDiv.textContent = message;
        statusDiv.classList.add('lose');
    } else {
        statusDiv.textContent = message;
        statusDiv.classList.add('draw');
    }

    newGameBtn.disabled = false;
    restartBtn.disabled = false;

    enableBoard(false);
}

// Включить/отключить доску
function enableBoard(enabled) {
    const cells = document.querySelectorAll('.cell');
    cells.forEach(cell => {
        if (enabled && cell.textContent === '') {
            cell.style.opacity = '1';
            cell.style.cursor = 'pointer';
            cell.style.pointerEvents = 'auto';
        } else {
            cell.style.opacity = '0.6';
            cell.style.cursor = 'not-allowed';
            cell.style.pointerEvents = 'none';
        }
    });
}

// Перезапустить игру
function restartGame() {
    if (currentGameId) {
        startNewGame();
    }
}