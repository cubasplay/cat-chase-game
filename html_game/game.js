const canvas = document.getElementById('gameCanvas');
const ctx = canvas.getContext('2d');

const TILE_SIZE = 40;
const COLS = canvas.width / TILE_SIZE; // 20
const ROWS = canvas.height / TILE_SIZE; // 15

// Tile Types
const TILE_FLOOR = 0;
const TILE_WALL = 1;
const TILE_SLAB = 2;

// Entities for Editor (Overlay identifiers)
const EDITOR_PLAYER = 3;
const EDITOR_EGG = 4;

// Colors
const COLORS = {
    [TILE_FLOOR]: '#3a3a3a', // Dark grey floor
    [TILE_WALL]: '#888',     // Grey wall
    [TILE_SLAB]: '#554433'   // Brownish slab
};

// Game State
let grid = [];
let player = { x: 1, y: 1 };
let egg = { x: 3, y: 3, state: 'UP', cracks: 0 }; // state: UP, H, V

// Modes
let isEditor = false;
let selectedTile = TILE_WALL;

// Animation
let lastTime = 0;
let isMoving = false;
let activeAnimation = null;

function handleInput(e) {
    if (isEditor) return;
    if (isMoving) return;

    let dx = 0;
    let dy = 0;

    switch(e.key) {
        case 'ArrowUp': case 'w': case 'W': dy = -1; break;
        case 'ArrowDown': case 's': case 'S': dy = 1; break;
        case 'ArrowLeft': case 'a': case 'A': dx = -1; break;
        case 'ArrowRight': case 'd': case 'D': dx = 1; break;
        default: return;
    }

    tryMovePlayer(dx, dy);
}

function tryMovePlayer(dx, dy) {
    const targetX = player.x + dx;
    const targetY = player.y + dy;

    // Check bounds
    if (targetX < 0 || targetX >= COLS || targetY < 0 || targetY >= ROWS) return;

    // Check Walls
    if (grid[targetY][targetX] === TILE_WALL) return;

    // Check Egg
    if (targetX === egg.x && targetY === egg.y) {
        if (pushEgg(dx, dy)) {
            player.x = targetX;
            player.y = targetY;
        }
    } else {
        player.x = targetX;
        player.y = targetY;
    }
}

function pushEgg(dx, dy) {
    const nextX = egg.x + dx;
    const nextY = egg.y + dy;

    // Check bounds and walls for the immediate next tile
    if (nextX < 0 || nextX >= COLS || nextY < 0 || nextY >= ROWS) return false;
    if (grid[nextY][nextX] === TILE_WALL) return false;

    // State Transitions
    if (egg.state === 'UP') {
        // Push UP -> Falls
        egg.x = nextX;
        egg.y = nextY;
        egg.cracks++;

        if (dx !== 0) egg.state = 'LYING_H'; // Pushed horizontally -> lies horizontally
        else egg.state = 'LYING_V'; // Pushed vertically -> lies vertically

        checkCracks();
        return true;
    }
    else if (egg.state === 'LYING_H') {
        if (dx !== 0) {
            // Push from narrow side (Left/Right) -> Stands UP
            egg.x = nextX;
            egg.y = nextY;
            egg.state = 'UP';
            return true;
        } else {
            // Push from broad side (Up/Down) -> Roll
            return startRolling(dx, dy);
        }
    }
    else if (egg.state === 'LYING_V') {
        if (dy !== 0) {
             // Push from narrow side (Up/Down) -> Stands UP
            egg.x = nextX;
            egg.y = nextY;
            egg.state = 'UP';
            return true;
        } else {
            // Push from broad side (Left/Right) -> Roll
            return startRolling(dx, dy);
        }
    }

    return false;
}

function checkCracks() {
    if (egg.cracks >= 3) {
        breakEgg("Too many cracks!");
    }
}

function breakEgg(reason) {
    console.log("Egg Broken: " + reason);
    const status = document.getElementById('status');

    // Win Check: Is the egg currently on a SLAB?
    if (grid[egg.y][egg.x] === TILE_SLAB) {
        if (status) {
            status.innerText = "VICTORY! Egg broken on slab.";
            status.style.color = '#4f4';
        }
        // Delay longer for victory
        setTimeout(() => {
            resetLevel();
            if (status) status.innerText = "";
        }, 3000);
    } else {
        if (status) {
            status.innerText = "FAILED! " + reason;
            status.style.color = '#f44';
        }
        setTimeout(() => {
            resetLevel();
            if (status) status.innerText = "";
        }, 1000);
    }
}

function resetLevel() {
    egg.x = 3;
    egg.y = 3;
    egg.state = 'UP';
    egg.cracks = 0;
    player.x = 1;
    player.y = 1;
}

function startRolling(dx, dy) {
    let distance = 0;
    let hitWall = false;
    let currentX = egg.x;
    let currentY = egg.y;

    // Simulate movement up to 3 tiles
    for (let i = 1; i <= 3; i++) {
        const checkX = egg.x + dx * i;
        const checkY = egg.y + dy * i;

        // Bounds
        if (checkX < 0 || checkX >= COLS || checkY < 0 || checkY >= ROWS) {
            hitWall = true;
            break;
        }
        // Wall
        if (grid[checkY][checkX] === TILE_WALL) {
            hitWall = true;
            break;
        }

        distance = i;
        currentX = checkX;
        currentY = checkY;
    }

    if (distance === 0 && hitWall) {
        // Immediate break if pushing directly into wall
        breakEgg("Pushed directly into wall!");
        return true;
    }

    const oldX = egg.x;
    const oldY = egg.y;

    // Update Logical Position
    egg.x = currentX;
    egg.y = currentY;

    // Start Animation
    activeAnimation = {
        type: 'ROLL',
        entity: 'egg',
        startX: oldX,
        startY: oldY,
        targetX: currentX,
        targetY: currentY,
        startTime: null,
        duration: 150 * distance,
        hitWall: hitWall
    };
    isMoving = true;

    return true;
}

window.addEventListener('keydown', handleInput);

canvas.addEventListener('mousedown', (e) => {
    if (!isEditor) return;

    const rect = canvas.getBoundingClientRect();
    const x = Math.floor((e.clientX - rect.left) / TILE_SIZE);
    const y = Math.floor((e.clientY - rect.top) / TILE_SIZE);

    if (x < 0 || x >= COLS || y < 0 || y >= ROWS) return;

    if (selectedTile === EDITOR_PLAYER) {
        player.x = x;
        player.y = y;
    } else if (selectedTile === EDITOR_EGG) {
        egg.x = x;
        egg.y = y;
        egg.state = 'UP';
        egg.cracks = 0;
    } else {
        grid[y][x] = selectedTile;
    }
});

function initGrid() {
    grid = [];
    for (let y = 0; y < ROWS; y++) {
        let row = [];
        for (let x = 0; x < COLS; x++) {
            // Create a border of walls
            if (x === 0 || x === COLS - 1 || y === 0 || y === ROWS - 1) {
                row.push(TILE_WALL);
            } else {
                row.push(TILE_FLOOR);
            }
        }
        grid.push(row);
    }

    // Test setup
    grid[5][5] = TILE_SLAB;
    grid[5][6] = TILE_WALL;
}

function drawRect(x, y, color) {
    ctx.fillStyle = color;
    ctx.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
    ctx.strokeStyle = '#222';
    ctx.strokeRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
}

function drawCircle(x, y, color, scale = 0.8) {
    ctx.fillStyle = color;
    ctx.beginPath();
    const cx = (x + 0.5) * TILE_SIZE;
    const cy = (y + 0.5) * TILE_SIZE;
    ctx.arc(cx, cy, (TILE_SIZE / 2) * scale, 0, Math.PI * 2);
    ctx.fill();
}

function draw() {
    ctx.clearRect(0, 0, canvas.width, canvas.height);

    // Draw Grid
    for (let y = 0; y < ROWS; y++) {
        for (let x = 0; x < COLS; x++) {
            const tile = grid[y][x];
            drawRect(x, y, COLORS[tile] || '#000');

            // Draw Slab marker
            if (tile === TILE_SLAB) {
                ctx.fillStyle = '#aa8866';
                ctx.fillRect((x + 0.25) * TILE_SIZE, (y + 0.25) * TILE_SIZE, TILE_SIZE * 0.5, TILE_SIZE * 0.5);
            }
        }
    }

    // Draw Player
    drawCircle(player.x, player.y, '#4488ff');

    // Draw Egg
    let eggDrawX = egg.x;
    let eggDrawY = egg.y;

    if (activeAnimation && activeAnimation.entity === 'egg') {
        // Interpolate
        const p = activeAnimation.progress || 0;
        eggDrawX = activeAnimation.startX + (activeAnimation.targetX - activeAnimation.startX) * p;
        eggDrawY = activeAnimation.startY + (activeAnimation.targetY - activeAnimation.startY) * p;
    }

    // Simple representation for now
    let eggColor = '#fff';
    if (egg.state === 'UP') eggColor = '#fff';
    else eggColor = '#ddd'; // Slightly darker if lying

    // Visual cracks
    if (egg.cracks > 0) {
        // Determine color based on cracks? Or just simple overlay logic later
        if (egg.cracks === 1) eggColor = '#eee';
        if (egg.cracks === 2) eggColor = '#ccc';
    }

    drawCircle(eggDrawX, eggDrawY, eggColor, egg.state === 'UP' ? 0.7 : 0.9);

    // Draw Editor Overlay
    if (isEditor) {
        ctx.strokeStyle = 'yellow';
        ctx.lineWidth = 2;
        ctx.strokeRect(0, 0, canvas.width, canvas.height);
        ctx.lineWidth = 1;
    }
}

function update(timestamp) {
    if (activeAnimation) {
        if (!activeAnimation.startTime) activeAnimation.startTime = timestamp;
        const elapsed = timestamp - activeAnimation.startTime;
        const progress = Math.min(elapsed / activeAnimation.duration, 1);

        activeAnimation.progress = progress;

        if (progress >= 1) {
            // Animation Finished
            const hitWall = activeAnimation.hitWall;
            activeAnimation = null;
            isMoving = false;

            if (hitWall) {
                breakEgg("Hit a wall while rolling!");
            }
        }
    }
}

function loop(timestamp) {
    const dt = timestamp - lastTime;
    lastTime = timestamp;

    update(timestamp);
    draw();

    requestAnimationFrame(loop);
}

// Start
initGrid();
requestAnimationFrame(loop);

// Expose functions for UI
window.selectTile = (type) => {
    selectedTile = type;
    // Update UI active state logic here if needed
    const buttons = document.querySelectorAll('.palette button');
    buttons.forEach((btn, idx) => {
         if (idx === type) btn.classList.add('active');
         else btn.classList.remove('active');
    });
};

window.toggleMode = () => {
    isEditor = !isEditor;
    document.getElementById('editor-ui').style.display = isEditor ? 'block' : 'none';
    document.getElementById('mode-toggle').innerText = isEditor ? 'Play Mode' : 'Edit Mode';

    // If switching to play mode, maybe reset level or something?
    // For now just toggle.
};

window.exportLevel = () => {
    const data = {
        grid: grid,
        player: { x: player.x, y: player.y },
        egg: { x: egg.x, y: egg.y }
    };
    const json = JSON.stringify(data);
    console.log(json);
    alert("Level data printed to console. Copy it from there!");
};

window.importLevel = () => {
    const json = prompt("Paste level data here:");
    if (!json) return;
    try {
        const data = JSON.parse(json);
        if (data.grid && data.player && data.egg) {
            grid = data.grid;
            player.x = data.player.x;
            player.y = data.player.y;
            egg.x = data.egg.x;
            egg.y = data.egg.y;
            // Reset state
            egg.state = 'UP';
            egg.cracks = 0;
            console.log("Level Loaded");
        } else {
            alert("Invalid Level Data Structure");
        }
    } catch (e) {
        alert("Invalid JSON");
        console.error(e);
    }
};

console.log("Game Engine Loaded");
