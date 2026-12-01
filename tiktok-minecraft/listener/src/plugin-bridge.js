import net from "node:net";

// TCP-клиент: держит соединение с плагином TikTokBridge и шлёт ему
// JSON-события (по одному объекту на строку). Сам переподключается,
// если плагин перезапускается или временно недоступен.
export class PluginBridge {
  constructor({ host, port, reconnectDelayMs = 5000 }) {
    this.host = host;
    this.port = port;
    this.reconnectDelayMs = reconnectDelayMs;
    this.socket = null;
    this.connected = false;
    this.queue = [];
    this.stopped = false;
  }

  connect() {
    this.stopped = false;
    this.socket = net.createConnection({ host: this.host, port: this.port }, () => {
      this.connected = true;
      console.log(`✅ Подключен к плагину Minecraft (${this.host}:${this.port})`);
      this._flush();
    });

    this.socket.on("error", (err) => {
      console.error(`❌ Ошибка соединения с плагином (${this.host}:${this.port}): ${err.message}`);
    });

    this.socket.on("close", () => {
      if (this.connected) {
        console.warn("⚠️  Соединение с плагином разорвано, переподключаюсь...");
      }
      this.connected = false;
      if (!this.stopped) {
        setTimeout(() => this.connect(), this.reconnectDelayMs);
      }
    });
  }

  send(event) {
    const line = JSON.stringify(event) + "\n";
    if (this.connected && this.socket && !this.socket.destroyed) {
      this.socket.write(line);
    } else {
      // плагин сейчас недоступен — копим в небольшую очередь, чтобы не терять
      // события при коротком обрыве связи, но не раздувать память бесконечно
      this.queue.push(line);
      if (this.queue.length > 500) {
        this.queue.shift();
      }
    }
  }

  _flush() {
    while (this.queue.length > 0 && this.connected) {
      this.socket.write(this.queue.shift());
    }
  }

  stop() {
    this.stopped = true;
    if (this.socket) {
      this.socket.destroy();
    }
  }
}
