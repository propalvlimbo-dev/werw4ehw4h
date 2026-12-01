import assert from "node:assert/strict";
import { loadConfig } from "../src/config.js";
import { RuleEngine } from "../src/rule-engine.js";
import path from "node:path";
import { fileURLToPath } from "node:url";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
// Движок правил (rule-engine.js) используется только в режиме "rcon" —
// поэтому тест грузит правила именно из config.rcon-example.yaml.
const config = loadConfig(path.resolve(__dirname, "..", "config.rcon-example.yaml"));
const rules = new RuleEngine(config);

// 1) 100 лайков -> 1 взрыв
let cmds = rules.handleLike({ likeCount: 100, totalLikeCount: 100, uniqueId: "alice" });
assert.equal(cmds.length, 1, "100 лайков должны дать ровно 1 команду взрыва");
assert.match(cmds[0], /summon minecraft:tnt/);
console.log("✅ 100 лайков -> 1 TNT:", cmds);

// 2) 250 лайков разом -> 2 взрыва (срабатывает 2 раза, 50 остаётся в копилке)
cmds = rules.handleLike({ likeCount: 250, totalLikeCount: 350, uniqueId: "bob" });
assert.equal(cmds.length, 2, "250 лайков должны дать 2 срабатывания по 100");
console.log("✅ 250 лайков разом -> 2 TNT:", cmds.length);

// 3) Ровно 10000 лайков (накопительно) -> и обычный порог 100, и мега-порог 10000 должны сработать
const freshRules = new RuleEngine(config);
cmds = freshRules.handleLike({ likeCount: 10000, totalLikeCount: 10000, uniqueId: "carl" });
const megaHits = cmds.filter((c) => c.includes("МЕГА") || c.includes("wither"));
assert.ok(megaHits.length > 0, "10000 лайков должны вызвать мега-взрыв");
console.log(`✅ 10000 лайков -> ${cmds.length} команд, из них мега: ${megaHits.length}`);

// 4) Сообщение "ТНТ" в чате -> мини-взрыв
cmds = rules.handleChat({ comment: "го ТНТ!!!", uniqueId: "dave" });
assert.equal(cmds.length, 1);
console.log("✅ Чат 'ТНТ' -> ", cmds);

// 5) Повтор того же слова в кулдауне -> не должно сработать второй раз мгновенно
const cmds2 = rules.handleChat({ comment: "тнт тнт тнт", uniqueId: "dave" });
assert.equal(cmds2.length, 0, "повтор в пределах кулдауна не должен сработать снова");
console.log("✅ Кулдаун чата работает");

// 6) Подарок "роза" x1, конец стрика -> 3 команды TNT
cmds = rules.handleGift({ giftName: "Rose", repeatCount: 1, repeatEnd: true, giftType: 1, uniqueId: "eve" });
assert.equal(cmds.length, 3, "1 роза должна давать 3 ТНТ");
console.log("✅ Роза x1 -> 3 TNT:", cmds);

// 7) Подарок "роза" в процессе стрика (repeatEnd:false) -> ничего не делаем, ждём конца
cmds = rules.handleGift({ giftName: "Rose", repeatCount: 3, repeatEnd: false, giftType: 1, uniqueId: "eve" });
assert.equal(cmds.length, 0, "в процессе стрика действие не должно срабатывать");
console.log("✅ Стрик розы без repeatEnd игнорируется");

// 8) Неизвестный подарок за 10+ монет -> default правило (31 ТНТ)
cmds = rules.handleGift({
  giftName: "Ice Cream Cone",
  repeatCount: 1,
  repeatEnd: true,
  giftType: 0,
  diamondCount: 10,
  uniqueId: "frank",
});
assert.equal(cmds.length, 31, "подарок от 10 монет должен давать 31 ТНТ");
console.log("✅ Подарок от 10 монет (default) -> 31 TNT");

// 9) Неизвестный дешёвый подарок (< 10 монет) -> ничего
cmds = rules.handleGift({
  giftName: "Mini Heart",
  repeatCount: 1,
  repeatEnd: true,
  giftType: 0,
  diamondCount: 1,
  uniqueId: "gina",
});
assert.equal(cmds.length, 0, "подарок дешевле порога не должен срабатывать");
console.log("✅ Дешёвый подарок игнорируется");

console.log("\n🎉 Все тесты движка правил прошли успешно");
