package com.vengine.js.runtime;

import java.math.BigDecimal;
import java.util.Objects;

final class JsPropertyKey {

    public static final long MAX_ARRAY_LENGTH = 4294967295L; // 2³² − 1

    private JsPropertyKey() {
    }

    public static String from(JsValue value) {
        Objects.requireNonNull(value, "index");
        if (value instanceof JsString string) return string.value();
        if (value instanceof JsBoolean bool) return Boolean.toString(bool.value());
        if (value instanceof JsNull) return "null";
        if (value instanceof JsUndefined) return "undefined";
        if (value instanceof JsNumber number) return numberToString(number.value());
        throw new JsTypeException("Object-to-property-key conversion is not supported");
    }

    public static long arrayIndex(String key) {
        if (key.isEmpty() || (key.length() > 1 && key.charAt(0) == '0')) return -1;
        long result = 0;
        for (int i = 0; i < key.length(); i++) {
            char digit = key.charAt(i);
            if (digit < '0' || digit > '9') return -1;
            result = result * 10 + digit - '0';
        }
        return result < MAX_ARRAY_LENGTH ? result : -1;
    }

    private static String numberToString(double value) {
        if (Double.isNaN(value)) return "NaN";
        if (value == Double.POSITIVE_INFINITY) return "Infinity";
        if (value == Double.NEGATIVE_INFINITY) return "-Infinity";
        if (value == 0) return "0";
        var decimal = BigDecimal.valueOf(value).stripTrailingZeros();
        if (Math.abs(value) >= 1e-6 && Math.abs(value) < 1e21) {
            return decimal.toPlainString();
        }
        var scientific = decimal.toString().toLowerCase();
        int exponent = scientific.indexOf('e');
        if (exponent < 0) return scientific;
        if (scientific.charAt(exponent + 1) != '-') {
            if (scientific.charAt(exponent + 1) == '+') return scientific;
            return scientific.substring(0, exponent + 1) + "+" + scientific.substring(exponent + 1);
        }
        return scientific;
    }
}
