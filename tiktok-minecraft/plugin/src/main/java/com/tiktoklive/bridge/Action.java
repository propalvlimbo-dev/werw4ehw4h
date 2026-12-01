package com.tiktoklive.bridge;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Одно действие, которое нужно выполнить в игре: либо обычная консольная
 * команда, либо "настоящий" взрыв через API сервера (не ограничен силой
 * ванильного TNT).
 */
public class Action {

    public enum Type { COMMAND, EXPLODE, DROP_TNT, MEGA_ROCKET }

    private static final Pattern RAND_PATTERN = Pattern.compile("\\{rand:(-?\\d+):(-?\\d+)\\}");

    public final Type type;
    public final String command;
    public final double power;
    public final boolean fire;
    public final boolean breakBlocks;
    public final String at;
    public final double height;
    public final int fuseTicks;
    public final double spread;
    /** Шаблон ника, который будет написан над падающей шашкой (например "%player%"), или null. */
    public final String label;
    /**
     * Сколько тиков бомба ещё шипит, ЛЕЖА на земле, после того как коснулась
     * её (не считая время падения). Это и есть "подождать перед взрывом".
     */
    public final int groundTicks;

    private Action(Type type, String command, double power, boolean fire, boolean breakBlocks, String at,
                    double height, int fuseTicks, double spread, String label, int groundTicks) {
        this.type = type;
        this.command = command;
        this.power = power;
        this.fire = fire;
        this.breakBlocks = breakBlocks;
        this.at = at;
        this.height = height;
        this.fuseTicks = fuseTicks;
        this.spread = spread;
        this.label = label;
        this.groundTicks = groundTicks;
    }

    public static Action command(String command) {
        return new Action(Type.COMMAND, command, 0, false, false, null, 0, 0, 0, null, 0);
    }

    public static Action explode(double power, boolean fire, boolean breakBlocks, String at) {
        return new Action(Type.EXPLODE, null, power, fire, breakBlocks, at, 0, 0, 0, null, 0);
    }

    /** Падающий зажжённый тротил (визуально красивый, с текстур-паком) с настраиваемой силой взрыва. */
    public static Action dropTnt(double power, boolean fire, String at, double height, int fuseTicks, double spread,
                                  String label, int groundTicks) {
        return new Action(Type.DROP_TNT, null, power, fire, true, at, height, fuseTicks, spread, label, groundTicks);
    }

    /**
     * Отдельная ОГРОМНАЯ падающая ракета с собственной 3D-моделью (не похожей
     * на обычную мини-ракету) — для мега-награды за общий итог лайков.
     * Взрывается сразу при ударе о землю.
     */
    public static Action megaRocket(double power, boolean fire, String at, double height, double spread,
                                     String label) {
        return new Action(Type.MEGA_ROCKET, null, power, fire, true, at, height, 0, spread, label, 0);
    }

    /** Разбирает список actions из YAML-конфига (List<Map> или список строк). */
    @SuppressWarnings("unchecked")
    public static List<Action> listFromRaw(Object raw) {
        List<Action> actions = new ArrayList<>();
        if (!(raw instanceof List<?> rawList)) {
            return actions;
        }
        for (Object item : rawList) {
            if (item instanceof String s) {
                actions.add(Action.command(s));
            } else if (item instanceof Map<?, ?> rawMap) {
                Map<String, Object> map = (Map<String, Object>) rawMap;
                String type = String.valueOf(map.getOrDefault("type", "command"));
                if ("explode".equalsIgnoreCase(type)) {
                    double power = toDouble(map.get("power"), 4.0);
                    boolean fire = toBoolean(map.get("fire"), false);
                    boolean breakBlocks = toBoolean(map.get("breakBlocks"), true);
                    String at = map.get("at") == null ? "random_player" : String.valueOf(map.get("at"));
                    actions.add(Action.explode(power, fire, breakBlocks, at));
                } else if ("drop_tnt".equalsIgnoreCase(type) || "tnt".equalsIgnoreCase(type)) {
                    double power = toDouble(map.get("power"), 4.0);
                    boolean fire = toBoolean(map.get("fire"), false);
                    String at = map.get("at") == null ? "random_player" : String.valueOf(map.get("at"));
                    double height = toDouble(map.get("height"), 15.0);
                    // fuseTicks — запас на время ПОЛЁТА (подстраховка на случай, если бомба
                    // никогда не коснётся земли, например улетит в воду/лаву/пустоту)
                    int fuseTicks = (int) toDouble(map.get("fuseTicks"), 200.0);
                    double spread = toDouble(map.get("spread"), 1.0);
                    // по умолчанию над падающей шашкой пишется ник того, кто вызвал событие
                    String label = map.get("label") == null ? "%player%" : String.valueOf(map.get("label"));
                    // groundTicks — сколько шипит уже ЛЁЖА на земле перед взрывом
                    int groundTicks = (int) toDouble(map.get("groundTicks"), 50.0);
                    actions.add(Action.dropTnt(power, fire, at, height, fuseTicks, spread, label, groundTicks));
                } else if ("mega_rocket".equalsIgnoreCase(type) || "mega".equalsIgnoreCase(type)) {
                    double power = toDouble(map.get("power"), 20.0);
                    boolean fire = toBoolean(map.get("fire"), false);
                    String at = map.get("at") == null ? "random_player" : String.valueOf(map.get("at"));
                    double height = toDouble(map.get("height"), 30.0);
                    double spread = toDouble(map.get("spread"), 3.0);
                    String label = map.get("label") == null ? "%player%" : String.valueOf(map.get("label"));
                    actions.add(Action.megaRocket(power, fire, at, height, spread, label));
                } else {
                    String value = String.valueOf(map.getOrDefault("value", ""));
                    actions.add(Action.command(value));
                }
            }
        }
        return actions;
    }

    /** Подставляет %player%, %count% и т.д., а также {rand:min:max} в команду или в label шашки. */
    public Action render(Map<String, String> vars) {
        if (type == Type.DROP_TNT) {
            if (label == null) {
                return this;
            }
            return Action.dropTnt(power, fire, at, height, fuseTicks, spread, substituteVars(label, vars), groundTicks);
        }
        if (type == Type.MEGA_ROCKET) {
            if (label == null) {
                return this;
            }
            return Action.megaRocket(power, fire, at, height, spread, substituteVars(label, vars));
        }
        if (type != Type.COMMAND || command == null) {
            return this;
        }
        Matcher m = RAND_PATTERN.matcher(command);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            int a = Integer.parseInt(m.group(1));
            int b = Integer.parseInt(m.group(2));
            int lo = Math.min(a, b);
            int hi = Math.max(a, b);
            int value = lo + (int) (Math.random() * (hi - lo + 1));
            m.appendReplacement(sb, String.valueOf(value));
        }
        m.appendTail(sb);
        String rendered = substituteVars(sb.toString(), vars);
        if (rendered.startsWith("/")) {
            rendered = rendered.substring(1);
        }
        return Action.command(rendered);
    }

    private static String substituteVars(String text, Map<String, String> vars) {
        String result = text;
        for (Map.Entry<String, String> entry : vars.entrySet()) {
            result = result.replace("%" + entry.getKey() + "%", entry.getValue());
        }
        return result;
    }

    private static double toDouble(Object o, double def) {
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

    private static boolean toBoolean(Object o, boolean def) {
        if (o instanceof Boolean b) {
            return b;
        }
        if (o instanceof String s) {
            return Boolean.parseBoolean(s);
        }
        return def;
    }
}
