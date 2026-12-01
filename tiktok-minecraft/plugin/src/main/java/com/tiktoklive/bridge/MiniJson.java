package com.tiktoklive.bridge;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Очень маленький JSON-парсер без внешних зависимостей.
 * Понимает object/array/string/number/boolean/null — этого достаточно,
 * чтобы разобрать простые плоские сообщения от Node.js-слушателя.
 */
public final class MiniJson {

    private final String src;
    private int pos;

    private MiniJson(String src) {
        this.src = src;
        this.pos = 0;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String json) {
        MiniJson parser = new MiniJson(json);
        Object result = parser.parseValue();
        if (!(result instanceof Map)) {
            throw new IllegalArgumentException("Верхний уровень JSON должен быть объектом");
        }
        return (Map<String, Object>) result;
    }

    private Object parseValue() {
        skipWhitespace();
        if (pos >= src.length()) {
            throw new IllegalArgumentException("Неожиданный конец JSON");
        }
        char c = src.charAt(pos);
        switch (c) {
            case '{':
                return parseObjectInternal();
            case '[':
                return parseArray();
            case '"':
                return parseString();
            case 't':
                expectLiteral("true");
                return Boolean.TRUE;
            case 'f':
                expectLiteral("false");
                return Boolean.FALSE;
            case 'n':
                expectLiteral("null");
                return null;
            default:
                return parseNumber();
        }
    }

    private Map<String, Object> parseObjectInternal() {
        Map<String, Object> map = new LinkedHashMap<>();
        pos++; // consume '{'
        skipWhitespace();
        if (pos < src.length() && src.charAt(pos) == '}') {
            pos++;
            return map;
        }
        while (true) {
            skipWhitespace();
            String key = parseString();
            skipWhitespace();
            if (src.charAt(pos) != ':') {
                throw new IllegalArgumentException("Ожидался ':' на позиции " + pos);
            }
            pos++; // consume ':'
            Object value = parseValue();
            map.put(key, value);
            skipWhitespace();
            char next = src.charAt(pos);
            if (next == ',') {
                pos++;
            } else if (next == '}') {
                pos++;
                break;
            } else {
                throw new IllegalArgumentException("Ожидался ',' или '}' на позиции " + pos);
            }
        }
        return map;
    }

    private Object parseArray() {
        List<Object> list = new ArrayList<>();
        pos++; // consume '['
        skipWhitespace();
        if (pos < src.length() && src.charAt(pos) == ']') {
            pos++;
            return list;
        }
        while (true) {
            Object value = parseValue();
            list.add(value);
            skipWhitespace();
            char next = src.charAt(pos);
            if (next == ',') {
                pos++;
            } else if (next == ']') {
                pos++;
                break;
            } else {
                throw new IllegalArgumentException("Ожидался ',' или ']' на позиции " + pos);
            }
        }
        return list;
    }

    private String parseString() {
        skipWhitespace();
        if (src.charAt(pos) != '"') {
            throw new IllegalArgumentException("Ожидалась строка на позиции " + pos);
        }
        pos++; // consume opening quote
        StringBuilder sb = new StringBuilder();
        while (true) {
            char c = src.charAt(pos++);
            if (c == '"') {
                break;
            }
            if (c == '\\') {
                char esc = src.charAt(pos++);
                switch (esc) {
                    case '"':
                        sb.append('"');
                        break;
                    case '\\':
                        sb.append('\\');
                        break;
                    case '/':
                        sb.append('/');
                        break;
                    case 'n':
                        sb.append('\n');
                        break;
                    case 't':
                        sb.append('\t');
                        break;
                    case 'r':
                        sb.append('\r');
                        break;
                    case 'b':
                        sb.append('\b');
                        break;
                    case 'f':
                        sb.append('\f');
                        break;
                    case 'u':
                        String hex = src.substring(pos, pos + 4);
                        sb.append((char) Integer.parseInt(hex, 16));
                        pos += 4;
                        break;
                    default:
                        sb.append(esc);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private Object parseNumber() {
        int start = pos;
        while (pos < src.length() && "-+.eE0123456789".indexOf(src.charAt(pos)) >= 0) {
            pos++;
        }
        String numStr = src.substring(start, pos);
        if (numStr.isEmpty()) {
            throw new IllegalArgumentException("Ожидалось число на позиции " + start);
        }
        return Double.parseDouble(numStr);
    }

    private void expectLiteral(String literal) {
        if (!src.startsWith(literal, pos)) {
            throw new IllegalArgumentException("Ожидался литерал '" + literal + "' на позиции " + pos);
        }
        pos += literal.length();
    }

    private void skipWhitespace() {
        while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) {
            pos++;
        }
    }
}
