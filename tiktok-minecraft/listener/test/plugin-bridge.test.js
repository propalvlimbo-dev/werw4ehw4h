import net from "node:net";
import assert from "node:assert/strict";
import { PluginBridge } from "../src/plugin-bridge.js";

const received = [];

const server = net.createServer((socket) => {
  let buf = "";
  socket.on("data", (chunk) => {
    buf += chunk.toString("utf8");
    let idx;
    while ((idx = buf.indexOf("\n")) >= 0) {
      const line = buf.slice(0, idx).trim();
      buf = buf.slice(idx + 1);
      if (line) received.push(JSON.parse(line));
    }
  });
});

await new Promise((resolve) => server.listen(0, "127.0.0.1", resolve));
const port = server.address().port;

const bridge = new PluginBridge({ host: "127.0.0.1", port, reconnectDelayMs: 500 });
bridge.connect();

await new Promise((resolve) => {
  const check = setInterval(() => {
    if (bridge.connected) {
      clearInterval(check);
      resolve();
    }
  }, 20);
});

bridge.send({ type: "like", count: 100, total: 100, player: "alice" });
bridge.send({ type: "gift", name: "Rose", repeatCount: 1, repeatEnd: true, giftType: 1, diamondCount: 1, player: "bob" });
bridge.send({ type: "chat", text: "го тнт", player: "carl" });
bridge.send({ type: "follow", player: "dave" });

await new Promise((resolve) => setTimeout(resolve, 300));

assert.equal(received.length, 4, "сервер должен получить ровно 4 события");
assert.equal(received[0].type, "like");
assert.equal(received[0].count, 100);
assert.equal(received[1].type, "gift");
assert.equal(received[1].name, "Rose");
assert.equal(received[2].type, "chat");
assert.equal(received[2].text, "го тнт");
assert.equal(received[3].type, "follow");
assert.equal(received[3].player, "dave");

console.log("✅ PluginBridge корректно сериализует и шлёт события построчно в формате JSON:");
console.log(received);

bridge.stop();
server.close();
console.log("\n🎉 Протокол слушатель -> плагин проверен успешно");
process.exit(0);
