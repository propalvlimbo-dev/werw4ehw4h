import { TikTokLiveConnection, WebcastEvent, ControlEvent, SignConfig } from "tiktok-live-connector";
import { loadConfig } from "./config.js";
import { PluginBridge } from "./plugin-bridge.js";
import { RconQueue } from "./rcon-queue.js";
import { RuleEngine } from "./rule-engine.js";

const config = loadConfig(process.env.TIKTOK_MC_CONFIG);
const mode = config.mode || "plugin";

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

function playerOf(data) {
  return data.user?.uniqueId || data.uniqueId || data.user?.nickname || data.nickname || "viewer";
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
    bridge.send({
      type: "like",
      count: data.likeCount,
      total: data.totalLikeCount,
      player: playerOf(data),
    });
  });

  connection.on(WebcastEvent.GIFT, (data) => {
    bridge.send({
      type: "gift",
      name: data.giftDetails?.giftName || data.giftName || "",
      repeatCount: data.repeatCount,
      repeatEnd: data.repeatEnd ?? true,
      giftType: data.giftDetails?.giftType ?? data.giftType ?? 0,
      diamondCount: data.giftDetails?.diamondCount ?? data.diamondCount ?? 0,
      player: playerOf(data),
    });
  });

  connection.on(WebcastEvent.CHAT, (data) => {
    bridge.send({
      type: "chat",
      text: data.comment || "",
      player: playerOf(data),
    });
  });

  connection.on(WebcastEvent.FOLLOW, (data) => {
    bridge.send({ type: "follow", player: playerOf(data) });
  });

  connection.on(WebcastEvent.SHARE, (data) => {
    bridge.send({ type: "share", player: playerOf(data) });
  });

  // в некоторых версиях API фоллоу/репост дублируются через общее событие "social"
  connection.on(WebcastEvent.SOCIAL, (data) => {
    const action = (data.action || data.label || "").toLowerCase();
    const player = playerOf(data);
    if (action.includes("follow")) bridge.send({ type: "follow", player });
    else if (action.includes("share")) bridge.send({ type: "share", player });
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

  connection.on(WebcastEvent.LIKE, (data) => push(rules.handleLike({ ...data, uniqueId: playerOf(data) })));
  connection.on(WebcastEvent.GIFT, (data) =>
    push(
      rules.handleGift({
        ...data,
        uniqueId: playerOf(data),
        giftName: data.giftDetails?.giftName || data.giftName,
        giftType: data.giftDetails?.giftType ?? data.giftType,
        diamondCount: data.giftDetails?.diamondCount ?? data.diamondCount,
      })
    )
  );
  connection.on(WebcastEvent.CHAT, (data) =>
    push(rules.handleChat({ comment: data.comment, uniqueId: playerOf(data) }))
  );
  connection.on(WebcastEvent.FOLLOW, (data) => push(rules.handleFollow({ uniqueId: playerOf(data) })));
  connection.on(WebcastEvent.SHARE, (data) => push(rules.handleShare({ uniqueId: playerOf(data) })));
  connection.on(WebcastEvent.SOCIAL, (data) => {
    const action = (data.action || data.label || "").toLowerCase();
    const uniqueId = playerOf(data);
    if (action.includes("follow")) push(rules.handleFollow({ uniqueId }));
    else if (action.includes("share")) push(rules.handleShare({ uniqueId }));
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

  console.log("=".repeat(60));
  await connectLoop();
}

process.on("SIGINT", async () => {
  console.log("\nОстанавливаюсь...");
  await connection.disconnect().catch(() => {});
  process.exit(0);
});

main();
