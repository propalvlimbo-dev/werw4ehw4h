import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";
import yaml from "js-yaml";

const __dirname = path.dirname(fileURLToPath(import.meta.url));

export function loadConfig(customPath) {
  const configPath = customPath || path.resolve(__dirname, "..", "config.yaml");
  if (!fs.existsSync(configPath)) {
    throw new Error(
      `Не найден config.yaml по пути ${configPath}. Скопируй config.yaml и заполни его перед запуском.`
    );
  }
  const raw = fs.readFileSync(configPath, "utf8");
  const cfg = yaml.load(raw);

  if (!cfg?.tiktok?.username || cfg.tiktok.username === "ivan_streamer") {
    console.warn(
      "⚠️  В config.yaml всё ещё стоит ник-заглушка 'ivan_streamer' — укажи свой реальный ник TikTok."
    );
  }

  const mode = cfg?.mode || "plugin";
  if (mode === "plugin" && !cfg?.minecraft?.plugin?.host) {
    console.warn("⚠️  mode: 'plugin', но не задан minecraft.plugin.host/port в config.yaml.");
  }
  if (mode === "rcon") {
    if (!cfg?.minecraft?.rcon?.password || cfg.minecraft.rcon.password === "CHANGE_ME") {
      console.warn(
        "⚠️  mode: 'rcon', но не задан пароль RCON (minecraft.rcon.password). Укажи тот же, что в server.properties."
      );
    }
  }

  return cfg;
}
