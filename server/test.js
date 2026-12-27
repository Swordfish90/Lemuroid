const WebSocket = require('ws');
const assert = require('assert');
process.env.PORT = '18080';
require('./relay.js');
const base = 'ws://localhost:18080';
const wait = (ms) => new Promise((r) => setTimeout(r, ms));
const open = (u) => new Promise((res) => { const ws = new WebSocket(u); ws.msgs = []; ws.on('message', (d, b) => ws.msgs.push(b ? d : JSON.parse(d.toString()))); ws.on('open', () => res(ws)); });
(async () => {
  await wait(200);
  const host = await open(`${base}/host?name=Cuchito&game=Super%20Bomberman%204&system=snes&sha=abc&pass=1234`);
  await wait(100);
  const id = host.msgs[0].id; assert.strictEqual(host.msgs[0].op, 'created');
  let list = await (await fetch('http://localhost:18080/rooms')).json();
  assert.strictEqual(list.rooms.length, 1); assert.strictEqual(list.rooms[0].locked, true);
  assert.ok(!JSON.stringify(list).includes('1234'));

  let bad = await open(`${base}/join?id=${id}&pass=nope`); await wait(100);
  assert.strictEqual(bad.msgs[0].reason, 'wrong_password');
  let none = await open(`${base}/join?id=ZZZZ`); await wait(100);
  assert.strictEqual(none.msgs[0].reason, 'no_such_room');

  const guest = await open(`${base}/join?id=${id.toLowerCase()}&pass=1234&name=Primo`); await wait(100);
  assert.strictEqual(guest.msgs[0].op, 'joined');
  assert.strictEqual(host.msgs[1].op, 'peer_joined');
  let third = await open(`${base}/join?id=${id}&pass=1234`); await wait(100);
  assert.strictEqual(third.msgs[0].reason, 'room_full');

  host.send(Buffer.from([1, 2, 3])); guest.send(Buffer.from([9, 8]));
  await wait(100);
  assert.deepStrictEqual([...guest.msgs[1]], [1, 2, 3]);
  assert.deepStrictEqual([...host.msgs[2]], [9, 8]);

  guest.close(); await wait(100);
  assert.strictEqual(host.msgs[3].op, 'peer_left');
  const guest2 = await open(`${base}/join?id=${id}&pass=1234`); await wait(100);   // reconnection
  assert.strictEqual(guest2.msgs[0].op, 'joined');
  host.close(); await wait(100);
  assert.strictEqual(guest2.msgs[1].op, 'host_left');
  list = await (await fetch('http://localhost:18080/rooms')).json();
  assert.strictEqual(list.rooms.length, 0);
  console.log('relay tests passed'); process.exit(0);
})().catch((e) => { console.error(e); process.exit(1); });
