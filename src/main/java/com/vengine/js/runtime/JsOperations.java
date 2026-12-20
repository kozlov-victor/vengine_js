package com.vengine.js.runtime;

public final class JsOperations {

    private JsOperations() {
    }

    public static JsValue add(JsValue left, JsValue right) {
        var leftPrimitive = toPrimitive(left);
        var rightPrimitive = toPrimitive(right);
        if (leftPrimitive instanceof JsString || rightPrimitive instanceof JsString) {
            return new JsString(toString(leftPrimitive) + toString(rightPrimitive));
        }
        return new JsNumber(toNumber(leftPrimitive) + toNumber(rightPrimitive));
    }

    public static JsBoolean greaterThan(JsValue left, JsValue right) {
        return new JsBoolean(toNumber(toPrimitive(left)) > toNumber(toPrimitive(right)));
    }

    public static boolean isTruthy(JsValue value) {
        if (value instanceof JsUndefined || value instanceof JsNull) return false;
        if (value instanceof JsBoolean bool) return bool.value();
        if (value instanceof JsNumber number) {
            return number.value() != 0 && !Double.isNaN(number.value());
        }
        if (value instanceof JsString string) return !string.value().isEmpty();
        return true;
    }

    public static JsValue toPrimitive(JsValue value) {
        if (!(value instanceof JsObject)) return value;
        var primitive = value.valueOf();
        if (!(primitive instanceof JsObject)) return primitive;
        primitive = value.toJsString();
        if (!(primitive instanceof JsObject)) return primitive;
        throw new JsTypeException("Cannot convert object to a primitive value");
    }

    public static String toString(JsValue value) {
        if (value instanceof JsObject) {
            var primitive = value.toJsString();
            if (primitive instanceof JsObject) {
                primitive = value.valueOf();
            }
            if (primitive instanceof JsObject) {
                throw new JsTypeException("Cannot convert object to a primitive value");
            }
            return toString(primitive);
        }
        var result = value.toJsString();
        if (result instanceof JsString string) return string.value();
        throw new JsTypeException("Cannot convert value to a string");
    }

    public static double toNumber(JsValue value) {
        if (value instanceof JsNumber number) return number.value();
        if (value instanceof JsBoolean bool) return bool.value() ? 1 : 0;
        if (value instanceof JsNull) return 0;
        if (value instanceof JsUndefined) return Double.NaN;
        throw new JsTypeException("Cannot convert value to a number");
    }
}
