import { renderCommands } from "./command-template.js";

const DEFAULT_MAX_REPEAT = 50;

function clamp(n, min, max) {
  return Math.max(min, Math.min(max, n));
}

// Хранит состояние (накопленные лайки по порогам, кулдауны чата)
// и по каждому входящему событию TikTok возвращает список готовых
// Minecraft-команд, которые нужно поставить в очередь RCON.
export class RuleEngine {
  constructor(config) {
    this.config = config;
    this._likeAcc = new Map(); // threshold -> накопленный остаток
    this._chatCooldown = new Map(); // keyword -> timestamp последнего срабатывания
  }

  handleLike(data) {
    const cfg = this.config.likes;
    if (!cfg?.enabled) return [];
    const out = [];
    const delta = Number(data.likeCount) || 0;
    if (delta <= 0) return [];

    for (const tier of cfg.tiers || []) {
      const threshold = Number(tier.threshold);
      if (!threshold || threshold <= 0) continue;
      const acc = (this._likeAcc.get(threshold) || 0) + delta;
      let remaining = acc;
      let fires = 0;
      while (remaining >= threshold) {
        remaining -= threshold;
        fires += 1;
      }
      this._likeAcc.set(threshold, remaining);

      for (let i = 0; i < fires; i++) {
        out.push(
          ...renderCommands(tier.commands || [], {
            player: data.uniqueId || data.nickname || "viewer",
            count: threshold,
            total: data.totalLikeCount ?? "",
          })
        );
        console.log(`🧮 Достигнут порог лайков: ${threshold} (всего в стриме: ${data.totalLikeCount ?? "?"})`);
      }
    }
    return out;
  }

  handleGift(data) {
    const cfg = this.config.gifts;
    if (!cfg?.enabled) return [];

    const onlyOnStreakEnd = cfg.onlyOnStreakEnd !== false;
    if (onlyOnStreakEnd && data.giftType === 1 && !data.repeatEnd) {
      return []; // ждём конца "стрика" подарка
    }

    const giftName = (data.giftName || "").toLowerCase().trim();
    const repeatCount = Math.max(1, Number(data.repeatCount) || 1);
    const vars = {
      player: data.uniqueId || data.nickname || "viewer",
      gift: data.giftName || "",
      count: repeatCount,
      amount: data.diamondCount ?? "",
    };

    const rule = cfg.rules?.[giftName];
    if (rule) {
      const maxRepeat = rule.maxRepeat || DEFAULT_MAX_REPEAT;
      const repeats = clamp(repeatCount, 1, maxRepeat);
      const out = [];
      for (let i = 0; i < repeats; i++) {
        out.push(...renderCommands(rule.commands || [], vars));
      }
      console.log(`🎁 Подарок "${data.giftName}" x${repeatCount} от ${vars.player} -> правило "${giftName}" (x${repeats})`);
      return out;
    }

    // подарок не найден по имени -> fallback "default", если хватает стоимости
    const def = cfg.default;
    if (def && (data.diamondCount ?? 0) >= (def.minCoinsForDefault ?? 0)) {
      const maxRepeat = def.maxRepeat || DEFAULT_MAX_REPEAT;
      const baseRepeat = def.repeatCount || 1;
      const repeats = clamp(baseRepeat * repeatCount, 1, maxRepeat);
      const out = [];
      for (let i = 0; i < repeats; i++) {
        out.push(...renderCommands(def.commands || [], vars));
      }
      console.log(
        `🎁 Подарок "${data.giftName}" (${data.diamondCount} монет) от ${vars.player} -> default (x${repeats})`
      );
      return out;
    }

    return [];
  }

  handleChat(data) {
    const cfg = this.config.chat;
    if (!cfg?.enabled) return [];
    const text = (data.comment || "").toLowerCase();
    const cooldownMs = (cfg.cooldownSeconds ?? 1) * 1000;
    const now = Date.now();
    const out = [];

    for (const [keyword, rule] of Object.entries(cfg.keywords || {})) {
      const kw = keyword.toLowerCase();
      if (!text.includes(kw)) continue;
      const last = this._chatCooldown.get(kw) || 0;
      if (now - last < cooldownMs) continue;
      this._chatCooldown.set(kw, now);

      out.push(
        ...renderCommands(rule.commands || [], {
          player: data.uniqueId || data.nickname || "viewer",
          message: data.comment || "",
        })
      );
      console.log(`💬 Ключевое слово "${keyword}" от ${data.uniqueId}: "${data.comment}"`);
    }
    return out;
  }

  handleFollow(data) {
    const cfg = this.config.follow;
    if (!cfg?.enabled) return [];
    console.log(`➕ Новый фоллоу: ${data.uniqueId}`);
    return renderCommands(cfg.commands || [], {
      player: data.uniqueId || data.nickname || "viewer",
    });
  }

  handleShare(data) {
    const cfg = this.config.share;
    if (!cfg?.enabled) return [];
    console.log(`🔗 Репост от: ${data.uniqueId}`);
    return renderCommands(cfg.commands || [], {
      player: data.uniqueId || data.nickname || "viewer",
    });
  }

  handleSubscribe(data) {
    const cfg = this.config.subscribe;
    if (!cfg?.enabled) return [];
    console.log(`⭐ Новый саб: ${data.uniqueId}`);
    return renderCommands(cfg.commands || [], {
      player: data.uniqueId || data.nickname || "viewer",
    });
  }
}
