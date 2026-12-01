import { Rcon } from "rcon-client";

// Очередь команд с ограничением скорости отправки по RCON.
// Это нужно, чтобы шквал лайков/подарков не уложил сервер шквалом команд за одну тик.
export class RconQueue {
  constructor({ host, port, password, reconnectDelayMs = 5000, maxCommandsPerSecond = 8 }) {
    this.host = host;
    this.port = port;
    this.password = password;
    this.reconnectDelayMs = reconnectDelayMs;
    this.intervalMs = Math.max(1, Math.round(1000 / maxCommandsPerSecond));

    this.rcon = null;
    this.connected = false;
    this.queue = [];
    this.stopped = false;
  }

  async start() {
    this.stopped = false;
    await this._connectLoop();
    this._tick();
  }

  async stop() {
    this.stopped = true;
    if (this.rcon) {
      try {
        await this.rcon.end();
      } catch {
        /* ignore */
      }
    }
  }

  enqueue(commands) {
    for (const cmd of commands) {
      this.queue.push(cmd);
    }
  }

  async _connectLoop() {
    while (!this.stopped && !this.connected) {
      try {
        this.rcon = await Rcon.connect({
          host: this.host,
          port: this.port,
          password: this.password,
          timeout: 5000,
        });
        this.connected = true;
        console.log(`✅ RCON подключен к ${this.host}:${this.port}`);

        this.rcon.on("end", () => {
          console.warn("⚠️  RCON соединение разорвано, переподключаюсь...");
          this.connected = false;
          if (!this.stopped) {
            setTimeout(() => this._connectLoop(), this.reconnectDelayMs);
          }
        });
      } catch (err) {
        console.error(
          `❌ Не удалось подключиться к RCON (${this.host}:${this.port}): ${err.message}. Повтор через ${this.reconnectDelayMs}мс`
        );
        await new Promise((r) => setTimeout(r, this.reconnectDelayMs));
      }
    }
  }

  _tick() {
    if (this.stopped) return;
    setTimeout(async () => {
      if (this.connected && this.queue.length > 0) {
        const cmd = this.queue.shift();
        try {
          const res = await this.rcon.send(cmd);
          if (res && res.trim()) {
            console.log(`→ ${cmd}  |  ${res.trim()}`);
          } else {
            console.log(`→ ${cmd}`);
          }
        } catch (err) {
          console.error(`❌ Ошибка выполнения команды "${cmd}": ${err.message}`);
        }
      }
      this._tick();
    }, this.intervalMs);
  }
}
