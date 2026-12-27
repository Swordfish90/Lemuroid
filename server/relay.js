// CuchitoGames relay: lists game rooms and forwards bytes between the host and the guest of a room.
// Endpoints:
//   GET  /rooms                          -> JSON list of open rooms
//   WS   /host?name=&game=&system=&sha=&size=&pass=   -> creates a room; text {"op":"created","id":"ABCD"}
//   WS   /join?id=&pass=&name=           -> joins a room; text {"op":"joined"} or {"op":"error","reason":...}
// While a guest is in a room, binary messages are forwarded unchanged in both directions. The host also gets
// text messages {"op":"peer_joined","name":...} / {"op":"peer_left"}.
const http = require('http');
const { WebSocketServer } = require('ws');

const PORT = parseInt(process.env.PORT || '8080', 10);
const MAX_ROOMS = parseInt(process.env.MAX_ROOMS || '20', 10);
const MAX_MESSAGE = 64 * 1024;
const PING_MS = 15000;

const rooms = new Map(); // id -> { id, host, guest, info, createdAt }

function makeId() {
  const letters = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
  for (;;) {
    let id = '';
    for (let i = 0; i < 4; i++) id += letters[Math.floor(Math.random() * letters.length)];
    if (!rooms.has(id)) return id;
  }
}

const clean = (v, max = 60) => String(v || '').replace(/[\u0000-\u001f]/g, '').slice(0, max);
const send = (ws, obj) => { if (ws && ws.readyState === 1) ws.send(JSON.stringify(obj)); };

const server = http.createServer((req, res) => {
  const url = new URL(req.url, 'http://x');
  if (url.pathname === '/rooms') {
    const list = [...rooms.values()].map((r) => ({
      id: r.id, name: r.info.name, game: r.info.game, system: r.info.system,
      sha: r.info.sha, size: r.info.size, locked: !!r.info.pass, full: !!r.guest,
    }));
    res.writeHead(200, { 'Content-Type': 'application/json', 'Access-Control-Allow-Origin': '*' });
    res.end(JSON.stringify({ rooms: list }));
  } else if (url.pathname === '/') {
    res.writeHead(200); res.end('CuchitoGames relay\n');
  } else {
    res.writeHead(404); res.end();
  }
});

const wss = new WebSocketServer({ noServer: true, maxPayload: MAX_MESSAGE });

server.on('upgrade', (req, socket, head) => {
  const url = new URL(req.url, 'http://x');
  if (url.pathname !== '/host' && url.pathname !== '/join') { socket.destroy(); return; }
  wss.handleUpgrade(req, socket, head, (ws) => onConnection(ws, url));
});

function onConnection(ws, url) {
  ws.alive = true;
  ws.on('pong', () => { ws.alive = true; });
  ws.on('error', () => {});
  if (url.pathname === '/host') hostConnected(ws, url.searchParams);
  else guestConnected(ws, url.searchParams);
}

function hostConnected(ws, q) {
  if (rooms.size >= MAX_ROOMS) { send(ws, { op: 'error', reason: 'server_full' }); ws.close(); return; }
  const id = makeId();
  const room = {
    id, host: ws, guest: null, createdAt: Date.now(),
    info: { name: clean(q.get('name'), 24) || 'Host', game: clean(q.get('game'), 80), system: clean(q.get('system'), 20),
            sha: clean(q.get('sha'), 64), size: clean(q.get('size'), 16), pass: clean(q.get('pass'), 24) },
  };
  rooms.set(id, room);
  send(ws, { op: 'created', id });

  ws.on('message', (data, isBinary) => {
    if (isBinary && room.guest) room.guest.send(data, { binary: true });
  });
  ws.on('close', () => {
    rooms.delete(id);
    if (room.guest) { send(room.guest, { op: 'host_left' }); room.guest.close(); }
  });
}

function guestConnected(ws, q) {
  const room = rooms.get(clean(q.get('id'), 8).toUpperCase());
  if (!room) { send(ws, { op: 'error', reason: 'no_such_room' }); ws.close(); return; }
  if (room.info.pass && room.info.pass !== clean(q.get('pass'), 24)) { send(ws, { op: 'error', reason: 'wrong_password' }); ws.close(); return; }
  if (room.guest) { send(ws, { op: 'error', reason: 'room_full' }); ws.close(); return; }

  room.guest = ws;
  send(ws, { op: 'joined' });
  send(room.host, { op: 'peer_joined', name: clean(q.get('name'), 24) || 'Guest' });

  ws.on('message', (data, isBinary) => {
    if (isBinary && room.host && room.guest === ws) room.host.send(data, { binary: true });
  });
  ws.on('close', () => {
    if (room.guest === ws) { room.guest = null; send(room.host, { op: 'peer_left' }); }
  });
}

// Drop connections that stopped answering (a phone that lost signal never says goodbye).
setInterval(() => {
  for (const ws of wss.clients) {
    if (!ws.alive) { ws.terminate(); continue; }
    ws.alive = false;
    ws.ping();
  }
}, PING_MS);

server.listen(PORT, () => console.log(`relay listening on ${PORT}`));
module.exports = { server };
