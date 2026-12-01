import http from "node:http";

/**
 * Лёгкий локальный веб-виджет для TikTok Live Studio / OBS (источник
 * "Ссылка"/"Browser Source"): показывает лайки/чат/подарки в реальном
 * времени, пока работает слушатель. Никаких внешних npm-пакетов — чистый
 * http-модуль Node.js + Server-Sent Events (SSE), поэтому ничего
 * дополнительно устанавливать не нужно.
 *
 * ВАЖНО: этот сервер поднимается НА ТОМ ЖЕ компьютере, где запущен
 * слушатель (`node src/index.js`). В TikTok Live Studio нужно указывать
 * адрес именно этого компьютера — обычно http://localhost:3000/ (или
 * http://127.0.0.1:3000/, или http://lvh.me:3000/ — это просто другое имя
 * для 127.0.0.1, если Live Studio почему-то не принимает "localhost").
 * Адрес вида "localhost:3000" в облачной песочнице разработки НЕ будет
 * виден с твоего реального ПК — сервер обязательно должен работать именно
 * там же, где TikTok Live Studio.
 */
export class OverlayServer {
  constructor({ enabled = true, port = 3000, megaLikesThreshold = 10000 } = {}) {
    this.enabled = enabled;
    this.port = port;
    this.megaLikesThreshold = megaLikesThreshold;
    this.clients = new Set();
    this.server = null;

    this.state = {
      totalLikes: 0,
      megaLikesThreshold,
      followCount: 0,
      shareCount: 0,
      chat: [], // { player, text, ts }
      gifts: [], // { player, name, repeatCount, ts }
    };
  }

  start() {
    if (!this.enabled) {
      return;
    }
    this.server = http.createServer((req, res) => this.handleRequest(req, res));
    this.server.on("error", (err) => {
      console.error(`❌ Оверлей-виджет: не удалось запустить сервер на порту ${this.port}: ${err.message}`);
    });
    this.server.listen(this.port, "0.0.0.0", () => {
      console.log(`🖥️  Оверлей-виджет:  http://localhost:${this.port}/  (добавь этот адрес как Ссылку/Browser Source в TikTok Live Studio / OBS)`);
    });
  }

  stop() {
    for (const res of this.clients) {
      res.end();
    }
    this.clients.clear();
    this.server?.close();
  }

  handleRequest(req, res) {
    const url = new URL(req.url, "http://localhost");

    if (url.pathname === "/events") {
      this.handleEvents(res);
      return;
    }

    if (url.pathname === "/" || url.pathname === "/index.html") {
      res.writeHead(200, { "Content-Type": "text/html; charset=utf-8" });
      res.end(renderHtml());
      return;
    }

    res.writeHead(404, { "Content-Type": "text/plain; charset=utf-8" });
    res.end("Not found");
  }

  handleEvents(res) {
    res.writeHead(200, {
      "Content-Type": "text/event-stream; charset=utf-8",
      "Cache-Control": "no-cache",
      Connection: "keep-alive",
      "Access-Control-Allow-Origin": "*",
    });
    res.write("\n");
    this.clients.add(res);

    // сразу шлём новому клиенту текущее состояние, чтобы виджет не был
    // пустым до следующего события
    this.writeEvent(res, "snapshot", this.state);

    const keepAlive = setInterval(() => res.write(": ping\n\n"), 20000);

    req_onClose(res, () => {
      clearInterval(keepAlive);
      this.clients.delete(res);
    });
  }

  broadcast(type, payload) {
    for (const res of this.clients) {
      this.writeEvent(res, type, payload);
    }
  }

  writeEvent(res, type, payload) {
    try {
      res.write(`event: ${type}\ndata: ${JSON.stringify(payload)}\n\n`);
    } catch {
      // клиент мог уже отвалиться — handleEvents сам вычистит его по close
    }
  }

  // -------- вызываются из index.js при каждом реальном событии TikTok --------

  onLike(count, total, player) {
    this.state.totalLikes = total;
    this.broadcast("like", { count, total, player });
    if (total >= this.megaLikesThreshold) {
      this.broadcast("megaLikes", { total, threshold: this.megaLikesThreshold });
    }
  }

  onChat(player, text) {
    this.state.chat.unshift({ player, text, ts: Date.now() });
    this.state.chat = this.state.chat.slice(0, 8);
    this.broadcast("chat", { player, text });
  }

  onGift(player, name, repeatCount) {
    this.state.gifts.unshift({ player, name, repeatCount, ts: Date.now() });
    this.state.gifts = this.state.gifts.slice(0, 6);
    this.broadcast("gift", { player, name, repeatCount });
  }

  onFollow(player) {
    this.state.followCount += 1;
    this.broadcast("follow", { player });
  }

  onShare(player) {
    this.state.shareCount += 1;
    this.broadcast("share", { player });
  }
}

// небольшой помощник: подписка на закрытие соединения (разные версии Node
// по-разному называют событие на req/res, подписываемся на оба на всякий случай)
function req_onClose(res, cb) {
  res.on("close", cb);
  res.req?.on?.("close", cb);
}

function renderHtml() {
  return `<!DOCTYPE html>
<html lang="ru">
<head>
<meta charset="utf-8" />
<title>TikTok Bridge — живая статистика</title>
<style>
  html, body { margin: 0; padding: 0; background: transparent; font-family: "Segoe UI", Arial, sans-serif; color: #fff; }
  #wrap { display: flex; flex-direction: column; gap: 10px; padding: 16px; width: 420px; }
  .card { background: rgba(10, 10, 20, 0.55); border-radius: 14px; padding: 12px 16px; box-shadow: 0 2px 12px rgba(0,0,0,0.35); backdrop-filter: blur(3px); }
  .likes { display: flex; align-items: center; gap: 10px; font-size: 28px; font-weight: 800; }
  .likes .icon { font-size: 30px; }
  .likes .num { color: #ff3b5c; text-shadow: 0 0 10px rgba(255,59,92,0.6); }
  .progress-track { height: 10px; border-radius: 6px; background: rgba(255,255,255,0.15); overflow: hidden; margin-top: 6px; }
  .progress-fill { height: 100%; background: linear-gradient(90deg, #ffd23f, #ff7a00); width: 0%; transition: width 0.4s ease; }
  .progress-label { font-size: 12px; opacity: 0.85; margin-top: 4px; }
  .section-title { font-size: 13px; text-transform: uppercase; letter-spacing: 0.08em; opacity: 0.7; margin-bottom: 6px; }
  .chat-line { font-size: 15px; line-height: 1.4; margin-bottom: 4px; animation: pop 0.25s ease; }
  .chat-line .nick { color: #5ec8ff; font-weight: 700; margin-right: 6px; }
  .gift-line { font-size: 15px; display: flex; align-items: center; gap: 6px; margin-bottom: 4px; animation: pop 0.25s ease; }
  .gift-line .nick { color: #ffd23f; font-weight: 700; }
  @keyframes pop { from { transform: scale(0.9); opacity: 0; } to { transform: scale(1); opacity: 1; } }
  #mega-banner { display: none; position: fixed; inset: 0; align-items: center; justify-content: center; font-size: 48px; font-weight: 900; color: #ffd23f; text-shadow: 0 0 24px rgba(255,120,0,0.9); background: rgba(0,0,0,0.35); }
</style>
</head>
<body>
<div id="wrap">
  <div class="card">
    <div class="likes"><span class="icon">👍</span><span class="num" id="likes-total">0</span></div>
    <div class="progress-track"><div class="progress-fill" id="likes-progress"></div></div>
    <div class="progress-label" id="likes-label">0 / 10000 до мега-ракеты 🚀</div>
  </div>
  <div class="card">
    <div class="section-title">Чат</div>
    <div id="chat-list"></div>
  </div>
  <div class="card">
    <div class="section-title">Подарки</div>
    <div id="gift-list"></div>
  </div>
</div>
<div id="mega-banner">🚀 МЕГА-РАКЕТА!</div>
<script>
  const likesTotalEl = document.getElementById('likes-total');
  const progressEl = document.getElementById('likes-progress');
  const progressLabelEl = document.getElementById('likes-label');
  const chatListEl = document.getElementById('chat-list');
  const giftListEl = document.getElementById('gift-list');
  const megaBannerEl = document.getElementById('mega-banner');

  let threshold = 10000;

  function escapeHtml(s) {
    return String(s).replace(/[&<>"']/g, (c) => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  }

  function setLikes(total) {
    likesTotalEl.textContent = total.toLocaleString('ru-RU');
    const pct = Math.max(0, Math.min(100, (total / threshold) * 100));
    progressEl.style.width = pct + '%';
    progressLabelEl.textContent = total.toLocaleString('ru-RU') + ' / ' + threshold.toLocaleString('ru-RU') + ' до мега-ракеты 🚀';
  }

  function prependChat(player, text) {
    const div = document.createElement('div');
    div.className = 'chat-line';
    div.innerHTML = '<span class="nick">' + escapeHtml(player) + ':</span>' + escapeHtml(text);
    chatListEl.prepend(div);
    while (chatListEl.children.length > 8) chatListEl.removeChild(chatListEl.lastChild);
  }

  function prependGift(player, name, repeatCount) {
    const div = document.createElement('div');
    div.className = 'gift-line';
    div.innerHTML = '<span class="nick">' + escapeHtml(player) + '</span> отправил(а) 🎁 ' + escapeHtml(name) + ' x' + repeatCount;
    giftListEl.prepend(div);
    while (giftListEl.children.length > 6) giftListEl.removeChild(giftListEl.lastChild);
  }

  function showMegaBanner() {
    megaBannerEl.style.display = 'flex';
    setTimeout(() => { megaBannerEl.style.display = 'none'; }, 4000);
  }

  function connect() {
    const es = new EventSource('/events');

    es.addEventListener('snapshot', (e) => {
      const s = JSON.parse(e.data);
      threshold = s.megaLikesThreshold || threshold;
      setLikes(s.totalLikes || 0);
      chatListEl.innerHTML = '';
      (s.chat || []).slice().reverse().forEach((c) => prependChat(c.player, c.text));
      giftListEl.innerHTML = '';
      (s.gifts || []).slice().reverse().forEach((g) => prependGift(g.player, g.name, g.repeatCount));
    });

    es.addEventListener('like', (e) => {
      const d = JSON.parse(e.data);
      setLikes(d.total);
    });

    es.addEventListener('chat', (e) => {
      const d = JSON.parse(e.data);
      prependChat(d.player, d.text);
    });

    es.addEventListener('gift', (e) => {
      const d = JSON.parse(e.data);
      prependGift(d.player, d.name, d.repeatCount);
    });

    es.addEventListener('megaLikes', () => showMegaBanner());

    es.onerror = () => {
      es.close();
      setTimeout(connect, 3000);
    };
  }

  connect();
</script>
</body>
</html>`;
}
