package com.github.chainoftrustlab.attestor.core.support;

import com.fasterxml.jackson.databind.JsonNode;
import java.nio.charset.StandardCharsets;
import java.util.TreeMap;

/// RFC 8785 (JCS) canonical JSON, and the credential digest of provenance/v1: sha256 of the canonical JSON of the signed
/// credential, proof included. repository-controller computes the same digest to check each link.
public final class Jcs {
    private Jcs() {}

    public static String digest(JsonNode node) {
        var bytes = canonical(node).getBytes(StandardCharsets.UTF_8);
        return Sha256.digest(bytes);
    }

    public static String canonical(JsonNode node) {
        var out = new StringBuilder();
        write(node, out);
        return out.toString();
    }

    private static void write(JsonNode node, StringBuilder out) {
        if (node.isObject()) {
            writeObject(node, out);
        } else if (node.isArray()) {
            writeArray(node, out);
        } else if (node.isTextual()) {
            writeString(node.asText(), out);
        } else if (node.isIntegralNumber()) {
            out.append(node.bigIntegerValue());
        } else if (node.isBoolean() || node.isNull()) {
            out.append(node.asText());
        } else {
            throw Fail.ofNotCanonical(node.toString());
        }
    }

    /// members sorted by their names as UTF-16 code units, which is how String.compareTo orders them
    private static void writeObject(JsonNode node, StringBuilder out) {
        var members = new TreeMap<String, JsonNode>();
        node.properties().forEach(e -> members.put(e.getKey(), e.getValue()));

        out.append('{');
        var first = true;
        for (var member : members.entrySet()) {
            if (!first) out.append(',');
            first = false;
            writeString(member.getKey(), out);
            out.append(':');
            write(member.getValue(), out);
        }
        out.append('}');
    }

    private static void writeArray(JsonNode node, StringBuilder out) {
        out.append('[');
        for (int i = 0; i < node.size(); i++) {
            if (i > 0) out.append(',');
            write(node.get(i), out);
        }
        out.append(']');
    }

    /// RFC 8785 3.2.2.2: only the quote, the backslash and the control characters are escaped, with the short forms where
    /// JSON has them and lowercase hex otherwise
    private static void writeString(String value, StringBuilder out) {
        out.append('"');
        for (int i = 0; i < value.length(); i++) {
            var c = value.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) {
                        out.append("\\u%04x".formatted((int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        out.append('"');
    }
}
