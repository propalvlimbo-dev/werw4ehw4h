import { TikTokLiveConnection, WebcastEvent, ControlEvent, SignConfig } from "tiktok-live-connector";
import { loadConfig } from "./config.js";
import { PluginBridge } from "./plugin-bridge.js";
import { RconQueue } from "./rcon-queue.js";
import { RuleEngine } from "./rule-engine.js";
import { OverlayServer } from "./overlay-server.js";

const config = loadConfig(process.env.TIKTOK_MC_CONFIG);
const mode = config.mode || "plugin";

// Локальный веб-виджет для TikTok Live Studio / OBS (лайки/чат/подарки в
// реальном времени) — работает НЕЗАВИСИМО от mode (plugin/rcon), поднимается
// прямо тут же, на этом компьютере. См. overlay-server.js.
const overlay = new OverlayServer({
  enabled: config.overlay?.enabled ?? true,
  port: config.overlay?.port ?? 3000,
  megaLikesThreshold: config.overlay?.megaLikesThreshold ?? 10000,
});

if (config.tiktok.signApiKey) {
  SignConfig.apiKey = config.tiktok.signApiKey;
}

// Второй аргумент (объект опций) ОБЯЗАТЕЛЕН начиная с tiktok-live-connector
// 2.5.0 — без него конструктор падает с "Cannot read properties of
// undefined (reading 'processInitialData')", так как библиотека больше не
// подставляет {} по умолчанию.
const connection = new TikTokLiveConnection(config.tiktok.username, {
  signApiKey: config.tiktok.signApiKey || undefined,
});

// tiktok-live-connector 2.5.0 перешёл на "сырые" protobuf-поля — многие
// названия полей поменялись по сравнению со старыми версиями библиотеки.
// Эти хелперы понимают ОБА варианта (новый и старый), чтобы код не ломался
// снова при следующем обновлении зависимости.
// На ракете/бомбе должен появляться ЧЕЛОВЕЧЕСКИЙ ник (отображаемое имя,
// как в чате TikTok), а не технический @handle/id — поэтому nickname идёт
// ПЕРВЫМ в приоритете, а @handle (displayId/uniqueId) — только как запасной
// вариант, если у зрителя почему-то нет nickname.
function playerOf(data) {
  return (
    data.user?.nickname ||
    data.nickname ||
    data.user?.displayId || // новое имя @handle (2.5.0+)
    data.user?.uniqueId || // старое имя @handle
    data.uniqueId ||
    "viewer"
  );
}

// В новой схеме текст сообщения чата лежит в "content", а не в "comment"
function chatTextOf(data) {
  return data.content ?? data.comment ?? "";
}

// В новой схеме подарок лежит в "gift" (name/type/diamondCount), а не в
// "giftDetails" (giftName/giftType)
function giftOf(data) {
  const gift = data.gift || data.giftDetails || {};
  return {
    name: gift.name || gift.giftName || data.giftName || "",
    type: toNumber(gift.type ?? gift.giftType ?? data.giftType, 0),
    diamondCount: toNumber(gift.diamondCount ?? data.diamondCount, 0),
  };
}

function toNumber(value, def = 0) {
  const n = Number(value);
  return Number.isFinite(n) ? n : def;
}

function toBool(value, def) {
  if (value === undefined || value === null || value === "") return def;
  if (typeof value === "boolean") return value;
  if (typeof value === "number") return value !== 0;
  if (typeof value === "string") return value === "true" || value === "1";
  return def;
}

// ----------------------------------------------------------------
// Режим "plugin": просто пересылаем сырые события плагину по TCP.
// Все правила (пороги, сила взрыва и т.д.) живут в plugin/config.yml.
// ----------------------------------------------------------------
function setupPluginMode() {
  const bridge = new PluginBridge({
    host: config.minecraft.plugin.host,
    port: config.minecraft.plugin.port,
    reconnectDelayMs: config.minecraft.plugin.reconnectDelayMs ?? 5000,
  });
  bridge.connect();

  connection.on(WebcastEvent.LIKE, (data) => {
    const count = toNumber(data.count ?? data.likeCount, 0);
    const total = toNumber(data.total ?? data.totalLikeCount, 0);
    console.log(`👍 ${playerOf(data)}: +${count} лайков (всего ${total})`);
    bridge.send({ type: "like", count, total, player: playerOf(data) });
    overlay.onLike(count, total, playerOf(data));
  });

  connection.on(WebcastEvent.GIFT, (data) => {
    const gift = giftOf(data);
    const repeatCount = toNumber(data.repeatCount, 1);
    const repeatEnd = toBool(data.repeatEnd, true);
    console.log(`🎁 ${playerOf(data)}: "${gift.name}" x${repeatCount} (конец стрика: ${repeatEnd})`);
    bridge.send({
      type: "gift",
      name: gift.name,
      repeatCount,
      repeatEnd,
      giftType: gift.type,
      diamondCount: gift.diamondCount,
      player: playerOf(data),
    });
    if (repeatEnd) overlay.onGift(playerOf(data), gift.name, repeatCount);
  });

  connection.on(WebcastEvent.CHAT, (data) => {
    const text = chatTextOf(data);
    console.log(`💬 ${playerOf(data)}: ${text}`);
    bridge.send({ type: "chat", text, player: playerOf(data) });
    overlay.onChat(playerOf(data), text);
  });

  connection.on(WebcastEvent.FOLLOW, (data) => {
    bridge.send({ type: "follow", player: playerOf(data) });
    overlay.onFollow(playerOf(data));
  });

  connection.on(WebcastEvent.SHARE, (data) => {
    bridge.send({ type: "share", player: playerOf(data) });
    overlay.onShare(playerOf(data));
  });

  // в некоторых версиях API фоллоу/репост дублируются через общее событие "social"
  connection.on(WebcastEvent.SOCIAL, (data) => {
    const action = (data.action || data.label || "").toLowerCase();
    const player = playerOf(data);
    if (action.includes("follow")) {
      bridge.send({ type: "follow", player });
      overlay.onFollow(player);
    } else if (action.includes("share")) {
      bridge.send({ type: "share", player });
      overlay.onShare(player);
    }
  });

  console.log(`  Режим:      plugin (TCP -> ${config.minecraft.plugin.host}:${config.minecraft.plugin.port})`);
}

// ----------------------------------------------------------------
// Режим "rcon": правила считает сам слушатель, готовые команды шлёт по RCON.
// Используй config.rcon-example.yaml как основу для правил в этом режиме.
// ----------------------------------------------------------------
function setupRconMode() {
  const rules = new RuleEngine(config);
  const queue = new RconQueue({
    host: config.minecraft.rcon.host,
    port: config.minecraft.rcon.port,
    password: config.minecraft.rcon.password,
    reconnectDelayMs: config.minecraft.rcon.reconnectDelayMs ?? 5000,
    maxCommandsPerSecond: config.rateLimit?.maxCommandsPerSecond ?? 8,
  });

  function push(commands) {
    if (commands && commands.length) {
      queue.enqueue(commands);
    }
  }

  connection.on(WebcastEvent.LIKE, (data) => {
    const count = toNumber(data.count ?? data.likeCount, 0);
    const total = toNumber(data.total ?? data.totalLikeCount, 0);
    push(
      rules.handleLike({
        ...data,
        likeCount: count,
        totalLikeCount: total,
        uniqueId: playerOf(data),
      })
    );
    overlay.onLike(count, total, playerOf(data));
  });
  connection.on(WebcastEvent.GIFT, (data) => {
    const gift = giftOf(data);
    const repeatCount = toNumber(data.repeatCount, 1);
    const repeatEnd = toBool(data.repeatEnd, true);
    push(
      rules.handleGift({
        ...data,
        uniqueId: playerOf(data),
        giftName: gift.name,
        giftType: gift.type,
        diamondCount: gift.diamondCount,
        repeatCount,
        repeatEnd,
      })
    );
    if (repeatEnd) overlay.onGift(playerOf(data), gift.name, repeatCount);
  });
  connection.on(WebcastEvent.CHAT, (data) => {
    const text = chatTextOf(data);
    push(rules.handleChat({ comment: text, uniqueId: playerOf(data) }));
    overlay.onChat(playerOf(data), text);
  });
  connection.on(WebcastEvent.FOLLOW, (data) => {
    push(rules.handleFollow({ uniqueId: playerOf(data) }));
    overlay.onFollow(playerOf(data));
  });
  connection.on(WebcastEvent.SHARE, (data) => {
    push(rules.handleShare({ uniqueId: playerOf(data) }));
    overlay.onShare(playerOf(data));
  });
  connection.on(WebcastEvent.SOCIAL, (data) => {
    const action = (data.action || data.label || "").toLowerCase();
    const uniqueId = playerOf(data);
    if (action.includes("follow")) {
      push(rules.handleFollow({ uniqueId }));
      overlay.onFollow(uniqueId);
    } else if (action.includes("share")) {
      push(rules.handleShare({ uniqueId }));
      overlay.onShare(uniqueId);
    }
  });

  queue.start();
  console.log(`  Режим:      rcon (${config.minecraft.rcon.host}:${config.minecraft.rcon.port})`);
}

connection.on(ControlEvent.CONNECTED, (state) => {
  console.log(`✅ Подключено к эфиру TikTok, roomId: ${state.roomId}`);
});

connection.on(ControlEvent.DISCONNECTED, ({ code, reason }) => {
  console.warn(
    `⚠️  Отключено от TikTok (code: ${code}${reason ? `, причина: ${reason}` : ""}). Переподключаюсь через 10с...`
  );
  setTimeout(connectLoop, 10000);
});

connection.on(ControlEvent.ERROR, ({ info, exception }) => {
  console.error("❌ Ошибка TikTok-подключения:", info, exception?.message || "");
});

async function connectLoop() {
  try {
    const state = await connection.connect();
    console.log(`🎥 Эфир найден, roomId: ${state.roomId}`);
  } catch (err) {
    console.error(`❌ Не удалось подключиться к эфиру @${config.tiktok.username}: ${err.message}`);
    console.error("   Проверь, что стример сейчас в эфире, и что ник указан верно (без @).");
    console.log("   Повторная попытка через 15 секунд...");
    setTimeout(connectLoop, 15000);
  }
}

async function main() {
  console.log("=".repeat(60));
  console.log(" TikTok -> Minecraft bridge");
  console.log(`  TikTok:     @${config.tiktok.username}`);

  if (mode === "plugin") {
    setupPluginMode();
  } else if (mode === "rcon") {
    setupRconMode();
  } else {
    throw new Error(`Неизвестный mode "${mode}" в config.yaml — используй "plugin" или "rcon".`);
  }

  overlay.start();

  console.log("=".repeat(60));
  await connectLoop();
}

process.on("SIGINT", async () => {
  console.log("\nОстанавливаюсь...");
  overlay.stop();
  await connection.disconnect().catch(() => {});
  process.exit(0);
});

main();
