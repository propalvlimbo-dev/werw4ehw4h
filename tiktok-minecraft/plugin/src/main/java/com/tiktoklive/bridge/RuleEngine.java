package com.tiktoklive.bridge;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Хранит состояние (накопленные лайки по порогам, кулдауны ключевых слов чата)
 * и превращает события TikTok в список действий (Action) согласно config.yml.
 */
public class RuleEngine {

    private final FileConfiguration cfg;
    private final Map<Integer, Double> likeAccumulators = new HashMap<>();
    private final Map<String, Long> chatCooldowns = new HashMap<>();
    /** Уже сработала ли "мега" награда за общий итог лайков в ТЕКУЩЕМ эфире. */
    private boolean megaLikesFired = false;
    /** Последний увиденный общий итог лайков — нужен, чтобы понять, что начался НОВЫЙ эфир (итог сбросился). */
    private double lastSeenLikeTotal = 0;

    public RuleEngine(FileConfiguration cfg) {
        this.cfg = cfg;
    }

    public List<Action> onLike(Map<String, Object> event) {
        List<Action> out = new ArrayList<>();
        if (!cfg.getBoolean("likes.enabled", true)) {
            return out;
        }

        double delta = asDouble(event.get("count"), 0);
        String player = asString(event.get("player"), "viewer");
        double total = asDouble(event.get("total"), 0);

        // TikTok присылает ОБЩИЙ итог лайков за эфир в поле total. Если он вдруг
        // стал МЕНЬШЕ, чем был — значит начался новый эфир (счётчик сбросился),
        // и мега-награду можно выдать заново.
        if (total < lastSeenLikeTotal) {
            megaLikesFired = false;
        }
        lastSeenLikeTotal = total;

        // -------- одноразовая "мега" награда за ОБЩИЙ итог лайков за эфир --------
        ConfigurationSection mega = cfg.getConfigurationSection("likes.megaMilestone");
        if (mega != null && mega.getBoolean("enabled", true) && !megaLikesFired) {
            double threshold = mega.getDouble("threshold", 10000);
            if (threshold > 0 && total >= threshold) {
                megaLikesFired = true;
                List<Action> actions = Action.listFromRaw(mega.getList("actions"));
                Map<String, String> vars = Map.of(
                        "player", player,
                        "count", String.valueOf((long) threshold),
                        "total", String.valueOf((long) total)
                );
                out.addAll(renderAll(actions, vars));
            }
        }

        if (delta <= 0) {
            return out;
        }

        List<?> tiers = cfg.getList("likes.tiers");
        if (tiers == null) {
            return out;
        }

        for (Object rawTier : tiers) {
            if (!(rawTier instanceof Map<?, ?> rawMap)) {
                continue;
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> tier = (Map<String, Object>) rawMap;
            int threshold = (int) asDouble(tier.get("threshold"), 0);
            if (threshold <= 0) {
                continue;
            }

            double acc = likeAccumulators.getOrDefault(threshold, 0.0) + delta;
            int fires = 0;
            while (acc >= threshold) {
                acc -= threshold;
                fires++;
            }
            likeAccumulators.put(threshold, acc);

            if (fires == 0) {
                continue;
            }

            List<Action> tierActions = Action.listFromRaw(tier.get("actions"));
            Map<String, String> vars = Map.of(
                    "player", player,
                    "count", String.valueOf(threshold),
                    "total", String.valueOf((long) total)
            );
            for (int i = 0; i < fires; i++) {
                out.addAll(renderAll(tierActions, vars));
            }
        }
        return out;
    }

    public List<Action> onChat(Map<String, Object> event) {
        List<Action> out = new ArrayList<>();
        if (!cfg.getBoolean("chat.enabled", true)) {
            return out;
        }

        String rawText = asString(event.get("text"), "");
        String text = rawText.toLowerCase();
        String player = asString(event.get("player"), "viewer");
        long now = System.currentTimeMillis();
        Map<String, String> vars = Map.of("player", player, "message", rawText);

        // -------- ЛЮБОЕ сообщение в чате -> мини-тротил (кулдаун персонально на игрока) --------
        ConfigurationSection any = cfg.getConfigurationSection("chat.anyMessage");
        if (any != null && any.getBoolean("enabled", true) && !rawText.isBlank()) {
            long anyCooldownMs = (long) (any.getDouble("cooldownSeconds", 2.0) * 1000);
            String cooldownKey = "any:" + player;
            long last = chatCooldowns.getOrDefault(cooldownKey, 0L);
            if (now - last >= anyCooldownMs) {
                chatCooldowns.put(cooldownKey, now);
                List<Action> actions = Action.listFromRaw(any.getList("actions"));
                out.addAll(renderAll(actions, vars));
            }
        }

        // -------- доп. ключевые слова — можно задать особые усиленные эффекты --------
        ConfigurationSection keywords = cfg.getConfigurationSection("chat.keywords");
        if (keywords != null) {
            long cooldownMs = (long) (cfg.getDouble("chat.cooldownSeconds", 1.0) * 1000);
            for (String keyword : keywords.getKeys(false)) {
                String kw = keyword.toLowerCase();
                if (!text.contains(kw)) {
                    continue;
                }
                String cooldownKey = "kw:" + kw;
                long last = chatCooldowns.getOrDefault(cooldownKey, 0L);
                if (now - last < cooldownMs) {
                    continue;
                }
                chatCooldowns.put(cooldownKey, now);

                List<Action> actions = Action.listFromRaw(keywords.getList(keyword + ".actions"));
                out.addAll(renderAll(actions, vars));
            }
        }
        return out;
    }

    public List<Action> onGift(Map<String, Object> event) {
        List<Action> out = new ArrayList<>();
        if (!cfg.getBoolean("gifts.enabled", true)) {
            return out;
        }

        boolean onlyOnStreakEnd = cfg.getBoolean("gifts.onlyOnStreakEnd", true);
        double giftType = asDouble(event.get("giftType"), 0);
        boolean repeatEnd = asBoolean(event.get("repeatEnd"), true);
        if (onlyOnStreakEnd && giftType == 1 && !repeatEnd) {
            return out; // ждём конца "стрика" подарка
        }

        String giftName = asString(event.get("name"), "").toLowerCase().trim();
        String player = asString(event.get("player"), "viewer");
        int repeatCount = Math.max(1, (int) asDouble(event.get("repeatCount"), 1));
        double diamondCount = asDouble(event.get("diamondCount"), 0);

        Map<String, String> vars = Map.of(
                "player", player,
                "gift", asString(event.get("name"), ""),
                "count", String.valueOf(repeatCount),
                "amount", String.valueOf((long) diamondCount)
        );

        ConfigurationSection rules = cfg.getConfigurationSection("gifts.rules");
        if (rules != null && rules.contains(giftName)) {
            int maxRepeat = rules.getInt(giftName + ".maxRepeat", 50);
            int repeats = Math.min(Math.max(repeatCount, 1), maxRepeat);
            List<Action> actions = Action.listFromRaw(rules.getList(giftName + ".actions"));
            for (int i = 0; i < repeats; i++) {
                out.addAll(renderAll(actions, vars));
            }
            return out;
        }

        ConfigurationSection def = cfg.getConfigurationSection("gifts.default");
        if (def != null && diamondCount >= def.getDouble("minCoinsForDefault", 0)) {
            int maxRepeat = def.getInt("maxRepeat", 50);
            int baseRepeat = Math.max(1, def.getInt("repeatCount", 1));
            int repeats = Math.min(baseRepeat * repeatCount, maxRepeat);
            List<Action> actions = Action.listFromRaw(def.getList("actions"));
            for (int i = 0; i < repeats; i++) {
                out.addAll(renderAll(actions, vars));
            }
        }
        return out;
    }

    public List<Action> onFollow(Map<String, Object> event) {
        return simpleSection("follow", event);
    }

    public List<Action> onShare(Map<String, Object> event) {
        return simpleSection("share", event);
    }

    public List<Action> onSubscribe(Map<String, Object> event) {
        return simpleSection("subscribe", event);
    }

    private List<Action> simpleSection(String path, Map<String, Object> event) {
        if (!cfg.getBoolean(path + ".enabled", false)) {
            return new ArrayList<>();
        }
        String player = asString(event.get("player"), "viewer");
        List<Action> actions = Action.listFromRaw(cfg.getList(path + ".actions"));
        return renderAll(actions, Map.of("player", player));
    }

    private List<Action> renderAll(List<Action> actions, Map<String, String> vars) {
        List<Action> rendered = new ArrayList<>();
        for (Action action : actions) {
            rendered.add(action.render(vars));
        }
        return rendered;
    }

    private static double asDouble(Object o, double def) {
        if (o instanceof Number n) {
            return n.doubleValue();
        }
        if (o instanceof String s) {
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException ignored) {
                // падаем на значение по умолчанию ниже
            }
        }
        return def;
    }

    private static boolean asBoolean(Object o, boolean def) {
        if (o instanceof Boolean b) {
            return b;
        }
        if (o instanceof String s) {
            return Boolean.parseBoolean(s);
        }
        return def;
    }

    private static String asString(Object o, String def) {
        return o == null ? def : String.valueOf(o);
    }
}
