package repository.data;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class JsonData {
    private JsonData() {
    }

    public static List<Map<String, Object>> readObjectArray(String fileName) {
        Path path = Paths.get("repository", "data", fileName);
        try {
            String json = Files.readString(path, StandardCharsets.UTF_8);
            Object value = new Parser(json).parse();
            if (!(value instanceof List<?> list)) {
                throw new IllegalStateException("JSON data must contain an array: " + path);
            }

            List<Map<String, Object>> result = new ArrayList<>();
            for (Object item : list) {
                if (!(item instanceof Map<?, ?> map)) {
                    throw new IllegalStateException("JSON array item must be an object: " + path);
                }
                Map<String, Object> typedMap = new LinkedHashMap<>();
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    typedMap.put(String.valueOf(entry.getKey()), entry.getValue());
                }
                result.add(typedMap);
            }
            return result;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read JSON data file: " + path, e);
        }
    }

    public static void writeObjectArray(String fileName, List<Map<String, Object>> objects) {
        Path path = Paths.get("repository", "data", fileName);
        try {
            Files.createDirectories(path.getParent());
            String json = toJson(objects);
            Files.writeString(path, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot write JSON data file: " + path, e);
        }
    }

    public static String string(Map<String, Object> object, String key) {
        Object value = object.get(key);
        if (!(value instanceof String)) {
            throw new IllegalStateException("Missing or invalid string field '" + key + "'");
        }
        return (String) value;
    }

    public static int integer(Map<String, Object> object, String key) {
        Object value = object.get(key);
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new IllegalStateException("Missing or invalid integer field '" + key + "'");
    }

    public static double decimal(Map<String, Object> object, String key) {
        Object value = object.get(key);
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        return 0.0;
    }

    public static boolean bool(Map<String, Object> object, String key) {
        Object value = object.get(key);
        return value instanceof Boolean bool && bool;
    }

    public static List<String> stringList(Map<String, Object> object, String key) {
        Object value = object.get(key);
        if (!(value instanceof List<?> list)) {
            throw new IllegalStateException("Missing or invalid array field '" + key + "'");
        }
        List<String> result = new ArrayList<>();
        for (Object item : list) {
            if (!(item instanceof String text)) {
                throw new IllegalStateException("Invalid string in array field '" + key + "'");
            }
            result.add(text);
        }
        return result;
    }

    private static String toJson(Object value) {
        if (value == null) return "null";
        if (value instanceof String text) return "\"" + escape(text) + "\"";
        if (value instanceof Number || value instanceof Boolean) return String.valueOf(value);
        if (value instanceof Iterable<?> list) {
            StringBuilder builder = new StringBuilder("[");
            boolean first = true;
            for (Object item : list) {
                if (!first) builder.append(',');
                builder.append(toJson(item));
                first = false;
            }
            return builder.append(']').toString();
        }
        if (value instanceof Map<?, ?> map) {
            StringBuilder builder = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!first) builder.append(',');
                builder.append(toJson(String.valueOf(entry.getKey())));
                builder.append(':');
                builder.append(toJson(entry.getValue()));
                first = false;
            }
            return builder.append('}').toString();
        }
        throw new IllegalArgumentException("Unsupported JSON value: " + value.getClass());
    }

    private static String escape(String value) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"': builder.append("\\\""); break;
                case '\\': builder.append("\\\\"); break;
                case '\b': builder.append("\\b"); break;
                case '\f': builder.append("\\f"); break;
                case '\n': builder.append("\\n"); break;
                case '\r': builder.append("\\r"); break;
                case '\t': builder.append("\\t"); break;
                default:
                    if (c < 0x20) builder.append(String.format("\\u%04x", (int) c));
                    else builder.append(c);
            }
        }
        return builder.toString();
    }

    private static final class Parser {
        private final String json;
        private int position;

        private Parser(String json) {
            this.json = json;
        }

        private Object parse() {
            skipWhitespace();
            Object value = parseValue();
            skipWhitespace();
            if (position != json.length()) {
                throw new IllegalStateException("Unexpected JSON content at position " + position);
            }
            return value;
        }

        private Object parseValue() {
            if (position >= json.length()) throw unexpected("value");
            char c = json.charAt(position);
            if (c == '{') return parseObject();
            if (c == '[') return parseArray();
            if (c == '"') return parseString();
            if (c == 't') return parseLiteral("true", Boolean.TRUE);
            if (c == 'f') return parseLiteral("false", Boolean.FALSE);
            if (c == 'n') return parseLiteral("null", null);
            if (c == '-' || Character.isDigit(c)) return parseNumber();
            throw unexpected("value");
        }

        private Map<String, Object> parseObject() {
            Map<String, Object> result = new LinkedHashMap<>();
            position++;
            skipWhitespace();
            if (consume('}')) return result;
            while (true) {
                skipWhitespace();
                if (position >= json.length() || json.charAt(position) != '"') throw unexpected("object key");
                String key = parseString();
                skipWhitespace();
                expect(':');
                skipWhitespace();
                result.put(key, parseValue());
                skipWhitespace();
                if (consume('}')) return result;
                expect(',');
            }
        }

        private List<Object> parseArray() {
            List<Object> result = new ArrayList<>();
            position++;
            skipWhitespace();
            if (consume(']')) return result;
            while (true) {
                result.add(parseValue());
                skipWhitespace();
                if (consume(']')) return result;
                expect(',');
                skipWhitespace();
            }
        }

        private String parseString() {
            expect('"');
            StringBuilder builder = new StringBuilder();
            while (position < json.length()) {
                char c = json.charAt(position++);
                if (c == '"') return builder.toString();
                if (c == '\\') {
                    if (position >= json.length()) throw unexpected("escape sequence");
                    char escaped = json.charAt(position++);
                    switch (escaped) {
                        case '"': builder.append('"'); break;
                        case '\\': builder.append('\\'); break;
                        case '/': builder.append('/'); break;
                        case 'b': builder.append('\b'); break;
                        case 'f': builder.append('\f'); break;
                        case 'n': builder.append('\n'); break;
                        case 'r': builder.append('\r'); break;
                        case 't': builder.append('\t'); break;
                        case 'u': builder.append(parseUnicode()); break;
                        default: throw unexpected("escape sequence");
                    }
                } else {
                    if (c < 0x20) throw unexpected("control character");
                    builder.append(c);
                }
            }
            throw unexpected("end of string");
        }

        private char parseUnicode() {
            if (position + 4 > json.length()) throw unexpected("unicode escape");
            String digits = json.substring(position, position + 4);
            position += 4;
            try {
                return (char) Integer.parseInt(digits, 16);
            } catch (NumberFormatException e) {
                throw unexpected("unicode escape");
            }
        }

        private Object parseLiteral(String literal, Object value) {
            if (!json.startsWith(literal, position)) throw unexpected(literal);
            position += literal.length();
            return value;
        }

        private Number parseNumber() {
            int start = position;
            if (json.charAt(position) == '-') position++;
            while (position < json.length() && Character.isDigit(json.charAt(position))) position++;
            if (position < json.length() && json.charAt(position) == '.') {
                position++;
                while (position < json.length() && Character.isDigit(json.charAt(position))) position++;
            }
            if (position < json.length() && (json.charAt(position) == 'e' || json.charAt(position) == 'E')) {
                position++;
                if (position < json.length() && (json.charAt(position) == '+' || json.charAt(position) == '-')) position++;
                while (position < json.length() && Character.isDigit(json.charAt(position))) position++;
            }
            String number = json.substring(start, position);
            try {
                if (number.indexOf('.') >= 0 || number.indexOf('e') >= 0 || number.indexOf('E') >= 0) {
                    return Double.parseDouble(number);
                }
                long value = Long.parseLong(number);
                if (value >= Integer.MIN_VALUE && value <= Integer.MAX_VALUE) return (int) value;
                return value;
            } catch (NumberFormatException e) {
                throw unexpected("number");
            }
        }

        private void skipWhitespace() {
            while (position < json.length()) {
                char c = json.charAt(position);
                if (c != ' ' && c != '\n' && c != '\r' && c != '\t') break;
                position++;
            }
        }

        private boolean consume(char c) {
            if (position < json.length() && json.charAt(position) == c) {
                position++;
                return true;
            }
            return false;
        }

        private void expect(char c) {
            if (!consume(c)) throw unexpected("'" + c + "'");
        }

        private IllegalStateException unexpected(String description) {
            return new IllegalStateException("Unexpected " + description + " at position " + position);
        }
    }
}
