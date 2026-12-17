package com.vengine.js.runtime;

import java.util.Objects;

public final class JsOperations {

    private JsOperations() {
    }

    public static JsValue add(JsValue left, JsValue right) {
        Objects.requireNonNull(left, "left");
        Objects.requireNonNull(right, "right");

        var leftPrimitive = toPrimitive(left);
        var rightPrimitive = toPrimitive(right);
        if (leftPrimitive instanceof JsString || rightPrimitive instanceof JsString) {
            return new JsString(toJsString(leftPrimitive) + toJsString(rightPrimitive));
        }
        return new JsNumber(toNumber(leftPrimitive) + toNumber(rightPrimitive));
    }

    private static JsValue toPrimitive(JsValue value) {
        if (!(value instanceof JsObject)) return value;
        var primitive = Objects.requireNonNull(value.valueOf(), "valueOf result");
        if (!(primitive instanceof JsObject)) return primitive;
        primitive = Objects.requireNonNull(value.toJsString(), "toString result");
        if (!(primitive instanceof JsObject)) return primitive;
        throw new JsTypeException("Cannot convert object to a primitive value");
    }

    static String toJsString(JsValue value) {
        if (value instanceof JsObject) {
            var primitive = Objects.requireNonNull(value.toJsString(), "toString result");
            if (primitive instanceof JsObject) {
                primitive = Objects.requireNonNull(value.valueOf(), "valueOf result");
            }
            if (primitive instanceof JsObject) {
                throw new JsTypeException("Cannot convert object to a primitive value");
            }
            return toJsString(primitive);
        }
        var result = value.toJsString();
        if (result instanceof JsString string) return string.value();
        throw new JsTypeException("Cannot convert value to a string");
    }

    private static double toNumber(JsValue value) {
        if (value instanceof JsNumber number) return number.value();
        if (value instanceof JsBoolean bool) return bool.value() ? 1 : 0;
        if (value instanceof JsNull) return 0;
        if (value instanceof JsUndefined) return Double.NaN;
        throw new JsTypeException("Cannot convert value to a number");
    }
}
