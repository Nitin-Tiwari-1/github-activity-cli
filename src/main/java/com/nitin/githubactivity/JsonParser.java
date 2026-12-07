
package com.nitin.githubactivity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JsonParser {

    private final String json;
    private int position;

    private JsonParser(String json) {
        this.json = json;
        this.position = 0;
    }

    public static Object parse(String json) {
        JsonParser parser = new JsonParser(json);

        Object result = parser.parseValue();
        parser.skipWhitespace();

        if (parser.position != json.length()) {
            throw parser.error("Unexpected characters after JSON");
        }

        return result;
    }

    private Object parseValue() {
        skipWhitespace();

        if (position >= json.length()) {
            throw error("Unexpected end of JSON");
        }

        char current = json.charAt(position);

        return switch (current) {
            case '{' -> parseObject();
            case '[' -> parseArray();
            case '"' -> parseString();
            case 't' -> parseLiteral("true", Boolean.TRUE);
            case 'f' -> parseLiteral("false", Boolean.FALSE);
            case 'n' -> parseLiteral("null", null);
            default -> {
                if (current == '-' || Character.isDigit(current)) {
                    yield parseNumber();
                }
                throw error("Unexpected character: " + current);
            }
        };
    }

    private Map<String, Object> parseObject() {
        Map<String, Object> object = new LinkedHashMap<>();

        expect('{');
        skipWhitespace();

        if (consume('}')) {
            return object;
        }

        while (true) {
            skipWhitespace();

            if (position >= json.length()
                    || json.charAt(position) != '"') {
                throw error("Expected a JSON object key");
            }

            String key = parseString();

            skipWhitespace();
            expect(':');

            Object value = parseValue();
            object.put(key, value);

            skipWhitespace();

            if (consume('}')) {
                return object;
            }

            expect(',');
        }
    }

    private List<Object> parseArray() {
        List<Object> array = new ArrayList<>();

        expect('[');
        skipWhitespace();

        if (consume(']')) {
            return array;
        }

        while (true) {
            array.add(parseValue());
            skipWhitespace();

            if (consume(']')) {
                return array;
            }

            expect(',');
        }
    }

    private String parseString() {
        expect('"');

        StringBuilder result = new StringBuilder();

        while (position < json.length()) {
            char current = json.charAt(position++);

            if (current == '"') {
                return result.toString();
            }

            if (current == '\\') {
                if (position >= json.length()) {
                    throw error("Invalid escape sequence");
                }

                char escaped = json.charAt(position++);

                switch (escaped) {
                    case '"' -> result.append('"');
                    case '\\' -> result.append('\\');
                    case '/' -> result.append('/');
                    case 'b' -> result.append('\b');
                    case 'f' -> result.append('\f');
                    case 'n' -> result.append('\n');
                    case 'r' -> result.append('\r');
                    case 't' -> result.append('\t');

                    case 'u' -> {
                        if (position + 4 > json.length()) {
                            throw error("Invalid Unicode escape");
                        }

                        String hex = json.substring(
                                position, position + 4
                        );

                        try {
                            result.append((char) Integer.parseInt(hex, 16));
                        } catch (NumberFormatException e) {
                            throw error("Invalid Unicode escape");
                        }

                        position += 4;
                    }

                    default -> throw error("Invalid escape character");
                }

            } else {
                if (current < 0x20) {
                    throw error("Unescaped control character");
                }

                result.append(current);
            }
        }

        throw error("Unterminated JSON string");
    }

    private Object parseNumber() {
        int start = position;

        consume('-');

        if (consume('0')) {
            if (position < json.length()
                    && Character.isDigit(json.charAt(position))) {
                throw error("Leading zeros are not allowed");
            }
        } else {
            readDigits();
        }

        if (consume('.')) {
            readDigits();
        }

        if (consume('e') || consume('E')) {
            if (!consume('+')) {
                consume('-');
            }
            readDigits();
        }

        String number = json.substring(start, position);

        try {
            return new java.math.BigDecimal(number);
        } catch (NumberFormatException e) {
            throw error("Invalid number");
        }
    }

    private void readDigits() {
        int start = position;

        while (position < json.length()
                && Character.isDigit(json.charAt(position))) {
            position++;
        }

        if (start == position) {
            throw error("Expected a digit");
        }
    }

    private Object parseLiteral(String literal, Object value) {
        if (!json.startsWith(literal, position)) {
            throw error("Invalid JSON value");
        }

        position += literal.length();
        return value;
    }

    private void skipWhitespace() {
        while (position < json.length()
                && Character.isWhitespace(json.charAt(position))) {
            position++;
        }
    }

    private void expect(char expected) {
        skipWhitespace();

        if (position >= json.length()
                || json.charAt(position) != expected) {
            throw error("Expected '" + expected + "'");
        }

        position++;
    }

    private boolean consume(char expected) {
        if (position < json.length()
                && json.charAt(position) == expected) {
            position++;
            return true;
        }

        return false;
    }

    private IllegalArgumentException error(String message) {
        return new IllegalArgumentException(
                message + " at position " + position
        );
    }
}
