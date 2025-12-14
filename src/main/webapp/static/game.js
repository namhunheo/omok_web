const roomId = window.__ROOM_ID__;
const nickname = localStorage.getItem("nickname") || "guest";

const ws = new WebSocket(`ws://${location.host}${location.pathname.replace(/\/room.*/, '')}/ws`);

ws.onopen = () => {
  ws.send(JSON.stringify({ type: "JOIN_ROOM", roomId, nickname }));
};

ws.onmessage = (ev) => {
  const msg = JSON.parse(ev.data);
  if (msg.type === "GAME_STATE") render(msg.game);
  if (msg.type === "ERROR") alert(msg.message);
  if (msg.type === "GAME_OVER") alert(`Winner: ${msg.winner}`);
};

const canvas = document.getElementById("board");
const ctx = canvas.getContext("2d");

canvas.addEventListener("click", (e) => {
  const rect = canvas.getBoundingClientRect();
  const px = e.clientX - rect.left;
  const py = e.clientY - rect.top;

  const cellSize = canvas.width / 15;
  const x = Math.floor(px / cellSize);
  const y = Math.floor(py / cellSize);

  ws.send(JSON.stringify({ type: "PLACE_STONE", roomId, x, y }));
});

function render(game) {
  // 최소 렌더: 격자 + 돌
  ctx.clearRect(0, 0, canvas.width, canvas.height);

  const cell = canvas.width / 15;

  // grid
  for (let i = 0; i < 15; i++) {
    ctx.beginPath(); ctx.moveTo(cell/2, cell/2 + i*cell); ctx.lineTo(canvas.width - cell/2, cell/2 + i*cell); ctx.stroke();
    ctx.beginPath(); ctx.moveTo(cell/2 + i*cell, cell/2); ctx.lineTo(cell/2 + i*cell, canvas.height - cell/2); ctx.stroke();
  }

  // stones: game.board[y][x] = "BLACK" | "WHITE" | "EMPTY"
  for (let y = 0; y < 15; y++) for (let x = 0; x < 15; x++) {
    const s = game.board[y][x];
    if (s === "EMPTY") continue;
    ctx.beginPath();
    ctx.arc(cell/2 + x*cell, cell/2 + y*cell, cell*0.35, 0, Math.PI*2);
    ctx.fillStyle = (s === "BLACK") ? "black" : "white";
    ctx.fill();
    ctx.stroke();
  }
}
