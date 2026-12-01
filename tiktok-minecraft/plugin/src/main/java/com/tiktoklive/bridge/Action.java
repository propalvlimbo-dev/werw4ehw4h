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

    public enum Type { COMMAND, EXPLODE }

    private static final Pattern RAND_PATTERN = Pattern.compile("\\{rand:(-?\\d+):(-?\\d+)\\}");

    public final Type type;
    public final String command;
    public final double power;
    public final boolean fire;
    public final boolean breakBlocks;
    public final String at;

    private Action(Type type, String command, double power, boolean fire, boolean breakBlocks, String at) {
        this.type = type;
        this.command = command;
        this.power = power;
        this.fire = fire;
        this.breakBlocks = breakBlocks;
        this.at = at;
    }

    public static Action command(String command) {
        return new Action(Type.COMMAND, command, 0, false, false, null);
    }

    public static Action explode(double power, boolean fire, boolean breakBlocks, String at) {
        return new Action(Type.EXPLODE, null, power, fire, breakBlocks, at);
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
                } else {
                    String value = String.valueOf(map.getOrDefault("value", ""));
                    actions.add(Action.command(value));
                }
            }
        }
        return actions;
    }

    /** Подставляет %player%, %count% и т.д., а также {rand:min:max} в команду. */
    public Action render(Map<String, String> vars) {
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
        String rendered = sb.toString();

        for (Map.Entry<String, String> entry : vars.entrySet()) {
            rendered = rendered.replace("%" + entry.getKey() + "%", entry.getValue());
        }
        if (rendered.startsWith("/")) {
            rendered = rendered.substring(1);
        }
        return Action.command(rendered);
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
